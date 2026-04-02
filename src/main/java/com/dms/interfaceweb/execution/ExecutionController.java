package com.dms.interfaceweb.execution;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.service.ProjectQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/executions")
public class ExecutionController {

    private final ExecutionHistoryRepository executionHistoryRepository;
    private final WebViewMapper webViewMapper;
    private final ProjectQueryService projectQueryService;
    private final AccessControlService accessControlService;

    public ExecutionController(ExecutionHistoryRepository executionHistoryRepository,
                               WebViewMapper webViewMapper,
                               ProjectQueryService projectQueryService,
                               AccessControlService accessControlService) {
        this.executionHistoryRepository = executionHistoryRepository;
        this.webViewMapper = webViewMapper;
        this.projectQueryService = projectQueryService;
        this.accessControlService = accessControlService;
    }

    @GetMapping
    public String list(Model model) {
        List<Project> projects = accessControlService.isAdmin()
                ? projectQueryService.findAll()
                : projectQueryService.findAllByIds(accessControlService.readableProjectIds());
        List<ProjectEnvironment> environments = accessControlService.isAdmin()
                ? projectQueryService.findAllEnvironments()
                : projectQueryService.findAllEnvironmentsByProjectIds(accessControlService.readableProjectIds());

        model.addAttribute("pageTitle", "Execution History");
        model.addAttribute("activeMenu", "executions");
        model.addAttribute("executions", executionHistoryRepository.findTop20ByUseYnOrderByCreatedAtDesc("Y").stream()
                .map(webViewMapper::toExecutionHistoryView)
                .toList());
        model.addAttribute("projects", projects.stream().map(webViewMapper::toProjectView).toList());
        model.addAttribute("environments", environments.stream().map(webViewMapper::toDbEnvironmentView).toList());
        return "execution/list";
    }
}
