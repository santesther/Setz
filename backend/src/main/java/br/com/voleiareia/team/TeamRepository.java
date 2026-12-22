package br.com.voleiareia.team;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface TeamRepository extends JpaRepository<Team, Long> {
    /** Atômico: dois registros simultâneos da mesma dupla não geram erro nem duplicata. */
    @Modifying
    @Query(value = """
            insert into teams (circle_id, player1_id, player2_id) values (:circleId, :p1, :p2)
            on conflict (circle_id, player1_id, player2_id) do nothing""", nativeQuery = true)
    void insertIfAbsent(Long circleId, Long p1, Long p2);

    Optional<Team> findByCircleIdAndPlayer1IdAndPlayer2Id(Long circleId, Long p1, Long p2);

    boolean existsByIdAndCircleId(Long id, Long circleId);
}
