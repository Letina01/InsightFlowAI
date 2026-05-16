package com.anjali.insightflowai.web;

import com.anjali.insightflowai.lead.LeadRequest;
import com.anjali.insightflowai.lead.LeadWorkflowController;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;

@Controller
public class LeadPageController {
    private final LeadWorkflowController workflowController;

    public LeadPageController(LeadWorkflowController workflowController) {
        this.workflowController = workflowController;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("lead", new LeadRequest("", "", "", "", ""));
        return "index";
    }

    @PostMapping("/submit-form")
    public String submitForm(@Valid @ModelAttribute("lead") LeadRequest lead, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("status", "failed");
            model.addAttribute("message", "Please correct the highlighted fields.");
            return "index";
        }

        ResponseEntity<Map<String, String>> response = workflowController.submitLead(lead);
        Map<String, String> payload = response.getBody();
        model.addAttribute("status", payload != null ? payload.getOrDefault("status", "failed") : "failed");
        model.addAttribute("message", payload != null ? payload.getOrDefault("message", "Unknown error") : "Unknown error");
        model.addAttribute("reportPath", payload != null ? payload.getOrDefault("reportPath", "") : "");
        return "index";
    }
}
