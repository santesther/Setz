alter table matches drop constraint ck_matches_tipo_placar;
alter table matches add constraint ck_matches_tipo_placar check (
  tipo_placar in (10, 15, 21) and greatest(score_a, score_b) = tipo_placar
) not valid;
