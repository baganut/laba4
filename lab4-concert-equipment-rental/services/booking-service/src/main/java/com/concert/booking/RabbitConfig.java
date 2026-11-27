package com.concert.booking;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "concert.events";
    public static final String QUEUE = "booking.payment.events";

    @Bean
    public TopicExchange eventsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue bookingQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding bindingCompleted(Queue bookingQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(bookingQueue).to(eventsExchange).with("payment.completed");
    }

    @Bean
    public Binding bindingFailed(Queue bookingQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(bookingQueue).to(eventsExchange).with("payment.failed");
    }
}
