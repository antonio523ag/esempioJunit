package service;

import com.example.smartparking.SmartParkingApplication;
import com.example.smartparking.entity.ParkingSession;
import com.example.smartparking.entity.User;
import com.example.smartparking.entity.VehicleType;
import com.example.smartparking.service.ParkingService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
@ContextConfiguration(classes = SmartParkingApplication.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ParkingServiceTests {
    @Autowired
    private ParkingService parkingService;


    @Test
    @Order(2)
    protected void checkInSenzaUtente(){
        VehicleType vehicleType = VehicleType.MOTO;
        //parkingService.checkIn("...", vehicleType, null);
        //Assertions.assertTrue(()->parkingService.checkIn("...", vehicleType, null)!=null);
        assertThat(parkingService.checkIn("...", vehicleType, null))
                .isNotNull().extracting(ParkingSession::getLicensePlate)
                .isNotNull();
    }

    @Test
    @Order(1)
    protected void checkInSenzaVeicolo(){
        User user = new User(1L,null,null,null,false,null);
        parkingService.checkIn("...", null, user);
        //TODO fare il test
    }


}
