package br.com.voleiareia.circle;

import br.com.voleiareia.security.CurrentUser;
import br.com.voleiareia.shared.DomainException;
import br.com.voleiareia.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.SecureRandom;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/circles")
public class CircleController {
    public record Criar(@NotBlank @Size(max = 100) String nome, boolean permiteRegistroPorMembros) {}
    public record Entrar(@NotBlank String codigoConvite) {}
    public record Resposta(Long id, String nome, Role papel, String codigoConvite) {}

    public record Membro(Long userId, String nome, Role papel) {}

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom random = new SecureRandom();
    private final CircleRepository circles;
    private final CircleMemberRepository members;
    private final UserRepository users;

    private final AccessGuard guard;

    CircleController(CircleRepository circles, CircleMemberRepository members, UserRepository users, AccessGuard guard) {
        this.guard = guard; this.circles = circles; this.members = members; this.users = users;
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
    public Resposta criar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Criar r) {
        var codigo = new StringBuilder();
        for (int i = 0; i < 10; i++) codigo.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        var circle = circles.save(new Circle(r.nome().trim(), codigo.toString(), r.permiteRegistroPorMembros()));
        var user = users.getReferenceById(CurrentUser.id(jwt));
        members.save(new CircleMember(circle, user, Role.ADMIN));
        return new Resposta(circle.getId(), circle.getNome(), Role.ADMIN, circle.getCodigoConvite());
    }

    @GetMapping @Transactional(readOnly = true)
    public java.util.List<Resposta> meus(@AuthenticationPrincipal Jwt jwt) {
        return members.doUsuario(CurrentUser.id(jwt)).stream().map(m -> new Resposta(m.getCircle().getId(),
                m.getCircle().getNome(), m.getPapel(),
                m.getPapel() == Role.ADMIN ? m.getCircle().getCodigoConvite() : null)).toList();
    }

    @GetMapping("/{circleId}/members") @Transactional(readOnly = true)
    public java.util.List<Membro> membros(@AuthenticationPrincipal Jwt jwt, @PathVariable Long circleId) {
        guard.member(circleId, CurrentUser.id(jwt));
        return members.listarAtivos(circleId).stream()
                .map(m -> new Membro(m.getUser().getId(), m.getUser().getNome(), m.getPapel())).toList();
    }

    @PostMapping("/join") @Transactional
    public Resposta entrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Entrar r) {
        var circle = circles.findByCodigoConvite(r.codigoConvite().trim().toUpperCase(java.util.Locale.ROOT))
                .orElseThrow(() -> DomainException.notFound("Convite inválido"));
        Long userId = CurrentUser.id(jwt);
        var member = members.findByCircleIdAndUserId(circle.getId(), userId)
                .orElseGet(() -> members.save(new CircleMember(circle, users.getReferenceById(userId), Role.MEMBRO)));
        member.reativar();
        return new Resposta(circle.getId(), circle.getNome(), member.getPapel(), null);
    }
}
