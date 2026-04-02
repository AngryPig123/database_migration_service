package com.dms.interfaceweb.approval;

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

    public ApprovalController(ChangeRequestQueryService changeRequestQueryService,
                              WebViewMapper webViewMapper) {
        this.changeRequestQueryService = changeRequestQueryService;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        model.addAttribute("pageTitle", "Approvals");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll().stream()
                .map(webViewMapper::toChangeRequestView)
                .toList());
        return "approval/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "Approval Detail");
        model.addAttribute("activeMenu", "approvals");
        model.addAttribute("changeRequest", webViewMapper.toChangeRequestView(
                changeRequestQueryService.findById(changeRequestId)
        ));
        return "approval/detail";
    }
}
