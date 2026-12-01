package de.likeherotozero.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(name = "error", required = false)
            String error,
            Model model) {

        if (error != null) {
            model.addAttribute(
                    "errorMessage",
                    "Benutzername oder Passwort ist ungültig."
            );
        }

        return "login";
    }
}