create table team_players (
  team_id bigint not null,
  circle_id bigint not null,
  user_id bigint not null,
  primary key (team_id, user_id),
  foreign key (team_id, circle_id) references teams (id, circle_id) on delete cascade,
  foreign key (circle_id, user_id) references circle_members (circle_id, user_id)
);
insert into team_players
  select id, circle_id, player1_id from teams union all select id, circle_id, player2_id from teams;
alter table teams add column chave varchar(200);
update teams set chave = player1_id || '-' || player2_id;
alter table teams alter column chave set not null;
alter table teams add constraint ux_teams_chave unique (circle_id, chave);
alter table teams drop column player1_id cascade, drop column player2_id cascade;