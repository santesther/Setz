package br.com.voleiareia.season;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface SeasonRepository extends JpaRepository<Season, Long> {
    Optional<Season> findByIdAndCircleId(Long id, Long circleId);

    /** FOR SHARE: registros simultâneos convivem, mas o encerramento espera por eles. */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select s from Season s where s.id = :id and s.circle.id = :circleId")
    Optional<Season> lockShared(Long id, Long circleId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Season s where s.id = :id and s.circle.id = :circleId")
    Optional<Season> lockExclusive(Long id, Long circleId);

    List<Season> findByCircleIdOrderByDataInicioDesc(Long circleId);

    @Query(value = "select count(*) from matches where season_id = :id and (game_date < :inicio or game_date > :fim)",
            nativeQuery = true)
    long partidasFora(Long id, LocalDate inicio, LocalDate fim);

    boolean existsByCircleIdAndStatusNot(Long circleId, SeasonStatus status);

    boolean existsByCircleIdAndStatus(Long circleId, SeasonStatus status);

    @Query("select s.id as id, s.circle.id as circleId from Season s where s.status = 'ATIVA' and s.dataFim < :hoje")
    List<Vencida> findVencidas(LocalDate hoje);

    @Query("""
            select s.id as id, s.circle.id as circleId from Season s
            where s.status = 'PLANEJADA' and s.circle.ativo = true and s.dataInicio <= :hoje and s.dataFim >= :hoje""")
    List<Vencida> findParaAtivar(LocalDate hoje);

    interface Vencida { Long getId(); Long getCircleId(); }
}
