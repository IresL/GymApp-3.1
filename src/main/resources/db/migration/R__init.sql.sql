create table if not exists training_type (
  id   bigserial primary key,
  name varchar(100) not null unique
);
