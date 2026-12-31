package org.example.ticketbooking;

public class BookingManager {
    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;
    private final DiscountCalculator discountCalculator;

    public BookingManager(IPaymentGateway paymentGateway,
                          INotificationService notificationService,
                          IEventRepository eventRepository) {
        this(paymentGateway, notificationService, eventRepository, new DiscountCalculator());
    }

    public BookingManager(IPaymentGateway paymentGateway,
                          INotificationService notificationService,
                          IEventRepository eventRepository,
                          DiscountCalculator discountCalculator) {
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.eventRepository = eventRepository;
        this.discountCalculator = discountCalculator;
    }

    public BookingResult book(BookingRequest request) {
        validate(request);

        if (eventRepository.isSoldOut(request.getEventId())) {
            return new BookingResult(false, "Event is sold out", null);
        }

        long finalAmount = discountCalculator.calculateFinalAmountInCents(request);
        PaymentResult payment = paymentGateway.processPayment(
                request.getCustomerId(), finalAmount);

        if (payment == null || !payment.isSuccessful()) {
            return new BookingResult(false, "Payment failed", null);
        }

        eventRepository.saveBooking(request);
        notificationService.sendBookingConfirmation(request);
        return new BookingResult(true, "Booking successful", payment.getTransactionId());
    }

    private void validate(BookingRequest request) {
        if (request == null
                || request.getCustomerId() == null || request.getCustomerId().isBlank()
                || request.getEventId() == null || request.getEventId().isBlank()
                || request.getTicketQuantity() < 1 || request.getTicketQuantity() > 5
                || request.getPricePerTicketInCents() <= 0
                || request.getCustomerType() == null
                || request.getTotalOrdersInLastYear() < 0
                || (request.getCustomerType() == CustomerType.NEW
                    && request.getTotalOrdersInLastYear() >= 10)) {
            throw new IllegalArgumentException("Invalid booking request");
        }
    }
}
