package com.examly.springapp.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "poll_access")
public class PollAccess {

    @Id
    private String id;

    private String pollId;
    private String username;

    public PollAccess() {}

    public PollAccess(String pollId, String username) {
        this.pollId = pollId;
        this.username = username;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPollId() { return pollId; }
    public void setPollId(String pollId) { this.pollId = pollId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
