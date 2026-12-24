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
    public record Criar(@NotBlank @Size(max = 100) String nome, @NotNull Esporte esporte, boolean permiteRegistroPorMembros) {}
    public record Entrar(@NotBlank String codigoConvite) {}
    public record Renomear(@NotBlank @Size(max = 100) String nome) {}
    public record Situacao(@NotNull Boolean ativo) {}
    public record Resposta(Long id, String nome, Role papel, String codigoConvite, Esporte esporte, boolean ativo) {
        static Resposta of(Circle c, Role papel) {
            return new Resposta(c.getId(), c.getNome(), papel, papel == Role.ADMIN ? c.getCodigoConvite() : null,
                    c.getEsporte(), c.isAtivo());
        }
    }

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
        if (r.esporte() == Esporte.FUTEBOL) throw DomainException.invalid("O futebol não está disponível no momento.");
        var codigo = new StringBuilder();
        for (int i = 0; i < 10; i++) codigo.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        var circle = circles.save(new Circle(r.nome().trim(), r.esporte(), codigo.toString(), r.permiteRegistroPorMembros()));
        var user = users.getReferenceById(CurrentUser.id(jwt));
        members.save(new CircleMember(circle, user, Role.ADMIN));
        return Resposta.of(circle, Role.ADMIN);
    }

    @GetMapping @Transactional(readOnly = true)
    public java.util.List<Resposta> meus(@AuthenticationPrincipal Jwt jwt) {
        return members.doUsuario(CurrentUser.id(jwt)).stream().map(m -> Resposta.of(m.getCircle(), m.getPapel())).toList();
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
                .orElseThrow(() -> DomainException.notFound("Não encontramos esse convite. Confira o código e tente de novo."));
        circle.exigirAtivo();
        Long userId = CurrentUser.id(jwt);
        var member = members.findByCircleIdAndUserId(circle.getId(), userId)
                .orElseGet(() -> members.save(new CircleMember(circle, users.getReferenceById(userId), Role.MEMBRO)));
        member.reativar();
        return Resposta.of(circle, member.getPapel());
    }

    @PutMapping("/{circleId}") @Transactional
    public Resposta renomear(@AuthenticationPrincipal Jwt jwt, @PathVariable Long circleId, @Valid @RequestBody Renomear r) {
        var admin = guard.admin(circleId, CurrentUser.id(jwt));
        admin.getCircle().renomear(r.nome().trim());
        return Resposta.of(admin.getCircle(), admin.getPapel());
    }

    @PutMapping("/{circleId}/status") @Transactional
    public Resposta situacao(@AuthenticationPrincipal Jwt jwt, @PathVariable Long circleId, @Valid @RequestBody Situacao r) {
        var admin = guard.admin(circleId, CurrentUser.id(jwt));
        admin.getCircle().definirAtivo(r.ativo());
        return Resposta.of(admin.getCircle(), admin.getPapel());
    }

    /** Exclusão definitiva, na ordem exigida pelas chaves estrangeiras. */
    @DeleteMapping("/{circleId}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void apagar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long circleId) {
        guard.admin(circleId, CurrentUser.id(jwt));
        circles.apagarPartidas(circleId);
        circles.apagarDuplas(circleId);
        circles.apagarTemporadas(circleId);
        circles.apagarMembros(circleId);
        circles.apagarCirculo(circleId);
    }
}