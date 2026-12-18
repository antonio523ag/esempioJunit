package com.example.smartparking.service;

import com.example.smartparking.entity.Subscription;
import com.example.smartparking.entity.User;
import com.example.smartparking.exception.InvalidRequestException;
import com.example.smartparking.exception.ResourceNotFoundException;
import com.example.smartparking.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    /** true se la targa ha un abbonamento attivo e valido nella data indicata. */
    public boolean hasActiveSubscription(String licensePlate, LocalDate date) {
        return subscriptionRepository.existsActiveForPlate(LicensePlates.normalize(licensePlate), date);
    }

    public List<Subscription> findByUsername(String username) {
        return subscriptionRepository.findByUserUsernameOrderByValidFromDesc(username);
    }

    public List<Subscription> findAll() {
        return subscriptionRepository.findAllByOrderByValidFromDesc();
    }

    @Transactional
    public Subscription create(User user, String licensePlate, LocalDate validFrom, LocalDate validUntil) {
        if (validUntil.isBefore(validFrom)) {
            throw new InvalidRequestException("La data di fine deve essere uguale o successiva alla data di inizio");
        }
        Subscription subscription = Subscription.builder()
                .user(user)
                .licensePlate(LicensePlates.normalize(licensePlate))
                .validFrom(validFrom)
                .validUntil(validUntil)
                .active(true)
                .build();
        return subscriptionRepository.save(subscription);
    }

    @Transactional
    public Subscription deactivate(Long id) {
        Subscription subscription = subscriptionRepository.findWithUserById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Abbonamento", id));
        subscription.setActive(false);
        return subscription;
    }
}
