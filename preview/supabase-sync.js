(async function () {
  if (!window.supabase) return;
  const response = await fetch("./supabase-config.json", { cache: "no-store" });
  if (!response.ok) return;
  const config = await response.json();
  if (!config.url || !config.key) return;

  const client = window.supabase.createClient(config.url, config.key);
  const ownerEmail = "standhomerun@gmail.com";
  const signed = new Map();
  const knownPaths = new Set();
  let chain = Promise.resolve();
  let applying = false;

  function dataUrlToBlob(dataUrl) {
    const parts = String(dataUrl).split(",");
    const mime = ((/data:(.*?);/.exec(parts[0]) || [])[1]) || "application/octet-stream";
    const binary = atob(parts[1] || "");
    const bytes = new Uint8Array(binary.length);
    for (let index = 0; index < binary.length; index += 1) bytes[index] = binary.charCodeAt(index);
    return new Blob([bytes], { type: mime });
  }

  function extensionFor(mime) {
    if (mime === "image/png") return "png";
    if (mime === "image/webp") return "webp";
    if (mime === "image/gif") return "gif";
    if (mime === "video/mp4") return "mp4";
    if (mime === "video/webm") return "webm";
    if (mime === "video/quicktime") return "mov";
    if (mime.indexOf("video/") === 0) return "mp4";
    return "jpg";
  }

  async function upload(dataUrl) {
    const blob = dataUrlToBlob(dataUrl);
    const path = Date.now().toString(36) + "-" + Math.random().toString(16).slice(2) + "." + extensionFor(blob.type);
    const { error } = await client.storage.from("ceremony-photos").upload(path, blob, {
      contentType: blob.type,
      upsert: false,
    });
    if (error) throw error;
    return path;
  }

  async function sign(path) {
    if (signed.has(path)) return signed.get(path);
    const { data, error } = await client.storage.from("ceremony-photos").createSignedUrl(path, 60 * 60 * 6);
    if (error || !data) return "";
    signed.set(path, data.signedUrl);
    return data.signedUrl;
  }

  function pathsOf(payload) {
    const paths = new Set();
    (payload.selected || []).forEach((item) => {
      (item.photos || []).forEach((photo) => {
        if (typeof photo === "string" && photo.indexOf("storage:") === 0) paths.add(photo.slice(8));
      });
    });
    return paths;
  }

  async function signAll(payload) {
    const jobs = [];
    (payload.selected || []).forEach((item) => {
      (item.photos || []).forEach((photo) => {
        if (typeof photo === "string" && photo.indexOf("storage:") === 0) jobs.push(sign(photo.slice(8)));
      });
    });
    await Promise.all(jobs);
  }

  async function normalize(snapshot) {
    const payload = JSON.parse(JSON.stringify(snapshot));
    let changed = false;
    for (const item of payload.selected || []) {
      const photos = [];
      for (const photo of item.photos || []) {
        if (typeof photo === "string" && photo.indexOf("data:") === 0) {
          photos.push("storage:" + await upload(photo));
          changed = true;
        } else {
          photos.push(photo);
        }
      }
      item.photos = photos;
    }
    return { payload: payload, changed: changed };
  }

  async function forgetRemoved(payload) {
    const next = pathsOf(payload);
    const gone = [];
    knownPaths.forEach((path) => {
      if (!next.has(path)) gone.push(path);
    });
    if (gone.length) await client.storage.from("ceremony-photos").remove(gone);
    next.forEach((path) => knownPaths.add(path));
    gone.forEach((path) => {
      knownPaths.delete(path);
      signed.delete(path);
    });
  }

  function show(payload) {
    applying = true;
    if (window.pranoyApplyRemote) window.pranoyApplyRemote(payload);
    applying = false;
  }

  async function finishLinkLogin() {
    const query = new URLSearchParams(window.location.search);
    const code = query.get("code");
    if (code) {
      const result = await client.auth.exchangeCodeForSession(code);
      if (result.error) {
        window.pranoyLinkError = "링크가 만료되었습니다. 인증 메일을 다시 받아 주세요.";
      } else {
        window.history.replaceState({}, "", window.location.pathname);
      }
      return;
    }
    const hash = new URLSearchParams(window.location.hash.replace(/^#/, ""));
    if (hash.get("error_code") === "otp_expired" || hash.get("error")) {
      window.pranoyLinkError = "이 메일의 Sign in은 이미 쓰였거나 시간이 지났습니다. 인증 메일을 다시 보내고, 새 메일의 Sign in을 바로 누르세요.";
      window.history.replaceState({}, "", window.location.pathname);
      return;
    }
    const accessToken = hash.get("access_token");
    const refreshToken = hash.get("refresh_token");
    if (!accessToken || !refreshToken) return;
    const result = await client.auth.setSession({ access_token: accessToken, refresh_token: refreshToken });
    if (!result.error) window.history.replaceState({}, "", window.location.pathname);
  }

  function ensureOwner() {
    return client.auth.getSession().then(function (current) {
      const email = current.data.session && current.data.session.user && current.data.session.user.email;
      if (email && email.toLowerCase() === ownerEmail) return null;
      if (current.data.session) return client.auth.signOut().then(askForCode);
      return askForCode();
    });
  }

  function askForCode() {
    return new Promise(function (resolve) {
      const panel = document.createElement("div");
      panel.innerHTML = [
        '<form style="position:fixed;inset:0;z-index:50;background:#f7f0e8;display:flex;align-items:center;justify-content:center;padding:24px;">',
        '<div style="width:min(100%,360px);text-align:center;">',
        '<h1 style="margin:0 0 10px;font-size:22px;">본인 확인</h1>',
        '<p style="margin:0 0 18px;color:#5c554e;font-size:14px;line-height:1.5;">' + ownerEmail + '<br>메일에 온 숫자 코드를 입력하세요.</p>',
        '<button type="submit" data-step="send" style="width:100%;padding:14px 16px;border:0;border-radius:16px;background:#c93a40;color:#fffcfb;font-size:15px;font-weight:700;">인증 메일 보내기</button>',
        '<p class="gate-note" style="min-height:20px;margin:12px 0 0;color:#c93a40;font-size:13px;"></p>',
        '</div></form>',
      ].join("");
      document.body.appendChild(panel);
      const form = panel.querySelector("form");
      const note = panel.querySelector(".gate-note");
      const button = panel.querySelector("button");
      if (window.pranoyLinkError) note.textContent = window.pranoyLinkError;
      form.addEventListener("submit", function (event) {
        event.preventDefault();
        const codeInput = form.querySelector("input");
        if (codeInput) {
          button.disabled = true;
          note.style.color = "#c93a40";
          note.textContent = "";
          client.auth.verifyOtp({
            email: ownerEmail,
            token: codeInput.value.trim(),
            type: "email",
          }).then(function (result) {
            button.disabled = false;
            if (result.error) {
              note.textContent = "인증 코드가 맞지 않습니다.";
              return;
            }
            panel.remove();
            resolve();
          }).catch(function () {
            button.disabled = false;
            note.textContent = "인증 코드가 맞지 않습니다.";
          });
          return;
        }
        button.disabled = true;
        note.style.color = "#c93a40";
        note.textContent = "";
        client.auth.signInWithOtp({ email: ownerEmail, options: { shouldCreateUser: true } }).then(function (result) {
          button.disabled = false;
          if (result.error) {
            note.textContent = result.error.message && result.error.message.indexOf("rate") >= 0
              ? "메일은 이미 갔습니다. 그 메일의 숫자 코드를 입력하세요."
              : "인증 메일을 보내지 못했습니다.";
            return;
          }
          const field = document.createElement("input");
          field.inputMode = "numeric";
          field.autocomplete = "one-time-code";
          field.maxLength = 8;
          field.placeholder = "인증 코드";
          field.style.cssText = "width:100%;box-sizing:border-box;margin:0 0 12px;padding:14px 16px;border:1px solid #e4ddd4;border-radius:16px;font-size:18px;text-align:center;letter-spacing:4px;";
          button.before(field);
          button.textContent = "확인";
          note.style.color = "#5c554e";
          note.textContent = "메일을 보냈습니다. 그 메일의 숫자 코드를 입력하세요.";
        }).catch(function () {
          button.disabled = false;
          note.textContent = "인증 메일을 보내지 못했습니다.";
        });
      });
    });
  }

  async function push(snapshot) {
    const normalized = await normalize(snapshot);
    const { error } = await client.from("schedule").upsert({
      id: "current",
      payload: normalized.payload,
      updated_at: new Date().toISOString(),
    });
    if (error) throw error;
    await forgetRemoved(normalized.payload);
    if (normalized.changed) {
      await signAll(normalized.payload);
      show(normalized.payload);
    }
  }

  window.pranoyPhotoUrl = function (src) {
    if (typeof src !== "string" || src.indexOf("storage:") !== 0) return src;
    return signed.get(src.slice(8)) || "";
  };

  window.pranoyRemote = {
    push(snapshot) {
      if (applying) return;
      chain = chain.then(() => push(snapshot)).catch(function () {});
    },
  };

  await finishLinkLogin();
  await ensureOwner();

  const { data, error } = await client.from("schedule").select("payload").eq("id", "current").maybeSingle();
  if (error || !data || !data.payload) return;
  const normalized = await normalize(data.payload);
  pathsOf(normalized.payload).forEach((path) => knownPaths.add(path));
  if (normalized.changed) {
    const saved = await client.from("schedule").upsert({
      id: "current",
      payload: normalized.payload,
      updated_at: new Date().toISOString(),
    });
    if (saved.error) return;
  }
  await signAll(normalized.payload);
  show(normalized.payload);
})();
