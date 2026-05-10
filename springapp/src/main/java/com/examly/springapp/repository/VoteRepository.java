package com.examly.springapp.repository;

import com.examly.springapp.model.Vote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface VoteRepository extends MongoRepository<Vote, String> {

    boolean existsByPollIdAndUsername(String pollId, String username);
    Optional<Vote> findByPollIdAndUsername(String pollId, String username);
    List<Vote> findByUsername(String username);
    long countByPollId(String pollId);
    long countByOptionId(String optionId);
    void deleteByPollId(String pollId);
}
