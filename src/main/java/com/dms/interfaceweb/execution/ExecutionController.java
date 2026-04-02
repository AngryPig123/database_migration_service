package com.dms.interfaceweb.execution;

import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/executions")
public class ExecutionController {

    private final ExecutionHistoryRepository executionHistoryRepository;

    public ExecutionController(ExecutionHistoryRepository executionHistoryRepository) {
        this.executionHistoryRepository = executionHistoryRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "실행 이력");
        model.addAttribute("activeMenu", "executions");
        model.addAttribute("executions", executionHistoryRepository.findTop20ByOrderByCreatedAtDesc());
        return "execution/list";
    }
}
