alter table matches add column tipo_placar integer not null default 21;
alter table matches alter column tipo_placar drop default;
-- "not valid": não reprova partidas de teste antigas, mas vale para novas e editadas
alter table matches add constraint ck_matches_tipo_placar check (
  tipo_placar in (10, 15, 21)
  and ((greatest(score_a, score_b) = tipo_placar and abs(score_a - score_b) >= 2)
    or (greatest(score_a, score_b) > tipo_placar and abs(score_a - score_b) = 2))
) not valid;
