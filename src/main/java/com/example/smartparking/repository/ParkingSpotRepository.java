package com.example.smartparking.repository;

import com.example.smartparking.entity.ParkingSpot;
import com.example.smartparking.entity.SpotStatus;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.repository.projection.SpotCountView;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    Optional<ParkingSpot> findByCode(String code);

    boolean existsByCode(String code);

    List<ParkingSpot> findAllByOrderByCodeAsc();

    List<ParkingSpot> findByVehicleTypeOrderByCodeAsc(VehicleType vehicleType);

    long countByStatus(SpotStatus status);

    /**
     * Primo posto compatibile nello stato richiesto (ordinato per codice).
     * Il lock pessimistico evita che due ingressi concorrenti ottengano lo stesso posto.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSpot> findFirstByVehicleTypeAndStatusOrderByCodeAsc(VehicleType vehicleType, SpotStatus status);

    /** Variante JPQL esplicita: elenco dei posti liberi per tipologia, in ordine di codice. */
    @Query("""
            select s from ParkingSpot s
            where s.vehicleType = :vehicleType
              and s.status = com.example.smartparking.entity.SpotStatus.FREE
            order by s.code asc
            """)
    List<ParkingSpot> findFreeSpots(@Param("vehicleType") VehicleType vehicleType);

    @Query("""
            select s.vehicleType as vehicleType, s.status as status, count(s) as total
            from ParkingSpot s
            group by s.vehicleType, s.status
            """)
    List<SpotCountView> countGroupedByVehicleTypeAndStatus();
}
