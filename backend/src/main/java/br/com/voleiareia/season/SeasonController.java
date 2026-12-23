package br.com.voleiareia.season;

import br.com.voleiareia.ranking.RankingService.Relatorio;
import br.com.voleiareia.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/circles/{circleId}/seasons")
public class SeasonController {
    public record Criar(@NotBlank @Size(max = 100) String nome, @NotNull LocalDate dataInicio, @NotNull LocalDate dataFim) {}
    public record Resposta(Long id, String nome, LocalDate dataInicio, LocalDate dataFim, SeasonStatus status) {
        static Resposta of(Season s) {
            return new Resposta(s.getId(), s.getNome(), s.getDataInicio(), s.getDataFim(), s.getStatus());
        }
    }
    private final SeasonService service;

    SeasonController(SeasonService service) { this.service = service; }

    @GetMapping
    java.util.List<Resposta> listar(@PathVariable Long circleId, @AuthenticationPrincipal Jwt jwt) {
        return service.listar(circleId, CurrentUser.id(jwt)).stream().map(Resposta::of).toList();
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Resposta criar(@PathVariable Long circleId, @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Criar r) {
        return Resposta.of(service.criar(circleId, CurrentUser.id(jwt), r.nome(), r.dataInicio(), r.dataFim()));
    }
    @PutMapping("/{seasonId}")
    Resposta editar(@PathVariable Long circleId, @PathVariable Long seasonId, @AuthenticationPrincipal Jwt jwt,
                    @Valid @RequestBody Criar r) {
        return Resposta.of(service.editar(circleId, seasonId, CurrentUser.id(jwt), r.nome(), r.dataInicio(), r.dataFim()));
    }
    @DeleteMapping("/{seasonId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@PathVariable Long circleId, @PathVariable Long seasonId, @AuthenticationPrincipal Jwt jwt) {
        service.apagar(circleId, seasonId, CurrentUser.id(jwt));
    }
    @PostMapping("/{seasonId}/activate")
    Resposta ativar(@PathVariable Long circleId, @PathVariable Long seasonId, @AuthenticationPrincipal Jwt jwt) {
        return Resposta.of(service.ativar(circleId, seasonId, CurrentUser.id(jwt)));
    }
    @PostMapping("/{seasonId}/close")
    Resposta encerrar(@PathVariable Long circleId, @PathVariable Long seasonId, @AuthenticationPrincipal Jwt jwt) {
        return Resposta.of(service.encerrar(circleId, seasonId, CurrentUser.id(jwt)));
    }
    @GetMapping("/{seasonId}/report")
    Relatorio relatorio(@PathVariable Long circleId, @PathVariable Long seasonId, @AuthenticationPrincipal Jwt jwt) {
        return service.relatorioFinal(circleId, seasonId, CurrentUser.id(jwt));
    }
}
