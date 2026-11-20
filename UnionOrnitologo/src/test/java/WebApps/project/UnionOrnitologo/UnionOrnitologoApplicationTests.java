package WebApps.project.UnionOrnitologo;

import WebApps.project.UnionOrnitologo.dto.AvistamientoDTO;
import WebApps.project.UnionOrnitologo.dto.NotaResponseDTO;
import WebApps.project.UnionOrnitologo.models.Avistamiento;
import WebApps.project.UnionOrnitologo.repositories.AvistamientoRepository;
import WebApps.project.UnionOrnitologo.services.AvistamientoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UnionOrnitologoApplicationTests {

    @Autowired
    private AvistamientoService avistamientoService;

    @Autowired
    private AvistamientoRepository avistamientoRepository;

    @Test
    @DisplayName("Context loads properly")
    void contextLoads() {
        assertThat(avistamientoService).isNotNull();
    }

    @Test
    @DisplayName("Search returns results matching bird, volunteer, or commune")
    void testBuscarAvistamientos() {
        List<AvistamientoDTO> resultados = avistamientoService.buscarAvistamientos("vitacura");
        assertNotNull(resultados);
        assertFalse(resultados.isEmpty());

        AvistamientoDTO primerResultado = resultados.get(0);
        assertNotNull(primerResultado.getAve());
        assertNotNull(primerResultado.getVoluntario());
        assertNotNull(primerResultado.getComuna());
        assertNotNull(primerResultado.getFecha());
        assertNotNull(primerResultado.getPromedioTexto());
    }

    @Test
    @DisplayName("Search with unmatched term returns empty list")
    void testBuscarInexistente() {
        List<AvistamientoDTO> resultados = avistamientoService.buscarAvistamientos("termino_inexistente_12345");
        assertNotNull(resultados);
        assertTrue(resultados.isEmpty());
    }

    @Test
    @DisplayName("Adding valid note (1-7) updates average correctly")
    void testAgregarNotaValida() {
        List<Avistamiento> list = avistamientoRepository.findAll();
        assertFalse(list.isEmpty());
        Integer avistamientoId = list.get(0).getId();

        NotaResponseDTO response = avistamientoService.agregarNota(avistamientoId, 6);
        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals(avistamientoId, response.getAvistamientoId());
        assertEquals(6, response.getNotaAgregada());
        assertNotNull(response.getPromedioTexto());
        assertNotEquals("-", response.getPromedioTexto());
    }

    @Test
    @DisplayName("Adding invalid note (< 1 or > 7) throws IllegalArgumentException")
    void testAgregarNotaInvalida() {
        List<Avistamiento> list = avistamientoRepository.findAll();
        assertFalse(list.isEmpty());
        Integer avistamientoId = list.get(0).getId();

        assertThrows(IllegalArgumentException.class, () -> {
            avistamientoService.agregarNota(avistamientoId, 0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            avistamientoService.agregarNota(avistamientoId, 8);
        });
    }
}
