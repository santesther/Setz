package br.com.voleiareia.ranking;

import br.com.voleiareia.security.CurrentUser;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/circles/{circleId}/seasons/{seasonId}")
public class RankingController {
    private final RankingService service;

    RankingController(RankingService service) { this.service = service; }

    @GetMapping("/ranking")
    RankingService.Relatorio ranking(@PathVariable Long circleId, @PathVariable Long seasonId,
                                     @AuthenticationPrincipal Jwt jwt) {
        return service.aoVivo(circleId, seasonId, CurrentUser.id(jwt));
    }

    @GetMapping("/matches")
    List<RankingService.Partida> partidas(@PathVariable Long circleId, @PathVariable Long seasonId,
                                          @AuthenticationPrincipal Jwt jwt) {
        return service.partidas(circleId, seasonId, CurrentUser.id(jwt));
    }

    @GetMapping("/head-to-head")
    List<RankingService.Partida> confronto(@PathVariable Long circleId, @PathVariable Long seasonId,
            @RequestParam Long duplaA, @RequestParam Long duplaB, @AuthenticationPrincipal Jwt jwt) {
        return service.confronto(circleId, seasonId, CurrentUser.id(jwt), duplaA, duplaB);
    }
}
