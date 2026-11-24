package WebApps.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import WebApps.dto.AvistamientoDTO;
import WebApps.services.ApiService;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ApiService apiService;

    public ApiController(ApiService apiService) {
        this.apiService = apiService;
    }

    @GetMapping("/avistamientos/buscar")
    public List<AvistamientoDTO> buscar(@RequestParam(name = "q", defaultValue = "") String q) {
        return apiService.buscarAvistamientos(q);
    }

    @PostMapping("/avistamientos/{id}/evaluar")
    public ResponseEntity<?> evaluar(@PathVariable("id") Integer id, @RequestBody Map<String, Object> payload) {
        try {
            if (!payload.containsKey("nota")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Debe proporcionar una nota"));
            }

            Object notaObj = payload.get("nota");
            int valorNota;
            if (notaObj instanceof Number number) {
                valorNota = number.intValue();
            } else {
                valorNota = Integer.parseInt(notaObj.toString().trim());
            }

            Double nuevoPromedio = apiService.evaluarAvistamiento(id, valorNota);
            String promedioTexto = nuevoPromedio != null ? String.format(Locale.US, "%.1f", nuevoPromedio) : "-";

            return ResponseEntity.ok(Map.of(
                "success", true,
                "avistamientoId", id,
                "nuevoPromedio", promedioTexto
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Error interno al procesar la evaluación"));
        }
    }
}
