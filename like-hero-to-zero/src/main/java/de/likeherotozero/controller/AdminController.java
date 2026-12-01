package de.likeherotozero.controller;

import de.likeherotozero.model.Emission;
import de.likeherotozero.service.EmissionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EmissionService emissionService;

    public AdminController(EmissionService emissionService) {
        this.emissionService = emissionService;
    }

    @GetMapping
    public String showAdminPage(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "country-asc") String sort,
            Model model) {

        List<Emission> emissions =
                emissionService.searchAllEmissions(search, year, sort);

        List<Integer> availableYears =
                emissionService.getAvailableYears();

        model.addAttribute("emissions", emissions);
        model.addAttribute("availableYears", availableYears);
        model.addAttribute("search", search);
        model.addAttribute("year", year);
        model.addAttribute("sort", sort);

        return "admin";
    }
}