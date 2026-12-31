package org.example.ticketbooking;

public class BookingResult {
    private final boolean successful;
    private final String message;
    private final String transactionId;

    public BookingResult(boolean successful, String message, String transactionId) {
        this.successful = successful;
        this.message = message;
        this.transactionId = transactionId;
    }

    public boolean isSuccessful() { return successful; }
    public String getMessage() { return message; }
    public String getTransactionId() { return transactionId; }
}
