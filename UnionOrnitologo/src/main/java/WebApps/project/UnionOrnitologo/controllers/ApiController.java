package WebApps.project.UnionOrnitologo.controllers;

import WebApps.project.UnionOrnitologo.dto.AvistamientoDTO;
import WebApps.project.UnionOrnitologo.dto.NotaRequestDTO;
import WebApps.project.UnionOrnitologo.dto.NotaResponseDTO;
import WebApps.project.UnionOrnitologo.services.AvistamientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    private final AvistamientoService avistamientoService;

    public ApiController(AvistamientoService avistamientoService) {
        this.avistamientoService = avistamientoService;
    }

    @GetMapping("/avistamientos/buscar")
    public ResponseEntity<Map<String, Object>> buscarAvistamientos(
            @RequestParam(name = "q", required = false, defaultValue = "") String query) {
        List<AvistamientoDTO> resultados = avistamientoService.buscarAvistamientos(query);
        Map<String, Object> response = new HashMap<>();
        response.put("query", query);
        response.put("total", resultados.size());
        response.put("data", resultados);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/avistamientos/{id}/evaluar")
    public ResponseEntity<?> evaluarAvistamiento(
            @PathVariable("id") Integer id,
            @Valid @RequestBody NotaRequestDTO request) {
        try {
            NotaResponseDTO response = avistamientoService.agregarNota(id, request.getNota());
            return ResponseEntity.ok(response);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error al procesar la evaluación: " + e.getMessage()));
        }
    }
}
