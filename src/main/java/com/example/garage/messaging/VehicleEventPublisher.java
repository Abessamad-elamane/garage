package com.example.garage.messaging;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class VehicleEventPublisher {

    private final ApplicationEventPublisher publisher;

    public VehicleEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishVehicleCreated(VehicleCreatedEvent event) {
        publisher.publishEvent(event);
    }
}
