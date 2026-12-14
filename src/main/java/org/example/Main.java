package org.example;

import org.example.model.Customer;
import org.example.model.Event;
import org.example.model.Ticket;
import org.example.repository.InMemoryTicketRepository;
import org.example.repository.TicketRepository;
import org.example.service.TicketService;
import org.example.metrics.MetricsServer;

import org.example.config.ApplicationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) throws IOException {
        //breaking to test восстановление jar
//        if (args.length > 0 && args[0].equals("--no-metrics")) {
//            throw new IllegalStateException("Simulated deployment failure");
//        }

        String configPath = System.getProperty(
                "app.config", "config/dev.properties");

        ApplicationConfig config;

        try {
            config = new ApplicationConfig(configPath);
        } catch (IllegalArgumentException e) {
            logger.error("Configuration error: {}", e.getMessage());
            throw e;
        }
        logger.info("Application version: 2");

        logger.info("Environment: {}", config.getEnvironment());
        logger.info("Available tickets: {}", config.getAvailableTickets());
        logger.info("Max tickets per order: {}", config.getMaxTicketsPerOrder());
        if (args.length == 0 || !args[0].equals("--no-metrics")) {
            MetricsServer.start();
        }
        TicketRepository repository = new InMemoryTicketRepository();
        String cancellationKey = System.getenv("ORDER_CANCEL_KEY");
        TicketService ticketService =
                new TicketService(repository, config, cancellationKey);

        Event event = new Event(1, "Concert", config.getAvailableTickets());
        Customer customer = new Customer(1, "Somov");
        Ticket ticket = ticketService.buyTicket(1, event, customer);
        System.out.println("after purchase: " + event.getAvailableSeats());
        ticketService.cancelTicket(1);
        System.out.println("after refund: " + event.getAvailableSeats());





        Event soldOut = new Event(2, "Full concert", 0);

        try {
            ticketService.buyTicket(2, soldOut, customer);
        } catch (IllegalStateException e) {
            System.out.println("Purchase failed: " + e.getMessage());
        }

        try {
            ticketService.cancelTicket(999);
        } catch (IllegalArgumentException e) {
            System.out.println("Cancellation failed: " + e.getMessage());
        }

        Event demoEvent = new Event(20, "Demo concert", config.getAvailableTickets());


        ticketService.buyTicket(100, demoEvent, customer, 2);


        try {
            ticketService.buyTicket(101, demoEvent, customer, 2);
        } catch (IllegalStateException e) {
            System.out.println("Expected error: " + e.getMessage());
        }

        // testing config
        Event orderEvent = new Event(30, "Order concert",
                config.getAvailableTickets());

        try {
            ticketService.buyTickets(200, orderEvent, customer, 3);
            logger.info("Order completed successfully");
        } catch (IllegalArgumentException | IllegalStateException e) {
            logger.warn("Order rejected: {}", e.getMessage());
        }

        logger.info("Remaining tickets: {}", orderEvent.getAvailableSeats());

// testing cancellation
        Event cancelEvent = new Event(40, "Cancel concert",
                config.getAvailableTickets());

        var order = ticketService.buyTickets(300, cancelEvent, customer, 2);

        try {
            ticketService.cancelOrder(order, "");
        } catch (SecurityException e) {
            logger.warn("Access denied");
        }

        ticketService.cancelOrder(order, cancellationKey);

        logger.info("Remaining tickets: {}", cancelEvent.getAvailableSeats());

    }
}