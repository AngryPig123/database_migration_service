package com.dms.interfaceweb.review;

import com.dms.domain.change.service.ChangeRequestQueryService;
import com.dms.interfaceweb.mapper.WebViewMapper;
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

    public ReviewController(ChangeRequestQueryService changeRequestQueryService,
                            WebViewMapper webViewMapper) {
        this.changeRequestQueryService = changeRequestQueryService;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        model.addAttribute("pageTitle", "Reviews");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll().stream()
                .map(webViewMapper::toChangeRequestView)
                .toList());
        return "review/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "Review Detail");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequest", webViewMapper.toChangeRequestView(
                changeRequestQueryService.findById(changeRequestId)
        ));
        return "review/detail";
    }
}
