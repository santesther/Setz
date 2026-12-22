create table users (
  id bigint generated always as identity primary key,
  nome varchar(120) not null,
  email varchar(180) not null unique,
  senha_hash varchar(100) not null,
  data_nascimento date not null,
  altura_cm integer not null check (altura_cm between 50 and 260),
  constraint ck_email_minusculo check (email = lower(email))
);
create table circles (
  id bigint generated always as identity primary key,
  nome varchar(100) not null,
  codigo_convite varchar(12) not null unique,
  permite_registro_por_membros boolean not null default true
);
create table circle_members (
  id bigint generated always as identity primary key,
  circle_id bigint not null references circles,
  user_id bigint not null references users,
  papel varchar(10) not null check (papel in ('ADMIN','MEMBRO')),
  ativo boolean not null default true,   -- saída lógica: preserva o histórico
  unique (circle_id, user_id)
);
create table seasons (
  id bigint generated always as identity primary key,
  circle_id bigint not null references circles,
  nome varchar(100) not null,
  data_inicio date not null,
  data_fim date not null,
  status varchar(10) not null check (status in ('PLANEJADA','ATIVA','ENCERRADA')),
  relatorio_final text,
  check (data_fim >= data_inicio),
  unique (id, circle_id)
);
create unique index ux_season_ativa on seasons (circle_id) where status = 'ATIVA';

create table teams (
  id bigint generated always as identity primary key,
  circle_id bigint not null references circles,
  player1_id bigint not null,
  player2_id bigint not null,
  check (player1_id < player2_id),              -- {Ana,João} = {João,Ana}
  unique (circle_id, player1_id, player2_id),
  unique (id, circle_id),
  foreign key (circle_id, player1_id) references circle_members (circle_id, user_id),
  foreign key (circle_id, player2_id) references circle_members (circle_id, user_id)
);
create table matches (
  id bigint generated always as identity primary key,
  circle_id bigint not null,
  season_id bigint not null,
  game_date date not null,
  team_a_id bigint not null,
  team_b_id bigint not null,
  score_a integer not null check (score_a between 0 and 99),
  score_b integer not null check (score_b between 0 and 99),
  winner_team_id bigint not null,
  observacoes varchar(500),
  created_by bigint not null references users,
  created_at timestamptz not null,
  version bigint not null default 0,
  check (team_a_id <> team_b_id),
  check (score_a <> score_b),
  check (winner_team_id = case when score_a > score_b then team_a_id else team_b_id end),
  foreign key (season_id, circle_id) references seasons (id, circle_id),
  foreign key (team_a_id, circle_id) references teams (id, circle_id),
  foreign key (team_b_id, circle_id) references teams (id, circle_id)
);
create index ix_matches_season on matches (season_id, game_date, created_at);
