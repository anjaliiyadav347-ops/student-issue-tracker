package com.trainingproject.issuetracksys.service;

import com.trainingproject.issuetracksys.model.Comment;
import com.trainingproject.issuetracksys.model.Ticket;
import com.trainingproject.issuetracksys.model.User;
import com.trainingproject.issuetracksys.repository.CommentRepository;
import com.trainingproject.issuetracksys.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;

    public void addComment(Long ticketId, String content, User user) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        Comment comment = Comment.builder()
                .ticket(ticket)
                .user(user)
                .content(content)
                .build();
        
        commentRepository.save(comment);
    }
}
