package com.winnoviz.triage.controller;

import com.winnoviz.triage.model.Inquiry;
import com.winnoviz.triage.service.InquiryService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** JSON REST API (the HTML page uses the same service underneath). */
@RestController
@RequestMapping("/api/inquiries")
public class ApiController {

    private final InquiryService service;

    public ApiController(InquiryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Inquiry> create(@RequestBody Map<String, String> body) {
        Inquiry saved = service.submit(body.get("name"), body.get("contact"), body.get("message"));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<Inquiry> list(@RequestParam(required = false) String status) {
        return service.list(status);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@PathVariable long id,
                                                            @RequestBody Map<String, String> body) {
        boolean updated = service.updateStatus(id, body.get("status"));
        if (!updated) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Inquiry not found"));
        }
        return ResponseEntity.ok(Map.of("id", id, "status", body.get("status")));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
