package com.dms.interfaceweb.execution;

import com.dms.domain.execution.repository.ExecutionHistoryRepository;
import com.dms.interfaceweb.mapper.WebViewMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/executions")
public class ExecutionController {

    private final ExecutionHistoryRepository executionHistoryRepository;
    private final WebViewMapper webViewMapper;

    public ExecutionController(ExecutionHistoryRepository executionHistoryRepository,
                               WebViewMapper webViewMapper) {
        this.executionHistoryRepository = executionHistoryRepository;
        this.webViewMapper = webViewMapper;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Execution History");
        model.addAttribute("activeMenu", "executions");
        model.addAttribute("executions", executionHistoryRepository.findTop20ByUseYnOrderByCreatedAtDesc("Y").stream()
                .map(webViewMapper::toExecutionHistoryView)
                .toList());
        return "execution/list";
    }
}
