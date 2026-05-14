package com.trainingproject.issuetracksys.repository;

import com.trainingproject.issuetracksys.model.Comment;
import com.trainingproject.issuetracksys.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByTicket(Ticket ticket);
}
