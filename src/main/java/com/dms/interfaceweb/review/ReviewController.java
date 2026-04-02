package com.dms.interfaceweb.review;

import com.dms.domain.change.service.ChangeRequestQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ChangeRequestQueryService changeRequestQueryService;

    public ReviewController(ChangeRequestQueryService changeRequestQueryService) {
        this.changeRequestQueryService = changeRequestQueryService;
    }

    @GetMapping("/pending")
    public String pending(Model model) {
        model.addAttribute("pageTitle", "리뷰함");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequests", changeRequestQueryService.findAll());
        return "review/pending";
    }

    @GetMapping("/{changeRequestId}")
    public String detail(@PathVariable Long changeRequestId, Model model) {
        model.addAttribute("pageTitle", "리뷰 처리");
        model.addAttribute("activeMenu", "reviews");
        model.addAttribute("changeRequest", changeRequestQueryService.findById(changeRequestId));
        return "review/detail";
    }
}
