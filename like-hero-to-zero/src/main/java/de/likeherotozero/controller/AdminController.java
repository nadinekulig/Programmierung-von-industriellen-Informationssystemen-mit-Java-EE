package de.likeherotozero.controller;

import de.likeherotozero.dto.EmissionForm;
import de.likeherotozero.model.Emission;
import de.likeherotozero.service.CountryService;
import de.likeherotozero.service.EmissionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EmissionService emissionService;
    private final CountryService countryService;

    public AdminController(
            EmissionService emissionService,
            CountryService countryService) {

        this.emissionService = emissionService;
        this.countryService = countryService;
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

    @GetMapping("/emissions/new")
    public String showCreateForm(Model model) {

        model.addAttribute("emissionForm", new EmissionForm());
        prepareCreateForm(model);

        return "emission-form";
    }

    @PostMapping("/emissions/new")
    public String createEmission(
            @ModelAttribute("emissionForm") EmissionForm emissionForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Bitte überprüfen Sie Ihre Eingaben."
            );

            prepareCreateForm(model);

            return "emission-form";
        }

        try {
            emissionService.createEmission(
                    emissionForm.getCountryId(),
                    emissionForm.getYear(),
                    emissionForm.getCo2Value(),
                    emissionForm.getSource()
            );

        } catch (IllegalArgumentException exception) {
            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            prepareCreateForm(model);

            return "emission-form";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Der Datensatz wurde erfolgreich gespeichert."
        );

        return "redirect:/admin";
    }

    @GetMapping("/emissions/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Emission> existingEmission =
                emissionService.getEmissionById(id);

        if (existingEmission.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Der Emissionsdatensatz existiert nicht."
            );

            return "redirect:/admin";
        }

        Emission emission = existingEmission.get();

        EmissionForm emissionForm = new EmissionForm();

        emissionForm.setCountryId(emission.getCountry().getId());
        emissionForm.setYear(emission.getYear());
        emissionForm.setCo2Value(emission.getCo2Value());
        emissionForm.setSource(emission.getSource());

        model.addAttribute("emissionForm", emissionForm);

        prepareEditForm(model, id);

        return "emission-form";
    }

    @PostMapping("/emissions/edit/{id}")
    public String updateEmission(
            @PathVariable Long id,
            @ModelAttribute("emissionForm") EmissionForm emissionForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (emissionService.getEmissionById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Der Emissionsdatensatz existiert nicht."
            );

            return "redirect:/admin";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "errorMessage",
                    "Bitte überprüfen Sie Ihre Eingaben."
            );

            prepareEditForm(model, id);

            return "emission-form";
        }

        try {
            emissionService.updateEmission(
                    id,
                    emissionForm.getCountryId(),
                    emissionForm.getYear(),
                    emissionForm.getCo2Value(),
                    emissionForm.getSource()
            );

        } catch (IllegalArgumentException exception) {
            model.addAttribute(
                    "errorMessage",
                    exception.getMessage()
            );

            prepareEditForm(model, id);

            return "emission-form";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Der Datensatz wurde erfolgreich aktualisiert."
        );

        return "redirect:/admin";
    }

    private void prepareCreateForm(Model model) {

        model.addAttribute(
                "countries",
                countryService.getAllCountries()
        );

        model.addAttribute("pageTitle", "Datensatz hinzufügen");
        model.addAttribute("formAction", "/admin/emissions/new");
        model.addAttribute("editMode", false);
    }

    private void prepareEditForm(Model model, Long id) {

        model.addAttribute(
                "countries",
                countryService.getAllCountries()
        );

        model.addAttribute("pageTitle", "Datensatz bearbeiten");
        model.addAttribute("formAction", "/admin/emissions/edit/" + id);
        model.addAttribute("editMode", true);
    }
}