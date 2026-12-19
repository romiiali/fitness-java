package gym.model;

import gym.model.enums.InvoiceStatus;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private int invoiceId;
    private int memberId;
    private int subscriptionId;
    private double totalAmount;
    private LocalDate issueDate;
    private InvoiceStatus status;
    private List<Payment> payments;

    public Invoice(int invoiceId, int memberId, int subscriptionId, double totalAmount, LocalDate issueDate) {
        this.invoiceId = invoiceId;
        this.memberId = memberId;
        this.subscriptionId = subscriptionId;
        this.totalAmount = totalAmount;
        this.issueDate = issueDate;
        this.status = InvoiceStatus.UNPAID;
        this.payments = new ArrayList<>();
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
        updateStatus();
    }

    public double getTotalPaid() {
        double sum = 0.0;
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            sum = sum + p.getAmount();
        }
        return sum;
    }

    public double getBalance() {
        return totalAmount - getTotalPaid();
    }

    public void updateStatus() {
        double paid = getTotalPaid();
        if (paid <= 0) {
            status = InvoiceStatus.UNPAID;
        } else if (paid < totalAmount) {
            status = InvoiceStatus.PARTIALLY_PAID;
        } else {
            status = InvoiceStatus.PAID;
        }
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public InvoiceStatus getStatus() {
        return status;
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    @Override
    public String toString() {
        return "Invoice #" + invoiceId + " | Total: " + totalAmount + " | Balance: " + getBalance() + " | Status: " + status;
    }
}
