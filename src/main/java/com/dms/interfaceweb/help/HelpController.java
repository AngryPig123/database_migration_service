package com.dms.interfaceweb.help;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/help")
public class HelpController {

    @GetMapping
    public String help(Model model) {
        model.addAttribute("pageTitle", "Help");
        model.addAttribute("activeMenu", "help");
        return "help/index";
    }
}
