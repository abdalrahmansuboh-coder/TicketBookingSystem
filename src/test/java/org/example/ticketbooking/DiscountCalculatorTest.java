package org.example.ticketbooking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {
    private final DiscountCalculator calculator = new DiscountCalculator();

    // Feasible pairwise rows across customer type, order block, and newsletter.
    @ParameterizedTest
    @CsvSource({
        "NEW,0,false,5",
        "NEW,0,true,7",
        "NEW,9,false,5",
        "NEW,9,true,7",
        "REGULAR,0,false,8",
        "REGULAR,9,true,10",
        "REGULAR,10,false,13",
        "REGULAR,10,true,15",
        "PREMIUM,0,true,12",
        "PREMIUM,10,false,15"
    })
    void calculatesDiscountForPairwiseRows(CustomerType type, int orders,
                                            boolean newsletter, int expected) {
        BookingRequest request = request(type, orders, newsletter, 1, 10000);
        assertEquals(expected, calculator.calculateDiscountPercent(request));
    }

    @Test
    void rejectsNegativeOrderCount() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercent(
                        request(CustomerType.REGULAR, -1, false, 1, 1000)));
    }

    @Test
    void rejectsNullCustomerType() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercent(
                        request(null, 0, false, 1, 1000)));
    }

    @Test
    void rejectsInfeasibleNewCustomerWithTenOrders() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercent(
                        request(CustomerType.NEW, 10, false, 1, 1000)));
    }

    @Test
    void discountIsCappedAtFifteenPercent() {
        BookingRequest request = request(CustomerType.PREMIUM, 10, true, 1, 10000);
        assertEquals(15, calculator.calculateDiscountPercent(request));
    }

    @Test
    void discardsFractionalCentByIntegerDivision() {
        BookingRequest request = request(CustomerType.NEW, 0, false, 1, 101);
        assertEquals(5, calculator.calculateDiscountInCents(request));
    }

    private BookingRequest request(CustomerType type, int orders, boolean newsletter,
                                   int quantity, long price) {
        return new BookingRequest("C1", "E1", quantity, price, type, orders, newsletter);
    }
}
