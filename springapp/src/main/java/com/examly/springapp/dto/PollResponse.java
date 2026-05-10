package com.examly.springapp.dto;
import java.time.LocalDateTime;
import java.util.List;

public class PollResponse {
    
    private String id;
    private String status;
    private String title;
    private String description;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean isPublic;
    private boolean allowAnonymous;
    private List<PollOptionResponse> options;
    private boolean hasVoted;
    private int totalVotes;

    public void setId(String id){this.id=id;}
    public String getId(){return id;}

    public void setTitle(String title) {this.title=title;}
    public String getTitle() {return title;}

    public void setDescription(String description) {this.description=description;}
    public String getDescription() {return description;}

    public void setCreatedBy(String createdBy) {this.createdBy=createdBy;}
    public String getCreatedBy() {return createdBy;}

    public void setCreatedAt(LocalDateTime createdat) {this.createdAt=createdat;}
    public LocalDateTime getCreatedAt() {return createdAt;}

    public void setExpiresAt(LocalDateTime expiresat) {this.expiresAt=expiresat;}
    public LocalDateTime getExpiresAt() {return expiresAt;}

    public void setPublic(boolean ispublic) {this. isPublic= ispublic;}
    public boolean isPublic() {return isPublic;}

    public void setAllowAnonymous(boolean allowAnonymous) {this.allowAnonymous= allowAnonymous;}
    public boolean isAllowAnonymous() {return allowAnonymous;}
    

    public List <PollOptionResponse> getOptions()
    {
        return options;
    }
    public void setOptions(List<PollOptionResponse> options)
    {
        this.options=options;
    }

    public void setHasVoted(boolean hasVoted) {this.hasVoted=hasVoted;}
    public boolean getHasVoted(){ return hasVoted;}
    
    public int getTotalVotes()
    {
        return totalVotes;
    }
    public void setTotalVotes(int totalVotes)
    {
        this.totalVotes=totalVotes;
    }

    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }
}

