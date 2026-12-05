package com.concert.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventListener {

    private final BookingService bookingService;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onPaymentEvent(Map<String, Object> event) {
        log.info("RabbitListener получил событие: {}", event);
        bookingService.handlePaymentEvent(event);
    }
}
