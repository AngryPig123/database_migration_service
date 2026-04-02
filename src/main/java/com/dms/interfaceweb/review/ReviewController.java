package com.dms.interfaceweb.review;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.entity.ChangeRequestStatus;
import com.dms.domain.change.service.ChangeRequestQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
import java.util.EnumSet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ChangeRequestQueryService changeRequestQueryService;
    private final WebViewMapper webViewMapper;
    private final AccessControlService accessControlService;

    public ReviewController(ChangeRequestQueryService changeRequestQueryService,
                            WebViewMapper webViewMapper,
                            AccessControlService accessControlService) {
        this.changeRequestQueryService = changeRequestQueryService;
        this.webViewMapper = webViewMapper;
        this.accessControlService = accessControlService;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        var changeRequests = changeRequestQueryService.findAll().stream()
                .filter(changeRequest -> changeRequest.getStatus() != ChangeRequestStatus.DRAFT
                        && changeRequest.getStatus() != ChangeRequestStatus.CANCELLED)
                .filter(changeRequest -> accessControlService.isAdmin()
                        || accessControlService.hasEnvironmentReadAccess(changeRequest.getEnvironment().getId()))
                .map(webViewMapper::toChangeRequestView)
                .toList();
        model.addAttribute("pageTitle", "Reviews");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequests", changeRequests);
        model.addAttribute("reviewActionableRequestIds", changeRequests.stream()
                .filter(changeRequest -> accessControlService.hasReviewActionAccess(
                        changeRequest.projectId(),
                        changeRequest.environmentId()))
                .map(changeRequest -> changeRequest.id())
                .collect(java.util.stream.Collectors.toSet()));
        model.addAttribute("reviewStatuses", EnumSet.of(
                ChangeRequestStatus.REQUESTED,
                ChangeRequestStatus.IN_REVIEW,
                ChangeRequestStatus.CHANGES_REQUESTED,
                ChangeRequestStatus.REVIEWED,
                ChangeRequestStatus.APPROVED,
                ChangeRequestStatus.REJECTED,
                ChangeRequestStatus.GENERATED,
                ChangeRequestStatus.APPLIED,
                ChangeRequestStatus.FAILED
        ));
        model.addAttribute("reviewListApiUrl", "/api/reviews");
        return "review/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "Review Detail");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequestId", changeRequestId);
        model.addAttribute("reviewDetailApiUrl", "/api/reviews/" + changeRequestId);
        return "review/detail";
    }
}
