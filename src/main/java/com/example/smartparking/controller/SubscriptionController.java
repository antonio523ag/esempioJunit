package com.example.smartparking.controller;

import com.example.smartparking.dto.subscription.SubscriptionRequest;
import com.example.smartparking.dto.subscription.SubscriptionResponse;
import com.example.smartparking.facade.SubscriptionFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionFacade subscriptionFacade;

    /** I propri abbonamenti. */
    @GetMapping("/subscriptions/me")
    @PreAuthorize("hasRole('USER')")
    public List<SubscriptionResponse> mySubscriptions(@AuthenticationPrincipal UserDetails principal) {
        return subscriptionFacade.getMySubscriptions(principal.getUsername());
    }

    @GetMapping("/admin/subscriptions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SubscriptionResponse> all() {
        return subscriptionFacade.getAll();
    }

    @PostMapping("/admin/subscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SubscriptionResponse create(@Valid @RequestBody SubscriptionRequest request) {
        return subscriptionFacade.create(request);
    }

    @PatchMapping("/admin/subscriptions/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public SubscriptionResponse deactivate(@PathVariable Long id) {
        return subscriptionFacade.deactivate(id);
    }
}
