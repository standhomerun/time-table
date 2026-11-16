-- 일정과 사진은 이 메일로 로그인한 계정만 읽고 쓸 수 있다.
create or replace function public.is_owner()
returns boolean
language sql
stable
security invoker
set search_path = public
as $$
  select lower(coalesce(auth.jwt() ->> 'email', '')) = 'standhomerun@gmail.com'
$$;

create or replace function public.reject_other_signups()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if lower(coalesce(new.email, '')) <> 'standhomerun@gmail.com' then
    raise exception 'allowed owner only';
  end if;
  return new;
end;
$$;

drop trigger if exists reject_other_signups on auth.users;
create trigger reject_other_signups
  before insert on auth.users
  for each row
  execute function public.reject_other_signups();

drop policy if exists "app can read schedule" on public.schedule;
drop policy if exists "app can insert schedule" on public.schedule;
drop policy if exists "app can update schedule" on public.schedule;
drop policy if exists "owner can read schedule" on public.schedule;
drop policy if exists "owner can insert schedule" on public.schedule;
drop policy if exists "owner can update schedule" on public.schedule;

create policy "owner can read schedule"
  on public.schedule
  for select
  to authenticated
  using (public.is_owner());

create policy "owner can insert schedule"
  on public.schedule
  for insert
  to authenticated
  with check (public.is_owner());

create policy "owner can update schedule"
  on public.schedule
  for update
  to authenticated
  using (public.is_owner())
  with check (public.is_owner());

drop policy if exists "app can read ceremony photos" on storage.objects;
drop policy if exists "app can upload ceremony photos" on storage.objects;
drop policy if exists "app can update ceremony photos" on storage.objects;
drop policy if exists "app can delete ceremony photos" on storage.objects;
drop policy if exists "owner can read ceremony photos" on storage.objects;
drop policy if exists "owner can upload ceremony photos" on storage.objects;
drop policy if exists "owner can update ceremony photos" on storage.objects;
drop policy if exists "owner can delete ceremony photos" on storage.objects;

create policy "owner can read ceremony photos"
  on storage.objects
  for select
  to authenticated
  using (bucket_id = 'ceremony-photos' and public.is_owner());

create policy "owner can upload ceremony photos"
  on storage.objects
  for insert
  to authenticated
  with check (bucket_id = 'ceremony-photos' and public.is_owner());

create policy "owner can update ceremony photos"
  on storage.objects
  for update
  to authenticated
  using (bucket_id = 'ceremony-photos' and public.is_owner())
  with check (bucket_id = 'ceremony-photos' and public.is_owner());

create policy "owner can delete ceremony photos"
  on storage.objects
  for delete
  to authenticated
  using (bucket_id = 'ceremony-photos' and public.is_owner());
