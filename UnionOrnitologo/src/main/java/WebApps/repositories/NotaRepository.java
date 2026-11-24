package WebApps.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import WebApps.models.Nota;
import java.util.List;

@Repository
public interface NotaRepository extends JpaRepository<Nota, Integer> {

    @Query("SELECT AVG(n.nota) FROM Nota n WHERE n.avistamiento.id = :avistamientoId")
    Double calcularPromedioPorAvistamientoId(@Param("avistamientoId") Integer avistamientoId);

    List<Nota> findByAvistamientoId(Integer avistamientoId);

    long countByAvistamientoId(Integer avistamientoId);
}
