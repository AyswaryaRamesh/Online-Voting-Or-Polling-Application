package com.examly.springapp.repository;

import com.examly.springapp.model.Poll;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PollOptionRepository extends MongoRepository<Poll, String> {
}
