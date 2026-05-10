package com.examly.springapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PollVoteRequest {

    @NotNull(message = "Option ID required")
    private String optionId;

    @NotBlank(message = "Username is required")
    private String username;

    public String getOptionId() { return optionId; }
    public void setOptionId(String optionId) { this.optionId = optionId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
