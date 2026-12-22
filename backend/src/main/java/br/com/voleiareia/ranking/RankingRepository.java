package br.com.voleiareia.ranking;

import br.com.voleiareia.match.Match;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface RankingRepository extends Repository<Match, Long> {

    interface Linha {
        Long getEntidadeId(); String getNome();
        Long getJogos(); Long getVitorias(); Long getDerrotas(); Double getAproveitamento();
        Long getPontosPro(); Long getPontosContra(); Long getSaldo();
        Long getAcirrados(); Long getAcirradosVencidos(); Double getDiferencaMedia(); Long getMenorDiferenca();
        Boolean getUltimoVenceu(); Long getSequenciaAtual();
        Long getMaiorSequenciaVitorias(); Long getMaiorSequenciaDerrotas();
    }

    interface Jogo {
        Long getId(); LocalDate getDataJogo(); Long getDuplaAId(); String getDuplaA();
        Long getDuplaBId(); String getDuplaB(); Integer getTipoPlacar(); Integer getPlacarA(); Integer getPlacarB();
    }

    /** Cada partida vira duas linhas, uma sob a ótica de cada dupla. */
    String LADOS = """
            with lados as (
              select m.id, m.game_date, m.created_at, v.team_id, v.pro, v.contra
              from matches m
              cross join lateral (values (m.team_a_id, m.score_a, m.score_b),
                                         (m.team_b_id, m.score_b, m.score_a)) v(team_id, pro, contra)
              where m.circle_id = :circleId and m.season_id = :seasonId
            ),
            """;

    /** Agregação e sequências (gaps-and-islands) sobre a CTE "base". */
    String AGREGADO = """
            ordenado as (
              select b.*, (pro > contra) as venceu,
                row_number() over (partition by entidade order by game_date, created_at, id) as seq,
                row_number() over (partition by entidade order by game_date, created_at, id)
                - row_number() over (partition by entidade, (pro > contra) order by game_date, created_at, id) as grp
              from base b
            ),
            ilhas as (
              select entidade, venceu, count(*) as tamanho, max(seq) as fim
              from ordenado group by entidade, venceu, grp
            ),
            sequencias as (
              select entidade,
                (array_agg(venceu order by fim desc))[1] as ultimo_venceu,
                (array_agg(tamanho order by fim desc))[1] as atual,
                coalesce(max(tamanho) filter (where venceu), 0) as max_v,
                coalesce(max(tamanho) filter (where not venceu), 0) as max_d
              from ilhas group by entidade
            ),
            totais as (
              select entidade,
                count(*) as jogos,
                count(*) filter (where pro > contra) as vitorias,
                count(*) filter (where pro < contra) as derrotas,
                sum(pro) as pro, sum(contra) as contra,
                count(*) filter (where abs(pro - contra) <= 2) as acirrados,
                count(*) filter (where abs(pro - contra) <= 2 and pro > contra) as acirrados_vencidos,
                avg(abs(pro - contra)) as dif_media,
                min(abs(pro - contra)) as dif_min
              from base group by entidade
            )
            select t.entidade as "entidadeId", n.nome as "nome", t.jogos as "jogos",
              t.vitorias as "vitorias", t.derrotas as "derrotas",
              cast(round(100.0 * t.vitorias / t.jogos, 2) as float8) as "aproveitamento",
              t.pro as "pontosPro", t.contra as "pontosContra", t.pro - t.contra as "saldo",
              t.acirrados as "acirrados", t.acirrados_vencidos as "acirradosVencidos",
              cast(round(t.dif_media, 2) as float8) as "diferencaMedia",
              cast(t.dif_min as bigint) as "menorDiferenca",
              s.ultimo_venceu as "ultimoVenceu", s.atual as "sequenciaAtual",
              s.max_v as "maiorSequenciaVitorias", s.max_d as "maiorSequenciaDerrotas"
            from totais t
            join sequencias s on s.entidade = t.entidade
            join nomes n on n.id = t.entidade
            order by t.vitorias desc, 6 desc, t.pro - t.contra desc, t.pro desc, n.nome
            """;

    @Query(value = LADOS + """
            base as (select team_id as entidade, id, game_date, created_at, pro, contra from lados),
            nomes as (
              select t.id, u1.nome || ' / ' || u2.nome as nome from teams t
              join users u1 on u1.id = t.player1_id join users u2 on u2.id = t.player2_id
              where t.circle_id = :circleId
            ),
            """ + AGREGADO, nativeQuery = true)
    List<Linha> duplas(Long circleId, Long seasonId);

    @Query(value = LADOS + """
            base as (
              select p.user_id as entidade, l.id, l.game_date, l.created_at, l.pro, l.contra
              from lados l join teams t on t.id = l.team_id
              cross join lateral (values (t.player1_id), (t.player2_id)) p(user_id)
            ),
            nomes as (select id, nome from users),
            """ + AGREGADO, nativeQuery = true)
    List<Linha> jogadores(Long circleId, Long seasonId);

    String JOGOS = """
            select m.id as "id", m.game_date as "dataJogo",
              a.id as "duplaAId", a1.nome || ' / ' || a2.nome as "duplaA",
              b.id as "duplaBId", b1.nome || ' / ' || b2.nome as "duplaB",
              m.tipo_placar as "tipoPlacar", m.score_a as "placarA", m.score_b as "placarB"
            from matches m
            join teams a on a.id = m.team_a_id
            join users a1 on a1.id = a.player1_id join users a2 on a2.id = a.player2_id
            join teams b on b.id = m.team_b_id
            join users b1 on b1.id = b.player1_id join users b2 on b2.id = b.player2_id
            where m.circle_id = :circleId and m.season_id = :seasonId
            """;

    @Query(value = JOGOS + " order by m.game_date desc, m.created_at desc, m.id desc", nativeQuery = true)
    List<Jogo> partidas(Long circleId, Long seasonId);

    @Query(value = JOGOS + """
             and abs(m.score_a - m.score_b) <= 2
            order by abs(m.score_a - m.score_b), m.score_a + m.score_b desc, m.id""", nativeQuery = true)
    List<Jogo> jogosAcirrados(Long circleId, Long seasonId);

    @Query(value = JOGOS + """
            order by abs(m.score_a - m.score_b) desc, greatest(m.score_a, m.score_b) desc, m.id
            limit 1""", nativeQuery = true)
    List<Jogo> maiorLavada(Long circleId, Long seasonId);

    @Query(value = JOGOS + """
             and ((m.team_a_id = :x and m.team_b_id = :y) or (m.team_a_id = :y and m.team_b_id = :x))
            order by m.game_date, m.created_at, m.id""", nativeQuery = true)
    List<Jogo> confronto(Long circleId, Long seasonId, Long x, Long y);
}
