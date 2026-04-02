package com.dms.interfaceweb.common;

import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalViewAdvice {

    @ModelAttribute("sideMenus")
    public List<MenuItem> sideMenus(Authentication authentication) {
        boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
        List<MenuItem> menus = new ArrayList<>();
        menus.add(new MenuItem("dashboard", "Dashboard", "/dashboard"));
        menus.add(new MenuItem("projects", "Projects", "/projects"));
        menus.add(new MenuItem("change", "Change Requests", "/change-requests"));
        menus.add(new MenuItem("reviews", "Reviews", "/reviews/pending"));
        menus.add(new MenuItem("approvals", "Approvals", "/approvals/pending"));
        menus.add(new MenuItem("migrations", "Migrations", "/migrations"));
        menus.add(new MenuItem("executions", "Executions", "/executions"));
        menus.add(new MenuItem("help", "Help", "/help"));
        if (isAdmin) {
            menus.add(new MenuItem("admin", "Admin", "/admin/permissions"));
        }
        return menus;
    }

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        return authentication != null ? authentication.getName() : "";
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        return hasRole(authentication, "ROLE_ADMIN");
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    public record MenuItem(String key, String label, String path) {
    }
}
