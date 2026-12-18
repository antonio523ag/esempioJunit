package com.example.smartparking.facade;

import com.example.smartparking.dto.subscription.SubscriptionRequest;
import com.example.smartparking.dto.subscription.SubscriptionResponse;
import com.example.smartparking.entity.User;
import com.example.smartparking.mapper.SubscriptionMapper;
import com.example.smartparking.service.SubscriptionService;
import com.example.smartparking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SubscriptionFacade {

    private final SubscriptionService subscriptionService;
    private final UserService userService;
    private final SubscriptionMapper subscriptionMapper;

    public List<SubscriptionResponse> getMySubscriptions(String username) {
        return subscriptionMapper.toResponseList(subscriptionService.findByUsername(username));
    }

    public List<SubscriptionResponse> getAll() {
        return subscriptionMapper.toResponseList(subscriptionService.findAll());
    }

    public SubscriptionResponse create(SubscriptionRequest request) {
        User user = userService.getById(request.userId());
        return subscriptionMapper.toResponse(subscriptionService.create(
                user, request.licensePlate(), request.validFrom(), request.validUntil()));
    }

    public SubscriptionResponse deactivate(Long id) {
        return subscriptionMapper.toResponse(subscriptionService.deactivate(id));
    }
}
