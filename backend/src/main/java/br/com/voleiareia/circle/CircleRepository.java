package br.com.voleiareia.circle;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CircleRepository extends JpaRepository<Circle, Long> {
    Optional<Circle> findByCodigoConvite(String codigoConvite);
}
