package com.examly.springapp.repository;

import com.examly.springapp.model.Poll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PollRepository extends MongoRepository<Poll, String> {

    Page<Poll> findByPublicPollTrue(Pageable pageable);
    List<Poll> findByPublicPollTrue();
    List<Poll> findByCreatedBy(String createdBy);
    Optional<Poll> findById(String id);

    Page<Poll> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Poll> findByCreatedByContainingIgnoreCase(String creator, Pageable pageable);
    Page<Poll> findByStatus(Poll.PollStatus status, Pageable pageable);
    Page<Poll> findByTitleContainingIgnoreCaseAndCreatedByContainingIgnoreCase(String title, String creator, Pageable pageable);
    Page<Poll> findByTitleContainingIgnoreCaseAndStatus(String title, Poll.PollStatus status, Pageable pageable);
    Page<Poll> findByCreatedByContainingIgnoreCaseAndStatus(String creator, Poll.PollStatus status, Pageable pageable);
    Page<Poll> findByTitleContainingIgnoreCaseAndCreatedByContainingIgnoreCaseAndStatus(String title, String creator, Poll.PollStatus status, Pageable pageable);
}
