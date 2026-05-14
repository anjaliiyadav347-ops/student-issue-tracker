package com.trainingproject.issuetracksys.service;

import com.trainingproject.issuetracksys.model.Ticket;
import com.trainingproject.issuetracksys.model.User;
import com.trainingproject.issuetracksys.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;

    public Ticket createTicket(String title, String description, String category, String priority, User creator) {
        Ticket ticket = Ticket.builder()
                .title(title)
                .description(description)
                .category(category)
                .priority(priority)
                .status("OPEN")
                .createdBy(creator)
                .build();
        return ticketRepository.save(ticket);
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public void updateStatus(Long ticketId, String newStatus) {
        ticketRepository.findById(ticketId).ifPresent(ticket -> {
            ticket.setStatus(newStatus);
            ticketRepository.save(ticket);
        });
    }

    public void assignWorker(Long ticketId, User worker) {
        ticketRepository.findById(ticketId).ifPresent(ticket -> {
            ticket.setAssignedTo(worker);
            ticket.setWorkerStatus("PENDING");
            ticket.setStatus("IN_PROGRESS");
            ticketRepository.save(ticket);
        });
    }

    public void updateWorkerStatus(Long ticketId, String workerStatus) {
        ticketRepository.findById(ticketId).ifPresent(ticket -> {
            ticket.setWorkerStatus(workerStatus);
            ticketRepository.save(ticket);
        });
    }

    public void setRating(Long ticketId, Integer rating) {
        ticketRepository.findById(ticketId).ifPresent(ticket -> {
            ticket.setRating(rating);
            ticketRepository.save(ticket);
        });
    }
}
