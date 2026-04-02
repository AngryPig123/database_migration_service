package com.dms.interfaceweb.dashboard;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.dashboard.service.DashboardService;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.service.ProjectQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping({"/", "/dashboard"})
public class DashboardController {

    private final DashboardService dashboardService;
    private final ProjectQueryService projectQueryService;
    private final AccessControlService accessControlService;
    private final WebViewMapper webViewMapper;

    public DashboardController(DashboardService dashboardService,
                               ProjectQueryService projectQueryService,
                               AccessControlService accessControlService,
                               WebViewMapper webViewMapper) {
        this.dashboardService = dashboardService;
        this.projectQueryService = projectQueryService;
        this.accessControlService = accessControlService;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping
    public String dashboard(@RequestParam(required = false) LocalDate from,
                            @RequestParam(required = false) LocalDate to,
                            @RequestParam(required = false) Long projectId,
                            @RequestParam(required = false) Long environmentId,
                            Model model) {
        List<Project> projects = accessControlService.isAdmin()
                ? projectQueryService.findAll()
                : projectQueryService.findAllByIds(accessControlService.readableProjectIds());
        List<ProjectEnvironment> environments = accessControlService.isAdmin()
                ? projectQueryService.findAllEnvironments()
                : projectQueryService.findAllEnvironmentsByProjectIds(accessControlService.readableProjectIds());

        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("summary", dashboardService.getSummary());
        model.addAttribute("projects", projects.stream().map(webViewMapper::toProjectView).toList());
        model.addAttribute("environments", environments.stream().map(webViewMapper::toDbEnvironmentView).toList());
        model.addAttribute("defaultFrom", from != null ? from : LocalDate.now().minusDays(6));
        model.addAttribute("defaultTo", to != null ? to : LocalDate.now());
        model.addAttribute("defaultProjectId", projectId);
        model.addAttribute("defaultEnvironmentId", environmentId);
        model.addAttribute("dashboardScopeRequired", !accessControlService.isAdmin());
        return "dashboard/index";
    }
}
