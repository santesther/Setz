package br.com.voleiareia.circle;

import br.com.voleiareia.shared.DomainException;
import org.springframework.stereotype.Component;

/** Ponto único de autorização: todo acesso a dados de um Círculo passa por aqui. */
@Component
public class AccessGuard {
    private final CircleMemberRepository members;

    public AccessGuard(CircleMemberRepository members) { this.members = members; }

    public CircleMember member(Long circleId, Long userId) {
        // 404 (e não 403) para não revelar a existência do círculo a quem está de fora
        return members.findByCircleIdAndUserId(circleId, userId)
                .filter(CircleMember::isAtivo)
                .orElseThrow(() -> DomainException.notFound("Círculo não encontrado"));
    }

    public CircleMember admin(Long circleId, Long userId) {
        var m = member(circleId, userId);
        if (m.getPapel() != Role.ADMIN) throw DomainException.forbidden("Só quem criou o círculo pode fazer isso.");
        return m;
    }
}
