$ErrorActionPreference = 'Stop'
[System.Net.ServicePointManager]::DefaultConnectionLimit = 8
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.SecurityProtocolType]::Tls12
$policy = New-Object System.Net.Cache.HttpRequestCachePolicy([System.Net.Cache.RequestCacheLevel]::NoCacheNoStore)

function Get-NaverOffset {
  $samples = New-Object System.Collections.Generic.List[object]
  $deadline = [DateTimeOffset]::UtcNow.AddSeconds(2.5)
  while ([DateTimeOffset]::UtcNow -lt $deadline) {
    $t0 = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
    $req = [System.Net.HttpWebRequest]::Create("https://www.naver.com/?_=$t0")
    $req.Method = 'HEAD'
    $req.Timeout = 2000
    $req.UserAgent = 'Mozilla/5.0'
    $req.KeepAlive = $false
    $req.CachePolicy = $policy
    $resp = $req.GetResponse()
    $header = [string]$resp.Headers['Date']
    $resp.Close()
    $t1 = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
    if (-not $header) { continue }
    $naver = [DateTimeOffset]::Parse($header).ToUniversalTime().ToUnixTimeMilliseconds()
    $rtt = $t1 - $t0
    if ($rtt -gt 120) { continue }
    if ($samples.Count -gt 0) {
      $prev = $samples[$samples.Count - 1]
      $gap = $t0 - $prev.t1
      if ($naver -gt $prev.naver -and $gap -lt 80) {
        $localAtBoundary = [int64](($prev.t1 + $t0) / 2)
        return [int64]($naver - $localAtBoundary)
      }
      if ($naver -gt $prev.naver) { $samples.Clear() }
    }
    $samples.Add([pscustomobject]@{ t0 = $t0; t1 = $t1; naver = $naver })
  }
  if ($samples.Count -eq 0) { throw 'naver date unavailable' }
  $last = $samples[$samples.Count - 1]
  $mid = [int64](($last.t0 + $last.t1) / 2)
  return [int64]($last.naver + 500 - $mid)
}

$listener = New-Object System.Net.HttpListener
$listener.Prefixes.Add('http://127.0.0.1:5192/')
$listener.Start()
Write-Output 'naver-time listening on 5192'

while ($listener.IsListening) {
  $ctx = $listener.GetContext()
  try {
    $ctx.Response.Headers['Access-Control-Allow-Origin'] = '*'
    $ctx.Response.Headers['Cache-Control'] = 'no-store'
    $ctx.Response.ContentType = 'application/json; charset=utf-8'
    if ($ctx.Request.HttpMethod -eq 'OPTIONS') {
      $ctx.Response.StatusCode = 204
      $ctx.Response.Close()
      continue
    }
    $offset = Get-NaverOffset
    $bytes = [Text.Encoding]::UTF8.GetBytes("{""offsetMs"":$offset}")
    $ctx.Response.StatusCode = 200
    $ctx.Response.ContentLength64 = $bytes.Length
    $ctx.Response.OutputStream.Write($bytes, 0, $bytes.Length)
    $ctx.Response.Close()
  } catch {
    try {
      $bytes = [Text.Encoding]::UTF8.GetBytes('{"offsetMs":0}')
      $ctx.Response.StatusCode = 200
      $ctx.Response.ContentLength64 = $bytes.Length
      $ctx.Response.OutputStream.Write($bytes, 0, $bytes.Length)
      $ctx.Response.Close()
    } catch {}
  }
}
