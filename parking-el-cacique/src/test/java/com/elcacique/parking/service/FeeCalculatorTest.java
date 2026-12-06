package com.elcacique.parking.service;

import com.elcacique.parking.exception.InvalidVehicleException;
import com.elcacique.parking.model.BillDetail;
import com.elcacique.parking.model.Car;
import com.elcacique.parking.model.Motorcycle;
import com.elcacique.parking.model.Pickup;
import com.elcacique.parking.util.DateTimeUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeeCalculatorTest {

    private final FeeCalculator calculator = new FeeCalculator();

    private static LocalDateTime at(String text) throws Exception {
        return DateTimeUtil.parse(text);
    }

    @Test
    void firstTenMinutesAreFree() throws Exception {
        BillDetail d = calculator.calculate(new Car("ABC123", false), at("05/12/2026 07:00"),
                at("05/12/2026 07:10"), BigDecimal.ZERO);
        assertEquals(0, d.total());
    }

    @Test
    void carSevenFractions() throws Exception {
        BillDetail d = calculator.calculate(new Car("ABC123", false), at("05/12/2026 07:30"),
                at("05/12/2026 09:10"), BigDecimal.ZERO);
        assertEquals(8_400, d.total());
    }

    @Test
    void motorcycleWithNightFraction() throws Exception {
        BillDetail d = calculator.calculate(new Motorcycle("XYZ12D", false), at("05/12/2026 21:50"),
                at("05/12/2026 22:20"), BigDecimal.ZERO);
        assertEquals(1, d.nightFractions());
        assertEquals(1_350, d.total());
    }

    @Test
    void electricCarWithEnergy() throws Exception {
        BillDetail d = calculator.calculate(new Car("ABC123", true), at("05/12/2026 10:00"),
                at("05/12/2026 12:15"), new BigDecimal("12.5"));
        assertEquals(16_650, d.total());
    }

    @Test
    void pickupPaysTwentyFivePercentMore() throws Exception {
        BillDetail d = calculator.calculate(new Pickup("JKL456", false), at("05/12/2026 08:00"),
                at("05/12/2026 09:00"), BigDecimal.ZERO);
        assertEquals(6_000, d.total());
    }

    @Test
    void dailyCapIsAppliedEveryTwentyFourHours() throws Exception {
        BillDetail oneDay = calculator.calculate(new Car("ABC123", false), at("05/12/2026 08:00"),
                at("06/12/2026 08:00"), BigDecimal.ZERO);
        assertEquals(25_000, oneDay.total());
        BillDetail twoDays = calculator.calculate(new Car("ABC123", false), at("05/12/2026 08:00"),
                at("07/12/2026 08:00"), BigDecimal.ZERO);
        assertEquals(50_000, twoDays.total());
    }

    @Test
    void electricPickupIsRejected() {
        assertThrows(InvalidVehicleException.class, () -> new Pickup("JKL456", true));
    }
}
