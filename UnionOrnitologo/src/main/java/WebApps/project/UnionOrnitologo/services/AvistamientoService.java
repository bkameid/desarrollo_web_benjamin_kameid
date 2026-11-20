package WebApps.project.UnionOrnitologo.services;

import WebApps.project.UnionOrnitologo.dto.AvistamientoDTO;
import WebApps.project.UnionOrnitologo.dto.NotaResponseDTO;
import WebApps.project.UnionOrnitologo.models.Avistamiento;
import WebApps.project.UnionOrnitologo.models.Nota;
import WebApps.project.UnionOrnitologo.models.Voluntario;
import WebApps.project.UnionOrnitologo.repositories.AvistamientoRepository;
import WebApps.project.UnionOrnitologo.repositories.NotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AvistamientoService {

    private final AvistamientoRepository avistamientoRepository;
    private final NotaRepository notaRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public AvistamientoService(AvistamientoRepository avistamientoRepository, NotaRepository notaRepository) {
        this.avistamientoRepository = avistamientoRepository;
        this.notaRepository = notaRepository;
    }

    @Transactional(readOnly = true)
    public List<AvistamientoDTO> buscarAvistamientos(String term) {
        if (term == null || term.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String cleanTerm = term.trim();
        List<Avistamiento> list = avistamientoRepository.buscarPorTermino(cleanTerm);

        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AvistamientoDTO> obtenerTodos() {
        List<Avistamiento> list = avistamientoRepository.findAllWithRelations();
        return list.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Transactional
    public NotaResponseDTO agregarNota(Integer avistamientoId, Integer notaValor) {
        if (notaValor == null || notaValor < 1 || notaValor > 7) {
            throw new IllegalArgumentException("La nota debe ser un número entero entre 1 y 7, ambos inclusives.");
        }

        Avistamiento avistamiento = avistamientoRepository.findById(avistamientoId)
                .orElseThrow(() -> new NoSuchElementException("Avistamiento con ID " + avistamientoId + " no encontrado."));

        Nota nuevaNota = new Nota(avistamiento, notaValor);
        notaRepository.save(nuevaNota);

        Double nuevoPromedio = notaRepository.calcularPromedioPorAvistamientoId(avistamientoId);
        long totalNotas = notaRepository.countByAvistamientoId(avistamientoId);

        String promedioTexto = (nuevoPromedio != null)
                ? String.format(Locale.US, "%.1f", nuevoPromedio)
                : "-";

        return new NotaResponseDTO(
                true,
                "Nota agregada correctamente.",
                avistamientoId,
                notaValor,
                nuevoPromedio,
                promedioTexto,
                totalNotas
        );
    }

    private AvistamientoDTO convertToDTO(Avistamiento a) {
        AvistamientoDTO dto = new AvistamientoDTO();
        dto.setId(a.getId());
        dto.setVoluntario(a.getVoluntario() != null ? a.getVoluntario().getNombre() : "Desconocido");
        dto.setFecha(a.getFechaHora() != null ? a.getFechaHora().format(DATE_FORMATTER) : "");
        dto.setAve(a.getAve() != null ? a.getAve().getNombre() : "Sin ave");
        dto.setLugar(a.getLugar() != null ? a.getLugar() : "");
        dto.setDescripcion(a.getDescripcion());

        // Extraer nombre de comuna
        String comuna = extraerComuna(a.getLugar(), a.getVoluntario());
        dto.setComuna(comuna);

        // Foto desde registros si existe
        if (a.getRegistros() != null && !a.getRegistros().isEmpty()) {
            dto.setRutaArchivo(a.getRegistros().get(0).getRutaArchivo());
        }

        // Calcular promedio de notas
        Double promedio = notaRepository.calcularPromedioPorAvistamientoId(a.getId());
        long totalNotas = notaRepository.countByAvistamientoId(a.getId());
        dto.setNotaPromedio(promedio);
        dto.setTotalNotas(totalNotas);
        dto.setPromedioTexto(promedio != null ? String.format(Locale.US, "%.1f", promedio) : "-");

        return dto;
    }

    private String extraerComuna(String lugar, Voluntario voluntario) {
        if (lugar != null && !lugar.trim().isEmpty()) {
            String[] parts = lugar.split(",");
            String part0 = parts[0].trim();
            if (!part0.isEmpty()) {
                return part0;
            }
        }
        if (voluntario != null && voluntario.getComuna() != null) {
            return voluntario.getComuna().getNombre();
        }
        return "No especificada";
    }
}
