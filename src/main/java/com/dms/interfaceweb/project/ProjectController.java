package com.dms.interfaceweb.project;

import com.dms.common.error.DbConnectionTestException;
import com.dms.common.error.DuplicateResourceException;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.project.dto.DbEnvironmentCreateRequest;
import com.dms.domain.project.dto.DbEnvironmentUpdateRequest;
import com.dms.domain.project.dto.ProjectCreateRequest;
import com.dms.domain.project.dto.ProjectUpdateRequest;
import com.dms.domain.project.entity.Project;
import com.dms.domain.project.entity.ProjectEnvironment;
import com.dms.domain.project.service.DbEnvironmentService;
import com.dms.domain.project.service.ProjectApiService;
import com.dms.domain.project.service.ProjectQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import com.dms.interfaceweb.viewmodel.ProjectView;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectQueryService projectQueryService;
    private final ProjectApiService projectApiService;
    private final DbEnvironmentService dbEnvironmentService;
    private final AccessControlService accessControlService;
    private final WebViewMapper webViewMapper;

    public ProjectController(ProjectQueryService projectQueryService,
                             ProjectApiService projectApiService,
                             DbEnvironmentService dbEnvironmentService,
                             AccessControlService accessControlService,
                             WebViewMapper webViewMapper) {
        this.projectQueryService = projectQueryService;
        this.projectApiService = projectApiService;
        this.dbEnvironmentService = dbEnvironmentService;
        this.accessControlService = accessControlService;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editProjectId, Model model) {
        List<ProjectView> projects = accessibleProjects().stream().map(webViewMapper::toProjectView).toList();
        model.addAttribute("pageTitle", "Project Management");
        model.addAttribute("activeMenu", "projects");
        model.addAttribute("projects", projects);
        model.addAttribute("canCreateProject", accessControlService.isAdmin());
        model.addAttribute("writableProjectIds", projects.stream()
                .map(ProjectView::id)
                .filter(accessControlService::hasProjectWriteAccess)
                .toList());
        model.addAttribute("editingProjectId", editProjectId);

        if (!model.containsAttribute("projectForm")) {
            model.addAttribute("projectForm", buildProjectForm(editProjectId));
        }
        return "projects/list";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("projectForm") ProjectForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Project Management");
            model.addAttribute("activeMenu", "projects");
            List<ProjectView> projects = accessibleProjects().stream().map(webViewMapper::toProjectView).toList();
            model.addAttribute("projects", projects);
            model.addAttribute("canCreateProject", accessControlService.isAdmin());
            model.addAttribute("writableProjectIds", projects.stream()
                    .map(ProjectView::id)
                    .filter(accessControlService::hasProjectWriteAccess)
                    .toList());
            model.addAttribute("editingProjectId", form.getProjectId());
            return "projects/list";
        }

        if (form.getProjectId() == null) {
            accessControlService.checkPermissionAdmin();
            projectApiService.create(new ProjectCreateRequest(form.getProjectCode(), form.getProjectName(), form.getDescription()));
            redirectAttributes.addFlashAttribute("successMessage", "Project created successfully.");
        } else {
            accessControlService.checkProjectWrite(form.getProjectId());
            projectApiService.update(form.getProjectId(), new ProjectUpdateRequest(form.getProjectName(), form.getDescription()));
            redirectAttributes.addFlashAttribute("successMessage", "Project updated successfully.");
        }
        return "redirect:/projects";
    }

    @PostMapping("/{projectId}/delete")
    public String delete(@PathVariable Long projectId, RedirectAttributes redirectAttributes) {
        accessControlService.checkProjectWrite(projectId);
        projectApiService.delete(projectId);
        redirectAttributes.addFlashAttribute("successMessage", "Project archived. It is now hidden from active lists.");
        return "redirect:/projects";
    }

    @GetMapping("/{projectId}")
    public String detail(@PathVariable Long projectId,
                         @RequestParam(required = false) Long editEnvironmentId,
                         Model model) {
        accessControlService.checkProjectRead(projectId);
        Project project = projectQueryService.findProject(projectId);
        List<ProjectEnvironment> environments = projectQueryService.findEnvironments(projectId);

        model.addAttribute("pageTitle", "DB Environment Management");
        model.addAttribute("activeMenu", "projects");
        model.addAttribute("project", webViewMapper.toProjectView(project));
        model.addAttribute("environments", environments.stream().map(webViewMapper::toDbEnvironmentView).toList());
        model.addAttribute("canManageEnvironment", accessControlService.hasProjectWriteAccess(projectId));
        model.addAttribute("editingEnvironmentId", editEnvironmentId);

        if (!model.containsAttribute("environmentForm")) {
            model.addAttribute("environmentForm", buildEnvironmentForm(projectId, editEnvironmentId));
        }
        return "projects/detail";
    }

    @PostMapping("/{projectId}/environments/save")
    public String saveEnvironment(@PathVariable Long projectId,
                                  @Valid @ModelAttribute("environmentForm") DbEnvironmentForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        accessControlService.checkProjectRead(projectId);
        if (bindingResult.hasErrors()) {
            populateProjectDetail(model, projectId, form.getEnvironmentId(), form);
            return "projects/detail";
        }

        try {
            if (form.getEnvironmentId() == null) {
                accessControlService.checkProjectWrite(projectId);
                dbEnvironmentService.create(projectId, new DbEnvironmentCreateRequest(
                        form.getEnvCode(),
                        form.getEnvName(),
                        form.getDbType(),
                        form.getHost(),
                        form.getPort(),
                        form.getDbName(),
                        form.getUsername(),
                        form.getPassword(),
                        form.getDescription(),
                        form.isRunConnectionTestOnSave()
                ));
                redirectAttributes.addFlashAttribute("successMessage", "DB environment created successfully.");
            } else {
                accessControlService.checkEnvironmentWrite(form.getEnvironmentId());
                dbEnvironmentService.update(form.getEnvironmentId(), new DbEnvironmentUpdateRequest(
                        form.getEnvName(),
                        form.getDbType(),
                        form.getHost(),
                        form.getPort(),
                        form.getDbName(),
                        form.getUsername(),
                        form.getPassword(),
                        form.getDescription(),
                        form.isRunConnectionTestOnSave()
                ));
                redirectAttributes.addFlashAttribute("successMessage", "DB environment updated successfully.");
            }
            return "redirect:/projects/" + projectId;
        } catch (DuplicateResourceException ex) {
            addDuplicateErrors(bindingResult, form);
        } catch (DbConnectionTestException ex) {
            bindingResult.reject("connectionTestFailed", ex.getMessage());
        }

        populateProjectDetail(model, projectId, form.getEnvironmentId(), form);
        return "projects/detail";
    }

    @PostMapping("/{projectId}/environments/{environmentId}/delete")
    public String deleteEnvironment(@PathVariable Long projectId,
                                    @PathVariable Long environmentId,
                                    RedirectAttributes redirectAttributes) {
        accessControlService.checkEnvironmentWrite(environmentId);
        dbEnvironmentService.delete(environmentId);
        redirectAttributes.addFlashAttribute("successMessage", "DB environment archived. No database objects were deleted.");
        return "redirect:/projects/" + projectId;
    }

    private void populateProjectDetail(Model model, Long projectId, Long editEnvironmentId, DbEnvironmentForm form) {
        model.addAttribute("pageTitle", "DB Environment Management");
        model.addAttribute("activeMenu", "projects");
        model.addAttribute("project", webViewMapper.toProjectView(projectQueryService.findProject(projectId)));
        model.addAttribute("environments", projectQueryService.findEnvironments(projectId).stream()
                .map(webViewMapper::toDbEnvironmentView)
                .toList());
        model.addAttribute("canManageEnvironment", accessControlService.hasProjectWriteAccess(projectId));
        model.addAttribute("editingEnvironmentId", editEnvironmentId);
        model.addAttribute("environmentForm", form);
    }

    private List<Project> accessibleProjects() {
        if (accessControlService.isAdmin()) {
            return projectQueryService.findAll();
        }
        return projectQueryService.findAllByIds(accessControlService.readableProjectIds());
    }

    private ProjectForm buildProjectForm(Long editProjectId) {
        ProjectForm form = new ProjectForm();
        if (editProjectId != null) {
            Project project = projectQueryService.findProject(editProjectId);
            accessControlService.checkProjectRead(project.getId());
            form.setProjectId(project.getId());
            form.setProjectCode(project.getCode());
            form.setProjectName(project.getName());
            form.setDescription(project.getDescription());
        }
        return form;
    }

    private DbEnvironmentForm buildEnvironmentForm(Long projectId, Long editEnvironmentId) {
        DbEnvironmentForm form = new DbEnvironmentForm();
        form.setDbType("POSTGRESQL");
        form.setPort(5432);
        if (editEnvironmentId != null) {
            ProjectEnvironment environment = projectQueryService.findEnvironment(editEnvironmentId);
            if (!environment.getProject().getId().equals(projectId)) {
                throw new IllegalArgumentException("Selected environment does not belong to this project.");
            }
            form.setEnvironmentId(environment.getId());
            form.setEnvCode(environment.getCode());
            form.setEnvName(environment.getName());
            form.setDbType(environment.getDbType());
            form.setHost(environment.getHost());
            form.setPort(environment.getPort());
            form.setDbName(environment.getDbName());
            form.setUsername(environment.getUsername());
            form.setPassword(environment.getPasswordEnc());
            form.setDescription(environment.getDescription());
        }
        return form;
    }

    private void addDuplicateErrors(BindingResult bindingResult, DbEnvironmentForm form) {
        String message = "The same DB type, host, port, and DB name combination is already registered.";
        bindingResult.addError(new FieldError("environmentForm", "dbType", form.getDbType(), false, null, null, message));
        bindingResult.addError(new FieldError("environmentForm", "host", form.getHost(), false, null, null, message));
        bindingResult.addError(new FieldError("environmentForm", "port", form.getPort(), false, null, null, message));
        bindingResult.addError(new FieldError("environmentForm", "dbName", form.getDbName(), false, null, null, message));
    }
}
