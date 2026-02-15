-- drop constraint lama
alter table ticket_categories
  drop constraint if exists ck_ticket_category_type;

-- bikin constraint baru (sesuaikan dengan enum Java lo)
alter table ticket_categories
  add constraint ck_ticket_category_type
  check (type in ('VIP','REGULAR','VVIP', 'FESTIVAL'));
