package com.winnoviz.triage.service;

import com.winnoviz.triage.model.Inquiry;
import com.winnoviz.triage.model.TriageResult;
import com.winnoviz.triage.repository.InquiryRepository;

import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Business logic: validate input, triage with AI (with fallback), save, update status. */
@Service
public class InquiryService {

	public static final List<String> STATUSES = Arrays.asList("New", "Reviewed", "Resolved");
	private static final Logger log = LoggerFactory.getLogger(InquiryService.class);

    private final InquiryRepository repository;
    private final GeminiService gemini;

    public InquiryService(InquiryRepository repository, GeminiService gemini) {
        this.repository = repository;
        this.gemini = gemini;
    }

    /** Throws IllegalArgumentException with a user-friendly message if input is invalid. */
    public Inquiry submit(String name, String contact, String message) {
        name = name == null ? "" : name.trim();
        contact = contact == null ? "" : contact.trim();
        message = message == null ? "" : message.trim();

        if (name.isEmpty() || name.length() > 100) {
            throw new IllegalArgumentException("Enter a name (up to 100 characters).");
        }
        boolean validEmail = contact.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
        boolean validPhone = contact.replaceAll("[^0-9]", "").length() >= 7;
        if (contact.length() > 150 || !(validEmail || validPhone)) {
            throw new IllegalArgumentException("Enter a valid email address or phone number.");
        }
        if (message.isEmpty() || message.length() > 2000) {
            throw new IllegalArgumentException("Enter a message (up to 2000 characters).");
        }

        TriageResult result;
        try {
            result = gemini.triage(message);
        } catch (Exception e) {
            // Timeout, rate limit, malformed JSON, missing key... never crash: save with a safe default
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("AI triage failed, using fallback. Reason: {} - {}", e.getClass().getSimpleName(), e.getMessage());
            result = TriageResult.fallback();
        }

        Inquiry inquiry = new Inquiry();
        inquiry.setName(name);
        inquiry.setContact(contact);
        inquiry.setMessage(message);
        inquiry.setCategory(result.category());
        inquiry.setUrgency(result.urgency());
        inquiry.setSummary(result.summary());
        inquiry.setSuggestedReply(result.suggestedReply());
        return repository.save(inquiry);
    }

    public List<Inquiry> list(String status) {
        return repository.findAll(STATUSES.contains(status) ? status : null);
    }

    public boolean updateStatus(long id, String status) {
        if (!STATUSES.contains(status)) {
            throw new IllegalArgumentException("Status must be New, Reviewed or Resolved.");
        }
        return repository.updateStatus(id, status);
    }
}
