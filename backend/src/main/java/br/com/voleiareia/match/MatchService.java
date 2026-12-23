package br.com.voleiareia.match;

import br.com.voleiareia.circle.*;
import br.com.voleiareia.match.MatchDtos.*;
import br.com.voleiareia.season.*;
import br.com.voleiareia.shared.DomainException;
import br.com.voleiareia.team.*;
import java.time.*;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MatchService {
    private final MatchRepository matches;
    private final SeasonRepository seasons;
    private final TeamRepository teams;
    private final CircleMemberRepository members;
    private final AccessGuard guard;
    private final Clock clock;

    public MatchService(MatchRepository matches, SeasonRepository seasons, TeamRepository teams,
                        CircleMemberRepository members, AccessGuard guard, Clock clock) {
        this.matches = matches; this.seasons = seasons; this.teams = teams;
        this.members = members; this.guard = guard; this.clock = clock;
    }

    public Response registrar(Long circleId, Long seasonId, Long userId, Request r) {
        var actor = guard.member(circleId, userId);
        var season = temporadaAberta(circleId, seasonId);
        autorizar(actor, userId, ids(r));
        var match = new Match(season, userId, clock.instant());
        aplicar(match, circleId, season, r);
        return Response.of(matches.save(match));
    }

    public Response editar(Long circleId, Long seasonId, Long matchId, Long userId, Request r) {
        var actor = guard.member(circleId, userId);
        var season = temporadaAberta(circleId, seasonId);
        var match = buscar(circleId, seasonId, matchId);
        autorizar(actor, userId, ids(match)); // participava antes...
        autorizar(actor, userId, ids(r));     // ...e continua participando
        aplicar(match, circleId, season, r);
        return Response.of(match);
    }

    public void remover(Long circleId, Long seasonId, Long matchId, Long userId) {
        var actor = guard.member(circleId, userId);
        temporadaAberta(circleId, seasonId);
        var match = buscar(circleId, seasonId, matchId);
        autorizar(actor, userId, ids(match));
        matches.delete(match);
    }

    private Season temporadaAberta(Long circleId, Long seasonId) {
        var season = seasons.lockShared(seasonId, circleId)
                .orElseThrow(() -> DomainException.notFound("Período não encontrado"));
        season.exigirAberta(LocalDate.now(clock));
        return season;
    }

    private Match buscar(Long circleId, Long seasonId, Long matchId) {
        return matches.findByIdAndSeasonIdAndCircleId(matchId, seasonId, circleId)
                .orElseThrow(() -> DomainException.notFound("Partida não encontrada"));
    }

    private void autorizar(CircleMember actor, Long userId, List<Long> participantes) {
        if (actor.getPapel() == Role.ADMIN) return;
        if (!actor.getCircle().isPermiteRegistroPorMembros() || !participantes.contains(userId))
            throw DomainException.forbidden("Você só pode alterar partidas em que jogou.");
    }

    private void aplicar(Match match, Long circleId, Season season, Request r) {
        var jogadores = ids(r);
        if (jogadores.stream().distinct().count() != 4)
            throw DomainException.invalid("Escolha quatro pessoas diferentes para a partida.");
        if (members.findAtivos(circleId, jogadores).size() != 4)
            throw DomainException.invalid("Todos os jogadores precisam fazer parte do círculo.");
        var data = r.dataJogo();
        if (data.isBefore(season.getDataInicio()) || data.isAfter(season.getDataFim())
                || data.isAfter(LocalDate.now(clock)))
            throw DomainException.invalid("A data do jogo precisa estar dentro do período e não pode ser futura.");
        match.definirResultado(data, dupla(circleId, r.duplaA()), dupla(circleId, r.duplaB()),
                r.placarA(), r.placarB(), r.observacoes());
    }

    private Team dupla(Long circleId, Jogadores j) {
        long p1 = Math.min(j.jogador1Id(), j.jogador2Id());
        long p2 = Math.max(j.jogador1Id(), j.jogador2Id());
        teams.insertIfAbsent(circleId, p1, p2);
        return teams.findByCircleIdAndPlayer1IdAndPlayer2Id(circleId, p1, p2).orElseThrow();
    }

    private static List<Long> ids(Request r) {
        return List.of(r.duplaA().jogador1Id(), r.duplaA().jogador2Id(),
                r.duplaB().jogador1Id(), r.duplaB().jogador2Id());
    }

    private static List<Long> ids(Match m) {
        return Stream.of(m.getDuplaA(), m.getDuplaB())
                .flatMap(t -> Stream.of(t.getPlayer1().getId(), t.getPlayer2().getId())).toList();
    }
}
