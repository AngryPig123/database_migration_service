package com.dms.interfaceweb.admin;

import com.dms.domain.access.dto.PermissionRequest;
import com.dms.domain.access.entity.PermissionLevel;
import com.dms.domain.access.mapper.PermissionMapper;
import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.access.service.PermissionService;
import com.dms.common.error.RequestValidationException;
import com.dms.domain.project.service.ProjectQueryService;
import com.dms.domain.user.mapper.UserMapper;
import com.dms.domain.user.service.UserApiService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserApiService userApiService;
    private final ProjectQueryService projectQueryService;
    private final PermissionService permissionService;
    private final PermissionMapper permissionMapper;
    private final AccessControlService accessControlService;
    private final UserMapper userMapper;
    private final WebViewMapper webViewMapper;

    public AdminController(UserApiService userApiService,
                           ProjectQueryService projectQueryService,
                           PermissionService permissionService,
                           PermissionMapper permissionMapper,
                           AccessControlService accessControlService,
                           UserMapper userMapper,
                           WebViewMapper webViewMapper) {
        this.userApiService = userApiService;
        this.projectQueryService = projectQueryService;
        this.permissionService = permissionService;
        this.permissionMapper = permissionMapper;
        this.accessControlService = accessControlService;
        this.userMapper = userMapper;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping("/permissions")
    public String permissions(@RequestParam(required = false) Long userId, Model model) {
        accessControlService.checkPermissionAdmin();
        model.addAttribute("pageTitle", "Permission Management");
        model.addAttribute("activeMenu", "admin");
        model.addAttribute("users", userApiService.findAllActive().stream()
                .map(userMapper::toResponse)
                .map(webViewMapper::toUserView)
                .toList());
        model.addAttribute("projects", projectQueryService.findAll().stream().map(webViewMapper::toProjectView).toList());
        model.addAttribute("environments", projectQueryService.findAllEnvironments().stream()
                .map(webViewMapper::toDbEnvironmentView)
                .toList());
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedPermissions", userId != null
                ? permissionService.findByUser(userId).stream()
                .map(permissionMapper::toResponse)
                .map(webViewMapper::toPermissionView)
                .toList()
                : java.util.List.of());
        model.addAttribute("permissionLevels", PermissionLevel.values());
        if (!model.containsAttribute("permissionForm")) {
            PermissionForm form = new PermissionForm();
            form.setUserId(userId);
            form.setPermissionLevel(PermissionLevel.READ);
            model.addAttribute("permissionForm", form);
        }
        return "admin/permissions";
    }

    @PostMapping("/permissions")
    public String createPermission(@Valid @ModelAttribute("permissionForm") PermissionForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        accessControlService.checkPermissionAdmin();
        if (bindingResult.hasErrors()) {
            return permissions(form.getUserId(), model);
        }
        try {
            permissionService.create(form.getUserId(),
                    new PermissionRequest(form.getProjectId(), form.getEnvironmentId(), form.getPermissionLevel()));
        } catch (RequestValidationException ex) {
            ex.getFieldErrors().forEach(error -> bindingResult.rejectValue(error.field(), error.code(), error.message()));
            return permissions(form.getUserId(), model);
        }
        redirectAttributes.addFlashAttribute("successMessage", "Permission saved successfully.");
        return "redirect:/admin/permissions?userId=" + form.getUserId();
    }

    @PostMapping("/permissions/{permissionId}/delete")
    public String deletePermission(@PathVariable Long permissionId,
                                   @RequestParam Long userId,
                                   RedirectAttributes redirectAttributes) {
        accessControlService.checkPermissionAdmin();
        permissionService.delete(permissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Permission revoked successfully.");
        return "redirect:/admin/permissions?userId=" + userId;
    }

    @GetMapping("/permission-guide")
    public String permissionGuide(Model model) {
        accessControlService.checkPermissionAdmin();
        model.addAttribute("pageTitle", "Permission Guide");
        model.addAttribute("activeMenu", "admin");
        return "admin/permission-guide";
    }
}
