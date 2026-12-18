package com.example.smartparking.repository;

import com.example.smartparking.entity.Subscription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    /** true se esiste un abbonamento attivo per la targa, valido nella data indicata (estremi inclusi). */
    @Query("""
            select case when count(s) > 0 then true else false end
            from Subscription s
            where s.licensePlate = :plate
              and s.active = true
              and s.validFrom <= :date
              and s.validUntil >= :date
            """)
    boolean existsActiveForPlate(@Param("plate") String licensePlate, @Param("date") LocalDate date);

    @EntityGraph(attributePaths = "user")
    List<Subscription> findByUserUsernameOrderByValidFromDesc(String username);

    @EntityGraph(attributePaths = "user")
    List<Subscription> findAllByOrderByValidFromDesc();

    @EntityGraph(attributePaths = "user")
    Optional<Subscription> findWithUserById(Long id);
}
