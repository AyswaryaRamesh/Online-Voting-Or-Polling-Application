package com.examly.springapp.controller;

import com.examly.springapp.dto.PollCreateRequest;
import com.examly.springapp.dto.PollResultResponse;
import com.examly.springapp.dto.PollVoteRequest;
import com.examly.springapp.model.Poll;
import com.examly.springapp.repository.PollRepository;
import com.examly.springapp.repository.VoteRepository;
import com.examly.springapp.service.PollService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/polls")
public class PollController {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PollService pollService;

    @PostMapping
    public ResponseEntity<?> createPoll(@Valid @RequestBody PollCreateRequest request, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null && request.getCreatedBy() != null && !request.getCreatedBy().trim().isEmpty()) {
            username = request.getCreatedBy();
        } else if (username != null) {
            request.setCreatedBy(username);
        }
        if (username == null && (request.getCreatedBy() == null || request.getCreatedBy().trim().isEmpty())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Not authenticated"));
        }
        try {
            Poll savedPoll = pollService.createPoll(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPoll);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/public")
    public ResponseEntity<?> getPublicPolls(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        try {
            return ResponseEntity.ok(pollService.getPublicPolls(page, size));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPollDetails(@PathVariable String id) {
        try {
            return ResponseEntity.ok()
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .body(pollService.getPoll(id));
        } catch (com.examly.springapp.exception.ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{pollId}/vote")
    public ResponseEntity<?> castVote(@PathVariable String pollId, @Valid @RequestBody PollVoteRequest voteRequest, HttpSession session) {
        try {
            String sessionUsername = (String) session.getAttribute("username");
            if (voteRequest.getUsername() == null || voteRequest.getUsername().trim().isEmpty()) {
                if (sessionUsername != null) voteRequest.setUsername(sessionUsername);
                else voteRequest.setUsername("anonymous");
            }
            pollService.castVote(pollId, voteRequest);
            return ResponseEntity.ok(Map.of("message", "Vote cast successfully"));
        } catch (IllegalStateException e) {
            if (e.getMessage().contains("Already voted"))
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", e.getMessage()));
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<PollResultResponse> getPollResults(@PathVariable String id) {
        return ResponseEntity.ok(pollService.getPollResults(id));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        if (username == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Not authenticated"));
        try {
            List<?> polls = pollService.getAccessiblePolls(username, role);
            return ResponseEntity.ok(polls);
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePoll(@PathVariable String id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        if (username == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Not authenticated"));
        try {
            pollService.deletePoll(id, username, role);
            return ResponseEntity.ok(Map.of("message", "Poll deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<?> closePoll(@PathVariable String id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        if (username == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Not authenticated"));
        try {
            pollService.closePoll(id, username, role);
            return ResponseEntity.ok(Map.of("message", "Poll closed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchPolls(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String creator,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Poll> polls = pollService.searchPolls(title, creator, status, pageable);
            return ResponseEntity.ok(polls);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
