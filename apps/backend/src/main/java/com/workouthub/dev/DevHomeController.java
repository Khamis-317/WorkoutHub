package com.workouthub.dev;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** In dev, opening http://localhost:8080 lands on the API explorer. */
@Hidden
@Profile("dev")
@Controller
class DevHomeController {

    @GetMapping("/")
    String home() {
        return "redirect:/scalar";
    }
}
