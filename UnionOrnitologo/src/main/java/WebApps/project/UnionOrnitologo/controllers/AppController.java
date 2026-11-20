package WebApps.project.UnionOrnitologo.controllers;

import WebApps.project.UnionOrnitologo.services.AvistamientoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppController {

    private final AvistamientoService avistamientoService;

    public AppController(AvistamientoService avistamientoService) {
        this.avistamientoService = avistamientoService;
    }

    @GetMapping({"/", "/buscador"})
    public String buscadorPage(Model model) {
        return "buscador";
    }

    @GetMapping("/avistamientos")
    public String avistamientosPage(Model model) {
        model.addAttribute("avistamientos", avistamientoService.obtenerTodos());
        return "avistamientos";
    }

    @GetMapping("/aboutus")
    public String aboutUsPage() {
        return "aboutus";
    }

    @GetMapping("/voluntario")
    public String voluntarioPage() {
        return "voluntario";
    }

    @GetMapping("/reporte")
    public String reportePage() {
        return "reporte";
    }
}
