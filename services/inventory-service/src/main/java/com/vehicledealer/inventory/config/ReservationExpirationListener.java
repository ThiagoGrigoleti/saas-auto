package com.vehicledealer.inventory.config;

import com.vehicledealer.inventory.features.vehicle.Vehicle;
import com.vehicledealer.inventory.features.vehicle.VehicleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Slf4j
public class ReservationExpirationListener extends KeyExpirationEventMessageListener {

    private static final String RESERVATION_KEY_PREFIX = "vehicle:reservation:";

    private final VehicleRepository vehicleRepository;

    public ReservationExpirationListener(RedisMessageListenerContainer listenerContainer,
                                         VehicleRepository vehicleRepository) {
        super(listenerContainer);
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    @Transactional
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();

        if (!expiredKey.startsWith(RESERVATION_KEY_PREFIX)) {
            return;
        }

        String vehicleIdStr = expiredKey.substring(RESERVATION_KEY_PREFIX.length());
        UUID vehicleId = UUID.fromString(vehicleIdStr);

        vehicleRepository.findById(vehicleId).ifPresent(vehicle -> {
            if (vehicle.getStatus() == Vehicle.VehicleStatus.RESERVED) {
                vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);
                log.info("Reservation expired for vehicle {}, status reverted to AVAILABLE", vehicleId);
            }
        });
    }
}
