package org.example.ticketbooking;

public interface INotificationService {
    void sendBookingConfirmation(BookingRequest booking);
}
