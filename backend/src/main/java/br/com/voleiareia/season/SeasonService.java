package br.com.voleiareia.season;

import br.com.voleiareia.circle.AccessGuard;
import br.com.voleiareia.ranking.RankingService;
import br.com.voleiareia.ranking.RankingService.Relatorio;
import br.com.voleiareia.shared.DomainException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeasonService {
    private final SeasonRepository seasons;
    private final AccessGuard guard;
    private final RankingService ranking;
    private final ObjectMapper json;
    private final Clock clock;

    SeasonService(SeasonRepository seasons, AccessGuard guard, RankingService ranking, ObjectMapper json, Clock clock) {
        this.seasons = seasons; this.guard = guard; this.ranking = ranking; this.json = json; this.clock = clock;
    }

    @Transactional(readOnly = true)
    public java.util.List<Season> listar(Long circleId, Long userId) {
        guard.member(circleId, userId);
        return seasons.findByCircleIdOrderByDataInicioDesc(circleId);
    }

    @Transactional
    public Season criar(Long circleId, Long userId, String nome, LocalDate inicio, LocalDate fim) {
        var admin = guard.admin(circleId, userId);
        if (seasons.existsByCircleIdAndStatusNot(circleId, SeasonStatus.ENCERRADA))
            throw DomainException.conflict("Este círculo já tem um período. Edite o atual ou espere ele terminar.");
        var hoje = LocalDate.now(clock);
        if (inicio.isBefore(hoje) || fim.isBefore(hoje))
            throw DomainException.invalid("Escolha datas a partir de hoje.");
        var season = new Season(admin.getCircle(), nome.trim(), inicio, fim);
        if (!inicio.isAfter(hoje)) season.ativar(hoje);
        return seasons.save(season);
    }

    @Transactional
    public Season editar(Long circleId, Long seasonId, Long userId, String nome, LocalDate inicio, LocalDate fim) {
        guard.admin(circleId, userId);
        var season = travar(circleId, seasonId);
        if (seasons.partidasFora(seasonId, inicio, fim) > 0)
            throw DomainException.conflict("Já existem partidas fora dessas datas. Escolha um intervalo que inclua todas elas.");
        var hoje = LocalDate.now(clock);
        season.editar(nome.trim(), inicio, fim, hoje);
        if (season.getStatus() == SeasonStatus.PLANEJADA && season.getCircle().isAtivo()
                && !inicio.isAfter(hoje) && !fim.isBefore(hoje)) season.ativar(hoje);
        return season;
    }

    @Transactional
    public void apagar(Long circleId, Long seasonId, Long userId) {
        guard.admin(circleId, userId);
        var season = travar(circleId, seasonId);
        if (season.getStatus() != SeasonStatus.PLANEJADA)
            throw DomainException.conflict("Só um período planejado pode ser apagado");
        seasons.delete(season);
    }

    @Transactional
    public Season ativar(Long circleId, Long seasonId, Long userId) {
        guard.admin(circleId, userId);
        var season = travar(circleId, seasonId);
        if (seasons.existsByCircleIdAndStatus(circleId, SeasonStatus.ATIVA))
            throw DomainException.conflict("Já existe um período ativo");
        season.ativar(LocalDate.now(clock)); // o índice único parcial protege contra corrida
        return season;
    }

    @Transactional
    public Season encerrar(Long circleId, Long seasonId, Long userId) {
        guard.admin(circleId, userId);
        var season = travar(circleId, seasonId);
        congelar(season);
        return season;
    }

    @Transactional
    public void ativarNaData(Long circleId, Long seasonId) {
        var season = travar(circleId, seasonId);
        if (season.getStatus() == SeasonStatus.PLANEJADA && !seasons.existsByCircleIdAndStatus(circleId, SeasonStatus.ATIVA))
            season.ativar(LocalDate.now(clock));
    }

    @Transactional
    public void encerrarVencida(Long circleId, Long seasonId) {
        var season = travar(circleId, seasonId);
        if (season.getStatus() == SeasonStatus.ATIVA && season.getDataFim().isBefore(LocalDate.now(clock)))
            congelar(season);
    }

    @Transactional(readOnly = true)
    public Relatorio relatorioFinal(Long circleId, Long seasonId, Long userId) {
        guard.member(circleId, userId);
        var season = seasons.findByIdAndCircleId(seasonId, circleId)
                .orElseThrow(() -> DomainException.notFound("Período não encontrado"));
        if (season.getStatus() != SeasonStatus.ENCERRADA)
            throw DomainException.conflict("O relatório final só existe após o encerramento");
        try { return json.readValue(season.getRelatorioFinal(), Relatorio.class); }
        catch (JsonProcessingException e) { throw new IllegalStateException(e); }
    }

    private Season travar(Long circleId, Long seasonId) {
        return seasons.lockExclusive(seasonId, circleId)
                .orElseThrow(() -> DomainException.notFound("Período não encontrado"));
    }

    private void congelar(Season season) {
        var relatorio = ranking.consolidar(season.getCircle().getId(), season.getId());
        try { season.encerrar(json.writeValueAsString(relatorio)); }
        catch (JsonProcessingException e) { throw new IllegalStateException(e); }
    }
}
