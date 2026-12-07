package org.example.service;

import org.example.model.Customer;
import org.example.model.Event;
import org.example.model.Ticket;
import org.example.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.config.ApplicationConfig;
import org.example.metrics.ApplicationMetrics;
import java.util.ArrayList;
import java.util.List;

public class TicketService {

    private final int maxTicketsPerOrder;
    private static final Logger logger =
            LoggerFactory.getLogger(TicketService.class);
    private final TicketRepository repository;
    private final String cancellationKey;



    public TicketService(TicketRepository repository) {
        this.repository = repository;
        this.maxTicketsPerOrder = 1;
        this.cancellationKey = null;
    }

    public TicketService(TicketRepository repository, ApplicationConfig config) {
        this(repository, config, null);
    }

    public TicketService(TicketRepository repository,
                         ApplicationConfig config, String cancellationKey) {
        this.repository = repository;
        this.maxTicketsPerOrder = config.getMaxTicketsPerOrder();
        this.cancellationKey = cancellationKey;
    }

    public Ticket buyTicket(int ticketId, Event event, Customer customer) {
        if (event.getAvailableSeats() <= 0) {
            ApplicationMetrics.recordPurchaseError();
            logger.warn("No available seats for event {}", event.getId());
            throw new IllegalStateException("No available seats");
        }

        event.decreaseAvailableSeats();
        Ticket ticket = new Ticket(ticketId, event, customer);

        repository.save(ticket);
        ApplicationMetrics.recordPurchaseSuccess();
        logger.info("Ticket {} purchased for event {}",
                ticket.getId(), event.getId());
        return ticket;

    }

    public Ticket buyTicket(int ticketId, Event event,
                            Customer customer, int seatNumber) {

        if (event.getAvailableSeats() <= 0) {
            ApplicationMetrics.recordPurchaseError();
            logger.warn("No available seats for event {}", event.getId());
            throw new IllegalStateException("No available seats");
        }

        try {
            event.occupySeat(seatNumber);
        } catch (IllegalStateException | IllegalArgumentException e) {
            ApplicationMetrics.recordPurchaseError();
            logger.warn("Cannot buy seat {} for event {}: {}",
                    seatNumber, event.getId(), e.getMessage());
            throw e;
        }

        event.decreaseAvailableSeats();

        Ticket ticket = new Ticket(ticketId, event, customer, seatNumber);
        repository.save(ticket);

        ApplicationMetrics.recordPurchaseSuccess();
        logger.info("Ticket {} purchased for seat {} at event {}",
                ticketId, seatNumber, event.getId());

        return ticket;
    }

    public void cancelTicket(int ticketId) {
        Ticket ticket = repository.findById(ticketId);

        if (ticket == null) {
            logger.error("Ticket {} not found", ticketId);
            throw new IllegalArgumentException("No ticket found");
        }
        ticket.cancel();

        if (ticket.getSeatNumber() > 0) {
            ticket.getEvent().releaseSeat(ticket.getSeatNumber());
        }

        ticket.getEvent().increaseAvailableSeats();

    }


    public List<Ticket> buyTickets(int firstTicketId, Event event,
                                   Customer customer, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (quantity > maxTicketsPerOrder) {
            throw new IllegalArgumentException("Order limit exceeded");
        }

        if (quantity > event.getAvailableSeats()) {
            throw new IllegalStateException("Not enough available tickets");
        }

        List<Ticket> tickets = new ArrayList<>();

        for (int i = 0; i < quantity; i++) {
            Ticket ticket = buyTicket(firstTicketId + i, event, customer);
            tickets.add(ticket);
        }

        return tickets;
    }

    public void cancelOrder(List<Ticket> tickets, String accessKey) {
        if (cancellationKey == null || cancellationKey.isBlank()
                || !cancellationKey.equals(accessKey)) {
            logger.warn("Order cancellation denied");
            throw new SecurityException("Invalid cancellation key");
        }

        for (Ticket ticket : tickets) {
            cancelTicket(ticket.getId());
        }

        logger.info("Order cancelled successfully");
    }

}
