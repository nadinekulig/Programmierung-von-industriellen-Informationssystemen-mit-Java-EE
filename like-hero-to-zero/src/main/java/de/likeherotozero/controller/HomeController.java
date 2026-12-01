package de.likeherotozero.controller;

import de.likeherotozero.model.Emission;
import de.likeherotozero.service.EmissionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final EmissionService emissionService;

    public HomeController(EmissionService emissionService) {
        this.emissionService = emissionService;
    }

    @GetMapping("/")
    public String showHomePage(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "country-asc") String sort,
            Model model) {

        List<Emission> emissions =
                emissionService.searchLatestEmissions(search, sort);

        model.addAttribute("emissions", emissions);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);

        return "index";
    }
}