package WebApps.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import WebApps.dto.AvistamientoDTO;
import WebApps.models.Avistamiento;
import WebApps.models.Nota;
import WebApps.repositories.AvistamientoRepository;
import WebApps.repositories.NotaRepository;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class ApiService {

    private final AvistamientoRepository avistamientoRepository;
    private final NotaRepository notaRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault());

    public ApiService(AvistamientoRepository avistamientoRepository, NotaRepository notaRepository) {
        this.avistamientoRepository = avistamientoRepository;
        this.notaRepository = notaRepository;
    }

    @Transactional(readOnly = true)
    public List<AvistamientoDTO> buscarAvistamientos(String term) {
        if (term == null || term.trim().isEmpty()) {
            return List.of();
        }

        List<Avistamiento> avistamientos = avistamientoRepository.buscarPorTermino(term.trim());
        List<AvistamientoDTO> resultado = new ArrayList<>();

        for (Avistamiento a : avistamientos) {
            AvistamientoDTO dto = new AvistamientoDTO();
            dto.setId(a.getId());
            dto.setLugar(a.getLugar());
            dto.setDescripcion(a.getDescripcion());

            if (a.getAve() != null) {
                dto.setAve(a.getAve().getNombre());
            }

            if (a.getVoluntario() != null) {
                dto.setVoluntario(a.getVoluntario().getNombre());
                if (a.getVoluntario().getComuna() != null) {
                    dto.setComuna(a.getVoluntario().getComuna().getNombre());
                }
            }

            if (a.getFechaHora() != null) {
                dto.setFecha(a.getFechaHora().format(DATE_FORMATTER));
            }

            Double promedio = notaRepository.calcularPromedioPorAvistamientoId(a.getId());
            long total = notaRepository.countByAvistamientoId(a.getId());
            dto.setTotalNotas(total);

            if (promedio != null && total > 0) {
                dto.setPromedio(promedio);
                dto.setNota(String.format(Locale.US, "%.1f", promedio));
            } else {
                dto.setPromedio(null);
                dto.setNota("-");
            }

            resultado.add(dto);
        }

        return resultado;
    }

    @Transactional
    public Double evaluarAvistamiento(Integer avistamientoId, Integer valorNota) {
        if (valorNota == null || valorNota < 1 || valorNota > 7) {
            throw new IllegalArgumentException("La nota debe ser un número entero entre 1 y 7.");
        }

        Optional<Avistamiento> avistamientoOpt = avistamientoRepository.findById(avistamientoId);
        if (avistamientoOpt.isEmpty()) {
            throw new IllegalArgumentException("El avistamiento no existe.");
        }

        Nota nuevaNota = new Nota(avistamientoOpt.get(), valorNota);
        notaRepository.save(nuevaNota);

        return notaRepository.calcularPromedioPorAvistamientoId(avistamientoId);
    }
}
