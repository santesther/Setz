package br.com.voleiareia.circle;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CircleRepository extends JpaRepository<Circle, Long> {
    Optional<Circle> findByCodigoConvite(String codigoConvite);

    @Modifying @Query(value = "delete from matches where circle_id = :id", nativeQuery = true)
    void apagarPartidas(Long id);

    @Modifying @Query(value = "delete from teams where circle_id = :id", nativeQuery = true)
    void apagarDuplas(Long id);

    @Modifying @Query(value = "delete from seasons where circle_id = :id", nativeQuery = true)
    void apagarTemporadas(Long id);

    @Modifying @Query(value = "delete from circle_members where circle_id = :id", nativeQuery = true)
    void apagarMembros(Long id);

    @Modifying @Query(value = "delete from circles where id = :id", nativeQuery = true)
    void apagarCirculo(Long id);
}
