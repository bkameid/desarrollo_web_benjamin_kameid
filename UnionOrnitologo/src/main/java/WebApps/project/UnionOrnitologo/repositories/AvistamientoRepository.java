package WebApps.project.UnionOrnitologo.repositories;

import WebApps.project.UnionOrnitologo.models.Avistamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvistamientoRepository extends JpaRepository<Avistamiento, Integer> {

    @Query("""
        SELECT DISTINCT a FROM Avistamiento a
        JOIN FETCH a.voluntario v
        JOIN FETCH a.ave ave
        LEFT JOIN FETCH v.comuna c
        WHERE LOWER(ave.nombre) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(v.nombre) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(a.lugar) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :term, '%'))
        ORDER BY a.fechaHora DESC
    """)
    List<Avistamiento> buscarPorTermino(@Param("term") String term);

    @Query("""
        SELECT DISTINCT a FROM Avistamiento a
        JOIN FETCH a.voluntario v
        JOIN FETCH a.ave ave
        LEFT JOIN FETCH v.comuna c
        ORDER BY a.fechaHora DESC
    """)
    List<Avistamiento> findAllWithRelations();
}
