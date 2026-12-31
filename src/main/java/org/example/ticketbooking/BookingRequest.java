package org.example.ticketbooking;

public class BookingRequest {
    private final String customerId;
    private final String eventId;
    private final int ticketQuantity;
    private final long pricePerTicketInCents;
    private final CustomerType customerType;
    private final int totalOrdersInLastYear;
    private final boolean subscribedToNewsletter;

    public BookingRequest(String customerId, String eventId, int ticketQuantity,
                          long pricePerTicketInCents, CustomerType customerType,
                          int totalOrdersInLastYear, boolean subscribedToNewsletter) {
        this.customerId = customerId;
        this.eventId = eventId;
        this.ticketQuantity = ticketQuantity;
        this.pricePerTicketInCents = pricePerTicketInCents;
        this.customerType = customerType;
        this.totalOrdersInLastYear = totalOrdersInLastYear;
        this.subscribedToNewsletter = subscribedToNewsletter;
    }

    // Compatibility constructor for the original M1 request shape.
    public BookingRequest(String customerId, String eventId, int ticketQuantity,
                          long pricePerTicketInCents) {
        this(customerId, eventId, ticketQuantity, pricePerTicketInCents,
             CustomerType.REGULAR, 0, false);
    }

    public String getCustomerId() { return customerId; }
    public String getEventId() { return eventId; }
    public int getTicketQuantity() { return ticketQuantity; }
    public long getPricePerTicketInCents() { return pricePerTicketInCents; }
    public CustomerType getCustomerType() { return customerType; }
    public int getTotalOrdersInLastYear() { return totalOrdersInLastYear; }
    public boolean isSubscribedToNewsletter() { return subscribedToNewsletter; }
}
