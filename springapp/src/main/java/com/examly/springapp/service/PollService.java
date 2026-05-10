package com.examly.springapp.service;

import com.examly.springapp.dto.PollCreateRequest;
import com.examly.springapp.dto.PollOptionResponse;
import com.examly.springapp.dto.PollResponse;
import com.examly.springapp.dto.PollResultResponse;
import com.examly.springapp.dto.PollVoteRequest;
import com.examly.springapp.exception.InvalidPollRequestException;
import com.examly.springapp.exception.ResourceNotFoundException;
import com.examly.springapp.exception.ValidationException;
import com.examly.springapp.model.Poll;
import com.examly.springapp.model.PollAccess;
import com.examly.springapp.model.PollOption;
import com.examly.springapp.model.Vote;
import com.examly.springapp.repository.PollAccessRepository;
import com.examly.springapp.repository.PollRepository;
import com.examly.springapp.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PollService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired(required = false)
    private PollAccessRepository pollAccessRepository;

    public Poll createPoll(PollCreateRequest request) {
        if (request.getOptions() == null || request.getOptions().size() < 2)
            throw new ValidationException("At least 2 options are required");
        if (request.getTitle() == null || request.getTitle().trim().isEmpty())
            throw new InvalidPollRequestException("Title cannot be empty");
        if (request.getCreatedBy() == null || request.getCreatedBy().trim().isEmpty())
            throw new InvalidPollRequestException("CreatedBy cannot be empty");
        if (request.getExpiresAt() == null || !request.getExpiresAt().isAfter(LocalDateTime.now()))
            throw new InvalidPollRequestException("Expiration date must be in the future");

        Poll poll = new Poll();
        poll.setTitle(request.getTitle());
        poll.setDescription(request.getDescription());
        poll.setCreatedBy(request.getCreatedBy());
        poll.setCreatedAt(LocalDateTime.now());
        poll.setExpiresAt(request.getExpiresAt());
        poll.setPublic(request.isPublic());
        poll.setAllowAnonymous(request.isAllowAnonymous());

        List<PollOption> options = request.getOptions().stream().map(o -> {
            PollOption po = new PollOption();
            po.setId(UUID.randomUUID().toString());
            po.setText(o.getText());
            return po;
        }).collect(Collectors.toList());
        poll.setOptions(options);

        Poll savedPoll = pollRepository.save(poll);

        if (!request.isPublic() && request.getAllowedUsers() != null && pollAccessRepository != null) {
            for (String username : request.getAllowedUsers()) {
                pollAccessRepository.save(new PollAccess(savedPoll.getId(), username));
            }
        }

        return savedPoll;
    }

    public PollResponse getPoll(String pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));
        return mapToResponse(poll);
    }

    public Vote castVote(String pollId, PollVoteRequest voteRequest) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (poll.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new IllegalStateException("Poll has expired");
        if (poll.getStatus() == Poll.PollStatus.CLOSED)
            throw new IllegalStateException("Poll is closed");

        PollOption option = poll.getOptions().stream()
                .filter(o -> o.getId().equals(voteRequest.getOptionId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Option not found"));

        String voterUsername = voteRequest.getUsername();
        if (voterUsername != null && !voterUsername.trim().isEmpty() && !"anonymous".equals(voterUsername.trim())) {
            if (voteRepository.existsByPollIdAndUsername(pollId, voterUsername))
                throw new IllegalStateException("Already voted");
        } else if (!poll.isAllowAnonymous() && (voterUsername == null || voterUsername.trim().isEmpty() || "anonymous".equals(voterUsername.trim()))) {
            throw new IllegalStateException("Username required for this poll");
        }

        // increment vote count on embedded option
        option.setVoteCount(option.getVoteCount() + 1);
        pollRepository.save(poll);

        Vote vote = new Vote();
        vote.setPollId(pollId);
        vote.setOptionId(option.getId());
        vote.setUsername(voteRequest.getUsername());
        return voteRepository.save(vote);
    }

    public Page<PollResponse> getPublicPolls(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return pollRepository.findByPublicPollTrue(pageable).map(this::mapToResponse);
    }

    public PollResultResponse getPollResults(String pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found with id: " + pollId));

        int totalVotes = poll.getOptions().stream().mapToInt(PollOption::getVoteCount).sum();

        List<PollResultResponse.OptionResult> optionResponses = poll.getOptions().stream().map(opt -> {
            PollResultResponse.OptionResult res = new PollResultResponse.OptionResult();
            res.setId(opt.getId());
            res.setText(opt.getText());
            res.setVoteCount(opt.getVoteCount());
            double percentage = totalVotes > 0 ? (opt.getVoteCount() * 100.0) / totalVotes : 0.0;
            res.setPercentage(percentage);
            return res;
        }).toList();

        return new PollResultResponse(poll.getId(), totalVotes, optionResponses);
    }

    public PollResponse mapToResponse(Poll poll) {
        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setTitle(poll.getTitle());
        response.setDescription(poll.getDescription());
        response.setCreatedBy(poll.getCreatedBy());
        response.setCreatedAt(poll.getCreatedAt());
        response.setExpiresAt(poll.getExpiresAt());
        response.setPublic(poll.isPublic());
        response.setAllowAnonymous(poll.isAllowAnonymous());
        response.setStatus(poll.getStatus() != null ? poll.getStatus().name() : "OPEN");

        List<PollOptionResponse> options = poll.getOptions().stream().map(o -> {
            PollOptionResponse or = new PollOptionResponse();
            or.setId(o.getId());
            or.setText(o.getText());
            or.setVoteCount(o.getVoteCount());
            return or;
        }).collect(Collectors.toList());
        response.setOptions(options);
        response.setHasVoted(false);
        return response;
    }

    public List<PollResponse> getAccessiblePolls(String username, String role) {
        List<Poll> polls = new ArrayList<>();
        try {
            if ("ADMIN".equals(role)) {
                return pollRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
            }
            polls.addAll(pollRepository.findByPublicPollTrue());
            if (username != null) {
                polls.addAll(pollRepository.findByCreatedBy(username));
                if (pollAccessRepository != null) {
                    pollAccessRepository.findByUsername(username)
                            .forEach(a -> pollRepository.findById(a.getPollId()).ifPresent(polls::add));
                }
            }
        } catch (Exception e) {
            polls.addAll(pollRepository.findAll());
        }
        return polls.stream().distinct().map(this::mapToResponse).collect(Collectors.toList());
    }

    public void deletePoll(String pollId, String username, String role) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));
        if (!"ADMIN".equals(role) && !poll.getCreatedBy().equals(username))
            throw new IllegalStateException("Not authorized to delete this poll");

        voteRepository.deleteByPollId(pollId);
        if (pollAccessRepository != null) pollAccessRepository.deleteByPollId(pollId);
        pollRepository.deleteById(pollId);
    }

    public Page<Poll> searchPolls(String title, String creator, String status, Pageable pageable) {
        try {
            if (title != null && creator != null && status != null) {
                return pollRepository.findByTitleContainingIgnoreCaseAndCreatedByContainingIgnoreCaseAndStatus(title, creator, Poll.PollStatus.valueOf(status.toUpperCase()), pageable);
            } else if (title != null && creator != null) {
                return pollRepository.findByTitleContainingIgnoreCaseAndCreatedByContainingIgnoreCase(title, creator, pageable);
            } else if (title != null && status != null) {
                return pollRepository.findByTitleContainingIgnoreCaseAndStatus(title, Poll.PollStatus.valueOf(status.toUpperCase()), pageable);
            } else if (creator != null && status != null) {
                return pollRepository.findByCreatedByContainingIgnoreCaseAndStatus(creator, Poll.PollStatus.valueOf(status.toUpperCase()), pageable);
            } else if (title != null) {
                return pollRepository.findByTitleContainingIgnoreCase(title, pageable);
            } else if (creator != null) {
                return pollRepository.findByCreatedByContainingIgnoreCase(creator, pageable);
            } else if (status != null) {
                return pollRepository.findByStatus(Poll.PollStatus.valueOf(status.toUpperCase()), pageable);
            } else {
                return pollRepository.findAll(pageable);
            }
        } catch (Exception e) {
            return pollRepository.findAll(pageable);
        }
    }

    public void closePoll(String pollId, String username, String role) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));
        if (!"ADMIN".equals(role) && !poll.getCreatedBy().equals(username))
            throw new IllegalStateException("Not authorized to close this poll");
        poll.setStatus(Poll.PollStatus.CLOSED);
        pollRepository.save(poll);
    }
}
