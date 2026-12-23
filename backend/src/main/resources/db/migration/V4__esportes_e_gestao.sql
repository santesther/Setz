alter table circles
  add column esporte varchar(20) not null default 'VOLEI'
    check (esporte in ('VOLEI','FUTEVOLEI','BEACH_TENNIS','FUTSAL','FUTEBOL')),
  add column ativo boolean not null default true;
alter table matches drop constraint ck_matches_tipo_placar;
alter table matches alter column tipo_placar drop not null;
