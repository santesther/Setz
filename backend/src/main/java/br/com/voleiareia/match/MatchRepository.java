package br.com.voleiareia.match;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {
    Optional<Match> findByIdAndSeasonIdAndCircleId(Long id, Long seasonId, Long circleId);
}
