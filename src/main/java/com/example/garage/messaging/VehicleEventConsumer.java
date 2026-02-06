package com.example.garage.messaging;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class VehicleEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(VehicleEventConsumer.class);

    @EventListener
    public void onVehicleCreated(VehicleCreatedEvent event) {
        log.info(
                "Vehicle | id={} | added to garage={} | brand={}",
                event.vehicleId(),
                event.garageId(),
                event.brand()
        );
    }
}
