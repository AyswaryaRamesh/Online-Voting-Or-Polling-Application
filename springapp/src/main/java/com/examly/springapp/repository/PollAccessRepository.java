package com.examly.springapp.repository;

import com.examly.springapp.model.PollAccess;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PollAccessRepository extends MongoRepository<PollAccess, String> {
    List<PollAccess> findByPollId(String pollId);
    List<PollAccess> findByUsername(String username);
    void deleteByPollId(String pollId);
}
