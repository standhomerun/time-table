create table if not exists public.schedule (
  id text primary key,
  payload jsonb not null,
  updated_at timestamptz not null default now()
);

alter table public.schedule enable row level security;

drop policy if exists "app can read schedule" on public.schedule;
create policy "app can read schedule"
  on public.schedule
  for select
  to anon, authenticated
  using (true);

drop policy if exists "app can insert schedule" on public.schedule;
create policy "app can insert schedule"
  on public.schedule
  for insert
  to anon, authenticated
  with check (true);

drop policy if exists "app can update schedule" on public.schedule;
create policy "app can update schedule"
  on public.schedule
  for update
  to anon, authenticated
  using (true)
  with check (true);

insert into storage.buckets (id, name, public)
values ('ceremony-photos', 'ceremony-photos', false)
on conflict (id) do nothing;

drop policy if exists "app can read ceremony photos" on storage.objects;
create policy "app can read ceremony photos"
  on storage.objects
  for select
  to anon, authenticated
  using (bucket_id = 'ceremony-photos');

drop policy if exists "app can upload ceremony photos" on storage.objects;
create policy "app can upload ceremony photos"
  on storage.objects
  for insert
  to anon, authenticated
  with check (bucket_id = 'ceremony-photos');

drop policy if exists "app can update ceremony photos" on storage.objects;
create policy "app can update ceremony photos"
  on storage.objects
  for update
  to anon, authenticated
  using (bucket_id = 'ceremony-photos')
  with check (bucket_id = 'ceremony-photos');

drop policy if exists "app can delete ceremony photos" on storage.objects;
create policy "app can delete ceremony photos"
  on storage.objects
  for delete
  to anon, authenticated
  using (bucket_id = 'ceremony-photos');

do $$
begin
  alter publication supabase_realtime add table public.schedule;
exception
  when duplicate_object then null;
end $$;

insert into public.schedule (id, payload, updated_at)
values (
  'current',
  $json${
    "selected": [
      {"floor": 5, "time": "11:30", "memo": "", "photos": []},
      {"floor": 5, "time": "12:50", "memo": "", "photos": []}
    ],
    "focusedKey": "5@12:50",
    "pickerExpanded": true,
    "marked": ["5@12:50"],
    "lines": ["5@12:50"]
  }$json$::jsonb,
  now()
)
on conflict (id) do update
set payload = excluded.payload,
    updated_at = now();
