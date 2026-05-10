package com.examly.springapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "polls")
public class Poll {

    @Id
    private String id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "CreatedBy is required")
    private String createdBy;

    private LocalDateTime createdAt;

    @Future(message = "Expiry date must be in the future")
    private LocalDateTime expiresAt;

    private boolean publicPoll = false;

    private boolean allowAnonymous;

    private PollStatus status = PollStatus.OPEN;

    public enum PollStatus {
        OPEN, CLOSED
    }

    @Size(min = 2, message = "At least 2 options are required")
    private List<PollOption> options = new ArrayList<>();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public boolean isPublic() { return publicPoll; }
    public void setPublic(boolean isPublic) { this.publicPoll = isPublic; }
    public boolean getPublic() { return publicPoll; }

    public boolean isAllowAnonymous() { return allowAnonymous; }
    public void setAllowAnonymous(boolean allowAnonymous) { this.allowAnonymous = allowAnonymous; }

    public PollStatus getStatus() { return status; }
    public void setStatus(PollStatus status) { this.status = status; }

    public List<PollOption> getOptions() { return options; }
    public void setOptions(List<PollOption> options) { this.options = options; }

    public int getTotalVotes() {
        return options.stream().mapToInt(PollOption::getVoteCount).sum();
    }
}
