package org.example.ticketbooking;

public interface IPaymentGateway {
    PaymentResult processPayment(String customerId, long amountInCents);
}
