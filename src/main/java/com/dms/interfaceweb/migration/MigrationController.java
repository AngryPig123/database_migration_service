package com.dms.interfaceweb.migration;

import com.dms.domain.migration.repository.MigrationMappingRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/migrations")
public class MigrationController {

    private final MigrationMappingRepository migrationMappingRepository;

    public MigrationController(MigrationMappingRepository migrationMappingRepository) {
        this.migrationMappingRepository = migrationMappingRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Migration");
        model.addAttribute("activeMenu", "migrations");
        model.addAttribute("migrations", migrationMappingRepository.findAll());
        return "migration/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Migration 상세");
        model.addAttribute("activeMenu", "migrations");
        model.addAttribute("migration", migrationMappingRepository.findById(id).orElseThrow());
        return "migration/detail";
    }
}
