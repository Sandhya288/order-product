package com.programmingtechie.orderservice.event;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;


@Getter
@Setter
// Lombok: generates getter and setter methods for the `orderNumber` field.

public class OrderPlacedEvent extends ApplicationEvent {
// Defines a custom event class.
// Extends Spring's ApplicationEvent so it can be published and listened to in the Spring context.

    private String orderNumber;
    // Field to hold the unique order number for the placed order.

    public OrderPlacedEvent(Object source, String orderNumber) {
        super(source);
        // Calls the parent constructor, passing the source object (who published the event).
        // 'source' is typically the object that triggered this event.

        this.orderNumber = orderNumber;
        // Stores the order number of the newly placed order.
    }

    public OrderPlacedEvent(String orderNumber) {
        super(orderNumber);
        // Calls parent constructor with the orderNumber as the event source.

        this.orderNumber = orderNumber;
        // Stores the order number.
    }
}

