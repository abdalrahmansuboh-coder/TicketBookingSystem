package org.example.ticketbooking;

public interface IEventRepository {
    boolean isSoldOut(String eventId);
    void saveBooking(BookingRequest booking);
}
