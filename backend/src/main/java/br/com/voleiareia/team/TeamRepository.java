package br.com.voleiareia.team;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface TeamRepository extends JpaRepository<Team, Long> {
    /** Atômico: registros simultâneos do mesmo time não geram erro nem duplicata. */
    @Modifying
    @Query(value = "insert into teams (circle_id, chave) values (:circleId, :chave) on conflict (circle_id, chave) do nothing",
            nativeQuery = true)
    void insertIfAbsent(Long circleId, String chave);

    @Modifying
    @Query(value = """
            insert into team_players (team_id, circle_id, user_id)
            select id, circle_id, :userId from teams where circle_id = :circleId and chave = :chave
            on conflict do nothing""", nativeQuery = true)
    void insertPlayer(Long circleId, String chave, Long userId);

    Optional<Team> findByCircleIdAndChave(Long circleId, String chave);

    boolean existsByIdAndCircleId(Long id, Long circleId);
}