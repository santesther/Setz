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
        int porTime = season.getCircle().getEsporte().jogadoresPorTime();
        if (r.timeA().size() != porTime || r.timeB().size() != porTime)
            throw DomainException.invalid("Escolha " + porTime + " jogadores para cada lado.");
        if (jogadores.stream().distinct().count() != porTime * 2)
            throw DomainException.invalid("A mesma pessoa não pode aparecer duas vezes na partida.");
        if (members.findAtivos(circleId, jogadores).size() != porTime * 2)
            throw DomainException.invalid("Todos os jogadores precisam fazer parte do círculo.");
        var data = r.dataJogo();
        if (data.isBefore(season.getDataInicio()) || data.isAfter(season.getDataFim())
                || data.isAfter(LocalDate.now(clock)))
            throw DomainException.invalid("A data do jogo precisa estar dentro do período e não pode ser futura.");
        match.definirResultado(data, time(circleId, r.timeA()), time(circleId, r.timeB()),
                r.placarA(), r.placarB(), r.observacoes());
    }

    /** A ordem dos jogadores não importa: a chave é sempre crescente. */
    private Team time(Long circleId, List<Long> jogadores) {
        var chave = jogadores.stream().sorted().map(String::valueOf).collect(java.util.stream.Collectors.joining("-"));
        teams.insertIfAbsent(circleId, chave);
        jogadores.forEach(id -> teams.insertPlayer(circleId, chave, id));
        return teams.findByCircleIdAndChave(circleId, chave).orElseThrow();
    }

    private static List<Long> ids(Request r) {
        return Stream.concat(r.timeA().stream(), r.timeB().stream()).toList();
    }

    private static List<Long> ids(Match m) {
        return Stream.of(m.getDuplaA(), m.getDuplaB())
                .flatMap(t -> t.getJogadores().stream().map(br.com.voleiareia.user.User::getId)).toList();
    }
}