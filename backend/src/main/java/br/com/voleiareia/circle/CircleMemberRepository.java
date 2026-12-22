package br.com.voleiareia.circle;

import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface CircleMemberRepository extends JpaRepository<CircleMember, Long> {
    Optional<CircleMember> findByCircleIdAndUserId(Long circleId, Long userId);

    @Query("select m from CircleMember m join fetch m.circle where m.user.id = :userId and m.ativo = true")
    List<CircleMember> doUsuario(Long userId);

    @Query("""
            select m from CircleMember m join fetch m.user
            where m.circle.id = :circleId and m.ativo = true order by m.user.nome""")
    List<CircleMember> listarAtivos(Long circleId);

    @Query("""
            select m from CircleMember m join fetch m.user
            where m.circle.id = :circleId and m.ativo = true and m.user.id in :userIds""")
    List<CircleMember> findAtivos(Long circleId, Collection<Long> userIds);
}
