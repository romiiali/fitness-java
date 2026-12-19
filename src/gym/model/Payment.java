package gym.model;


import gym.model.enums.PaymentMethod;
import java.io.Serializable;
import java.time.LocalDate;

public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int paymentId;
    private int invoiceId;
    private int memberId;
    private double amount;
    private PaymentMethod method;
    private LocalDate paymentDate;

    public Payment(int paymentId, int invoiceId, int memberId, double amount, PaymentMethod method, LocalDate paymentDate) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.memberId = memberId;
        this.amount = amount;
        this.method = method;
        this.paymentDate = paymentDate;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public int getMemberId() {
        return memberId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }
}
