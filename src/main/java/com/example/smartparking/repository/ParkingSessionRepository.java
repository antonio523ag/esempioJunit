package com.example.smartparking.repository;

import com.example.smartparking.entity.ParkingSession;
import com.example.smartparking.entity.SessionStatus;
import com.example.smartparking.repository.projection.RevenueByVehicleType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Le associazioni {@code spot} e {@code user} sono LAZY: i metodi di lettura usano
 * {@link EntityGraph} / {@code join fetch} così i mapper possono leggerle fuori transazione
 * (open-in-view è disabilitato).
 */
public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {

    boolean existsByLicensePlateAndStatus(String licensePlate, SessionStatus status);

    boolean existsBySpotId(Long spotId);

    @EntityGraph(attributePaths = {"spot", "user"})
    Optional<ParkingSession> findByLicensePlateAndStatus(String licensePlate, SessionStatus status);

    @EntityGraph(attributePaths = {"spot", "user"})
    Optional<ParkingSession> findByLicensePlateAndStatusAndUserUsername(String licensePlate,
                                                                         SessionStatus status,
                                                                         String username);

    @EntityGraph(attributePaths = {"spot", "user"})
    Optional<ParkingSession> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"spot", "user"})
    List<ParkingSession> findByUserUsernameOrderByEntryTimeDesc(String username);

    @EntityGraph(attributePaths = {"spot", "user"})
    List<ParkingSession> findAllByOrderByEntryTimeDesc();

    @EntityGraph(attributePaths = {"spot", "user"})
    List<ParkingSession> findByStatusOrderByEntryTimeDesc(SessionStatus status);

    /** Sessioni attualmente in corso, dalla più vecchia alla più recente. */
    @Query("""
            select s from ParkingSession s
            join fetch s.spot
            left join fetch s.user
            where s.status = com.example.smartparking.entity.SessionStatus.ACTIVE
            order by s.entryTime asc
            """)
    List<ParkingSession> findActiveSessions();

    /** Incassi delle sessioni completate con uscita in [from, to), raggruppati per tipologia. */
    @Query("""
            select new com.example.smartparking.repository.projection.RevenueByVehicleType(
                s.vehicleType, count(s), sum(s.totalCost))
            from ParkingSession s
            where s.status = com.example.smartparking.entity.SessionStatus.COMPLETED
              and s.exitTime >= :from
              and s.exitTime < :to
            group by s.vehicleType
            order by s.vehicleType
            """)
    List<RevenueByVehicleType> sumRevenueByVehicleType(@Param("from") LocalDateTime from,
                                                      @Param("to") LocalDateTime to);
}
