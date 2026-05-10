package com.examly.springapp.dto;

import java.util.List;

public class PollResultResponse {
    private String id;
    private int totalVotes;
    private List<OptionResult> options;

    public PollResultResponse() {}

    public PollResultResponse(String id, int totalVotes, List<OptionResult> options) {
        this.id = id;
        this.totalVotes = totalVotes;
        this.options = options;
    }

    public static class OptionResult {
        private String id;
        private String text;
        private long voteCount;
        private double percentage;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }

        public long getVoteCount() { return voteCount; }
        public void setVoteCount(long voteCount) { this.voteCount = voteCount; }

        public double getPercentage() { return percentage; }
        public void setPercentage(double percentage) { this.percentage = percentage; }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getTotalVotes() { return totalVotes; }
    public void setTotalVotes(int totalVotes) { this.totalVotes = totalVotes; }

    public List<OptionResult> getOptions() { return options; }
    public void setOptions(List<OptionResult> options) { this.options = options; }
}
