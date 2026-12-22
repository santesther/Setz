package br.com.voleiareia.ranking;

import br.com.voleiareia.circle.AccessGuard;
import br.com.voleiareia.season.SeasonRepository;
import br.com.voleiareia.shared.DomainException;
import br.com.voleiareia.team.TeamRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(readOnly = true)
public class RankingService {
    public record Partida(Long id, LocalDate dataJogo, Long duplaAId, String duplaA, Long duplaBId, String duplaB,
                          int tipoPlacar, int placarA, int placarB) {
        static Partida of(RankingRepository.Jogo j) {
            return new Partida(j.getId(), j.getDataJogo(), j.getDuplaAId(), j.getDuplaA(),
                    j.getDuplaBId(), j.getDuplaB(), j.getTipoPlacar(), j.getPlacarA(), j.getPlacarB());
        }
    }
    public record Relatorio(List<Estatistica> duplas, List<Estatistica> jogadores, List<Partida> jogosAcirrados,
                            Destaques destaques, Partida maiorLavada) {}

    private final RankingRepository repo;
    private final SeasonRepository seasons;
    private final TeamRepository teams;
    private final AccessGuard guard;

    RankingService(RankingRepository repo, SeasonRepository seasons, TeamRepository teams, AccessGuard guard) {
        this.repo = repo; this.seasons = seasons; this.teams = teams; this.guard = guard;
    }

    // REPEATABLE_READ: todas as consultas enxergam o mesmo instante
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Relatorio aoVivo(Long circleId, Long seasonId, Long userId) {
        autorizar(circleId, seasonId, userId);
        return consolidar(circleId, seasonId);
    }

    /** Uso interno (já autorizado): ranking ao vivo e congelamento no encerramento. */
    public Relatorio consolidar(Long circleId, Long seasonId) {
        var duplas = repo.duplas(circleId, seasonId).stream().map(Estatistica::of).toList();
        return new Relatorio(duplas,
                repo.jogadores(circleId, seasonId).stream().map(Estatistica::of).toList(),
                repo.jogosAcirrados(circleId, seasonId).stream().map(Partida::of).toList(),
                Destaques.de(duplas),
                repo.maiorLavada(circleId, seasonId).stream().map(Partida::of).findFirst().orElse(null));
    }

    public List<Partida> partidas(Long circleId, Long seasonId, Long userId) {
        autorizar(circleId, seasonId, userId);
        return repo.partidas(circleId, seasonId).stream().map(Partida::of).toList();
    }

    public List<Partida> confronto(Long circleId, Long seasonId, Long userId, Long duplaA, Long duplaB) {
        autorizar(circleId, seasonId, userId);
        if (duplaA.equals(duplaB) || !teams.existsByIdAndCircleId(duplaA, circleId)
                || !teams.existsByIdAndCircleId(duplaB, circleId))
            throw DomainException.notFound("Duplas não encontradas");
        return repo.confronto(circleId, seasonId, duplaA, duplaB).stream().map(Partida::of).toList();
    }

    private void autorizar(Long circleId, Long seasonId, Long userId) {
        guard.member(circleId, userId);
        seasons.findByIdAndCircleId(seasonId, circleId)
                .orElseThrow(() -> DomainException.notFound("Período não encontrado"));
    }
}
