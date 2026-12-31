package org.example.ticketbooking;

public class DiscountCalculator {

    public int calculateDiscountPercent(BookingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Booking request cannot be null");
        }
        if (request.getCustomerType() == null) {
            throw new IllegalArgumentException("Customer type cannot be null");
        }
        if (request.getTotalOrdersInLastYear() < 0) {
            throw new IllegalArgumentException("Order count cannot be negative");
        }
        if (request.getCustomerType() == CustomerType.NEW
                && request.getTotalOrdersInLastYear() >= 10) {
            throw new IllegalArgumentException(
                    "A new customer cannot have 10 or more previous orders");
        }

        int discount = 5; // Base discount for every valid customer.

        if (request.isSubscribedToNewsletter()) {
            discount += 2;
        }

        switch (request.getCustomerType()) {
            case REGULAR -> discount += 3;
            case PREMIUM -> discount += 5;
            case NEW -> { }
        }

        if (request.getTotalOrdersInLastYear() >= 10) {
            discount += 5;
        }

        return Math.min(discount, 15);
    }

    public long calculateDiscountInCents(BookingRequest request) {
        long subtotal = (long) request.getTicketQuantity()
                * request.getPricePerTicketInCents();
        return subtotal * calculateDiscountPercent(request) / 100;
    }

    public long calculateFinalAmountInCents(BookingRequest request) {
        long subtotal = (long) request.getTicketQuantity()
                * request.getPricePerTicketInCents();
        return subtotal - calculateDiscountInCents(request);
    }
}
