package com.dms.interfaceweb.approval;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.approval.entity.ApprovalStatus;
import com.dms.domain.change.service.ChangeRequestQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/approvals")
public class ApprovalController {

    private final ChangeRequestQueryService changeRequestQueryService;
    private final WebViewMapper webViewMapper;
    private final AccessControlService accessControlService;

    public ApprovalController(ChangeRequestQueryService changeRequestQueryService,
                              WebViewMapper webViewMapper,
                              AccessControlService accessControlService) {
        this.changeRequestQueryService = changeRequestQueryService;
        this.webViewMapper = webViewMapper;
        this.accessControlService = accessControlService;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        model.addAttribute("pageTitle", "Approvals");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll().stream()
                .filter(changeRequest -> changeRequest.getApprovalStatus() == ApprovalStatus.PENDING
                        || changeRequest.getApprovalStatus() == ApprovalStatus.APPROVED
                        || changeRequest.getApprovalStatus() == ApprovalStatus.REJECTED)
                .filter(changeRequest -> accessControlService.isAdmin()
                        || accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .map(webViewMapper::toChangeRequestView)
                .toList());
        model.addAttribute("canApprove", accessControlService.isAdmin());
        return "approval/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "Approval Detail");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequestId", changeRequestId);
        model.addAttribute("canApprove", accessControlService.isAdmin());
        return "approval/detail";
    }
}
