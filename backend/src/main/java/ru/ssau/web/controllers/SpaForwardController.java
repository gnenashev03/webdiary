package ru.ssau.web.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    @GetMapping({
            "/login",
            "/register",
            "/diary",
            "/profile",
            "/mood-history",
            "/tests",
            "/entries/new",
            "/entries/{id:[0-9]+}/edit"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
