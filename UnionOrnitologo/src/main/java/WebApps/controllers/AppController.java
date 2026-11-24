package WebApps.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.ui.Model;

import WebApps.dto.AvistamientoDTO;
import WebApps.services.ApiService;

@Controller
public class AppController {

    private final ApiService apiService;

    public AppController(ApiService apiService) {
        this.apiService = apiService;
    }

    @GetMapping("/")
    public String home(
        @RequestParam(name = "q", required = false) String q,
        Model model
    ) {

        List<AvistamientoDTO> avistamientos;

        if (q == null || q.isBlank()) {
            avistamientos = List.of();
        } else {
            avistamientos = apiService.buscarAvistamientos(q);
        }

        model.addAttribute("q", q);
        model.addAttribute("avistamientos", avistamientos);

        return "LookAvistamiento"; 
    }

    
}