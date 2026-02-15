-- drop constraint lama
alter table concerts
  drop constraint if exists ck_concert_status;

-- bikin constraint baru sesuai enum Java
alter table concerts
  add constraint ck_concert_status
  check (status in ('DRAFT','PUBLISHED','CANCELLED'));
