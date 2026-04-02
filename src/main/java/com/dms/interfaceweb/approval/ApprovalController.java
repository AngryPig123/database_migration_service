package com.dms.interfaceweb.approval;

import com.dms.domain.change.service.ChangeRequestQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/approvals")
public class ApprovalController {

    private final ChangeRequestQueryService changeRequestQueryService;

    public ApprovalController(ChangeRequestQueryService changeRequestQueryService) {
        this.changeRequestQueryService = changeRequestQueryService;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        model.addAttribute("pageTitle", "승인함");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll());
        return "approval/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "승인 처리");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequest", changeRequestQueryService.findById(changeRequestId));
        return "approval/detail";
    }
}
