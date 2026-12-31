package org.example.ticketbooking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingManagerTest {
    private IPaymentGateway paymentGateway;
    private INotificationService notificationService;
    private IEventRepository eventRepository;
    private BookingManager manager;

    @BeforeEach
    void setUp() {
        paymentGateway = mock(IPaymentGateway.class);
        notificationService = mock(INotificationService.class);
        eventRepository = mock(IEventRepository.class);
        manager = new BookingManager(paymentGateway, notificationService, eventRepository);
    }

    @Test
    void successfulBookingUsesDiscountedAmountAndNotifies() {
        BookingRequest request = new BookingRequest(
                "C1", "E1", 2, 10000, CustomerType.PREMIUM, 10, true);
        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment("C1", 17000))
                .thenReturn(new PaymentResult(true, "TX-1"));

        BookingResult result = manager.book(request);

        assertTrue(result.isSuccessful());
        assertEquals("TX-1", result.getTransactionId());
        verify(eventRepository).isSoldOut("E1");
        verify(paymentGateway).processPayment("C1", 17000);
        verify(eventRepository).saveBooking(request);
        verify(notificationService).sendBookingConfirmation(request);
    }

    @Test
    void invalidRequestIsRejectedBeforeDependenciesAreCalled() {
        BookingRequest request = new BookingRequest(
                " ", "E1", 1, 1000, CustomerType.REGULAR, 0, false);

        assertThrows(IllegalArgumentException.class, () -> manager.book(request));

        verifyNoInteractions(paymentGateway, notificationService, eventRepository);
    }

    @Test
    void soldOutEventDoesNotChargeOrSaveOrNotify() {
        BookingRequest request = new BookingRequest(
                "C1", "E1", 1, 1000, CustomerType.REGULAR, 0, false);
        when(eventRepository.isSoldOut("E1")).thenReturn(true);

        BookingResult result = manager.book(request);

        assertFalse(result.isSuccessful());
        verify(eventRepository).isSoldOut("E1");
        verifyNoInteractions(paymentGateway, notificationService);
        verify(eventRepository, never()).saveBooking(any());
    }

    @Test
    void failedPaymentDoesNotSaveOrNotify() {
        BookingRequest request = new BookingRequest(
                "C1", "E1", 1, 1000, CustomerType.REGULAR, 0, false);
        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment("C1", 920))
                .thenReturn(new PaymentResult(false, null));

        BookingResult result = manager.book(request);

        assertFalse(result.isSuccessful());
        verify(paymentGateway).processPayment("C1", 920);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
    }
}
