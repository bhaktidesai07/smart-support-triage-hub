package com.winnoviz.triage.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/** One customer inquiry plus its AI triage result. Maps to the "inquiries" table. */
public class Inquiry {
    private Long id;
    private String name;
    private String contact;
    private String message;
    private String category;
    private String urgency;
    private String summary;
    private String suggestedReply;
    private String status;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    @JsonProperty("suggested_reply")
    public String getSuggestedReply() { return suggestedReply; }
    public void setSuggestedReply(String suggestedReply) { this.suggestedReply = suggestedReply; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @JsonProperty("created_at")
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
