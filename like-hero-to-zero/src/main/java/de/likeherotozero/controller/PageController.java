package de.likeherotozero.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/impressum")
    public String showImpressum() {
        return "impressum";
    }

    @GetMapping("/datenschutz")
    public String showDatenschutz() {
        return "datenschutz";
    }
}