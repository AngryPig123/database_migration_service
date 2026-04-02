package com.dms.interfaceweb.change;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeType;
import com.dms.domain.change.service.ChangeRequestQueryService;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.service.ProjectQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/change-requests")
public class ChangeRequestController {

    private final ChangeRequestQueryService changeRequestQueryService;
    private final ProjectQueryService projectQueryService;
    private final AccessControlService accessControlService;
    private final WebViewMapper webViewMapper;

    public ChangeRequestController(ChangeRequestQueryService changeRequestQueryService,
                                   ProjectQueryService projectQueryService,
                                   AccessControlService accessControlService,
                                   WebViewMapper webViewMapper) {
        this.changeRequestQueryService = changeRequestQueryService;
        this.projectQueryService = projectQueryService;
        this.accessControlService = accessControlService;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Change Requests");
        model.addAttribute("activeMenu", "change");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll().stream()
                .map(webViewMapper::toChangeRequestView)
                .toList());
        return "change/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        List<Project> projects = accessibleProjects();
        List<ProjectEnvironment> environments = accessControlService.isAdmin()
                ? projectQueryService.findAllEnvironments()
                : projectQueryService.findAllEnvironmentsByProjectIds(accessControlService.readableProjectIds());

        model.addAttribute("pageTitle", "New Change Request");
        model.addAttribute("activeMenu", "change");
        model.addAttribute("form", new ChangeRequestForm());
        model.addAttribute("projects", projects.stream().map(webViewMapper::toProjectView).toList());
        model.addAttribute("environments", environments.stream().map(webViewMapper::toDbEnvironmentView).toList());
        model.addAttribute("changeTypes", ChangeType.values());
        return "change/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Change Request Detail");
        model.addAttribute("activeMenu", "change");
        model.addAttribute("changeRequest", webViewMapper.toChangeRequestView(changeRequestQueryService.findById(id)));
        return "change/detail";
    }

    private List<Project> accessibleProjects() {
        if (accessControlService.isAdmin()) {
            return projectQueryService.findAll();
        }
        return projectQueryService.findAllByIds(accessControlService.readableProjectIds());
    }
}
