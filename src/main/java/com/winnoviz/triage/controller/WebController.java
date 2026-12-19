package com.winnoviz.triage.controller;

import com.winnoviz.triage.model.Inquiry;
import com.winnoviz.triage.model.TriageResult;
import com.winnoviz.triage.service.InquiryService;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Serves the HTML page (form + dashboard). */
@Controller
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);
    private final InquiryService service;

    public WebController(InquiryService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String status, Model model) {
        String selected = InquiryService.STATUSES.contains(status) ? status : null;
        List<Inquiry> inquiries = Collections.emptyList();
        try {
            inquiries = service.list(selected);
        } catch (Exception e) {
            log.error("Could not load inquiries", e);
            model.addAttribute("error", "Could not load inquiries from the database. Refresh the page to retry.");
        }
        model.addAttribute("inquiries", inquiries);
        model.addAttribute("statuses", InquiryService.STATUSES);
        model.addAttribute("selected", selected);
        return "index";
    }

    @PostMapping("/submit")
    public String submit(@RequestParam String name,
                         @RequestParam String contact,
                         @RequestParam String message,
                         RedirectAttributes redirect) {
        try {
            Inquiry saved = service.submit(name, contact, message);
            if (TriageResult.MANUAL_REVIEW.equals(saved.getCategory())) {
                redirect.addFlashAttribute("notice",
                        "Inquiry saved. AI triage was unavailable, so it is marked for manual review.");
            } else {
                redirect.addFlashAttribute("success", "Inquiry saved and triaged as " + saved.getCategory() + ".");
            }
        } catch (IllegalArgumentException e) {
            Map<String, String> form = new HashMap<>();
            form.put("name", name);
            form.put("contact", contact);
            form.put("message", message);
            redirect.addFlashAttribute("form", form);
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            log.error("Could not save inquiry", e);
            redirect.addFlashAttribute("error", "The inquiry could not be saved. Try again in a moment.");
        }
        return "redirect:/";
    }

    @PostMapping("/inquiries/{id}/status")
    public String updateStatus(@PathVariable long id,
                               @RequestParam String status,
                               @RequestParam(required = false) String filter,
                               RedirectAttributes redirect) {
        try {
            service.updateStatus(id, status);
        } catch (Exception e) {
            log.error("Could not update status", e);
            redirect.addFlashAttribute("error", "The status could not be updated.");
        }
        return "redirect:/" + (InquiryService.STATUSES.contains(filter) ? "?status=" + filter : "");
    }
}
