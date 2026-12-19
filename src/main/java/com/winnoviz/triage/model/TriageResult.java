package com.winnoviz.triage.model;

/** What the AI (or the fallback) decided about a message. */
public record TriageResult(String category, String urgency, String summary, String suggestedReply) {

    public static final String MANUAL_REVIEW = "Needs Manual Review";

    /** Safe default used whenever the AI call fails. */
    public static TriageResult fallback() {
        return new TriageResult(
                MANUAL_REVIEW,
                "Medium",
                "AI triage was unavailable. A team member should review this message.",
                "Thank you for contacting us. We have received your message and our team will get back to you shortly.");
    }
}
