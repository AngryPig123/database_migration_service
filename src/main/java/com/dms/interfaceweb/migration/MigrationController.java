package com.dms.interfaceweb.migration;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.service.ChangeRequestQueryService;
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
    private final ChangeRequestQueryService changeRequestQueryService;
    private final AccessControlService accessControlService;

    public MigrationController(MigrationMappingRepository migrationMappingRepository,
                               WebViewMapper webViewMapper,
                               ChangeRequestQueryService changeRequestQueryService,
                               AccessControlService accessControlService) {
        this.migrationMappingRepository = migrationMappingRepository;
        this.webViewMapper = webViewMapper;
        this.changeRequestQueryService = changeRequestQueryService;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Migrations");
        model.addAttribute("activeMenu", "migrations");
        model.addAttribute("migrations", migrationMappingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(webViewMapper::toMigrationView)
                .toList());
        model.addAttribute("candidateRequests", changeRequestQueryService.findAll().stream()
                .filter(changeRequest -> changeRequest.getStatus() == ChangeRequestStatus.APPROVED
                        || changeRequest.getStatus() == ChangeRequestStatus.GENERATED
                        || changeRequest.getStatus() == ChangeRequestStatus.APPLIED
                        || changeRequest.getStatus() == ChangeRequestStatus.FAILED)
                .filter(changeRequest -> accessControlService.isAdmin()
                        || accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .map(webViewMapper::toChangeRequestView)
                .toList());
        model.addAttribute("canExecuteMigrations", accessControlService.isAdmin());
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
