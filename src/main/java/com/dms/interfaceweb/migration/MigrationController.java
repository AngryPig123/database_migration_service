package com.dms.interfaceweb.migration;

import com.dms.domain.migration.repository.MigrationMappingRepository;
import com.dms.interfaceweb.mapper.WebViewMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/migrations")
public class MigrationController {

    private final MigrationMappingRepository migrationMappingRepository;
    private final WebViewMapper webViewMapper;

    public MigrationController(MigrationMappingRepository migrationMappingRepository,
                               WebViewMapper webViewMapper) {
        this.migrationMappingRepository = migrationMappingRepository;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Migrations");
        model.addAttribute("activeMenu", "migrations");
        model.addAttribute("migrations", migrationMappingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(webViewMapper::toMigrationView)
                .toList());
        return "migration/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Migration Detail");
        model.addAttribute("activeMenu", "migrations");
        model.addAttribute("migration", webViewMapper.toMigrationView(
                migrationMappingRepository.findById(id).orElseThrow()
        ));
        return "migration/detail";
    }
}
