package br.com.voleiareia.match;

import br.com.voleiareia.match.MatchDtos.*;
import br.com.voleiareia.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/circles/{circleId}/seasons/{seasonId}/matches")
public class MatchController {
    private final MatchService service;

    MatchController(MatchService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Response registrar(@PathVariable Long circleId, @PathVariable Long seasonId,
                       @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request r) {
        return service.registrar(circleId, seasonId, CurrentUser.id(jwt), r);
    }
    @PutMapping("/{matchId}")
    Response editar(@PathVariable Long circleId, @PathVariable Long seasonId, @PathVariable Long matchId,
                    @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request r) {
        return service.editar(circleId, seasonId, matchId, CurrentUser.id(jwt), r);
    }
    @DeleteMapping("/{matchId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void remover(@PathVariable Long circleId, @PathVariable Long seasonId, @PathVariable Long matchId,
                 @AuthenticationPrincipal Jwt jwt) {
        service.remover(circleId, seasonId, matchId, CurrentUser.id(jwt));
    }
}
