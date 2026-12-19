package gym.service;

import gym.data.DataStore;
import gym.model.Invoice;
import gym.model.Payment;
import gym.model.enums.InvoiceStatus;
import gym.model.enums.PaymentMethod;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PaymentService {
    private DataStore dataStore;

    public PaymentService() {
        this.dataStore = DataStore.getInstance();
    }

    public Invoice createInvoice(int memberId, int subscriptionId, double totalAmount) {
        if (totalAmount <= 0) {
            throw new IllegalArgumentException("Invoice amount must be greater than zero.");
        }

        int invoiceId = dataStore.nextId();
        Invoice invoice = new Invoice(invoiceId, memberId, subscriptionId, totalAmount, LocalDate.now());
        dataStore.getInvoices().add(invoice);
        dataStore.save();
        return invoice;
    }

    public Payment recordPayment(Invoice invoice, double amount, PaymentMethod method) {
        if (invoice == null) {
            throw new IllegalArgumentException("Please select a valid invoice.");
        }
        if (method == null) {
            throw new IllegalArgumentException("Please select a payment method.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        double balance = invoice.getBalance();
        if (invoice.getStatus() == InvoiceStatus.PAID || balance <= 0) {
            throw new IllegalStateException("This invoice is already fully paid.");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Amount exceeds remaining balance (" + balance + ").");
        }

        int paymentId = dataStore.nextId();
        Payment payment = new Payment(paymentId, invoice.getInvoiceId(), invoice.getMemberId(), amount, method, LocalDate.now());
        invoice.addPayment(payment);
        dataStore.getPayments().add(payment);
        dataStore.save();
        return payment;
    }

    public Invoice findInvoiceById(int invoiceId) {
        List<Invoice> allInvoices = dataStore.getInvoices();
        for (int i = 0; i < allInvoices.size(); i++) {
            Invoice inv = allInvoices.get(i);
            if (inv.getInvoiceId() == invoiceId) {
                return inv;
            }
        }
        return null;
    }

    public List<Invoice> getInvoicesForMember(int memberId) {
        List<Invoice> result = new ArrayList<>();
        List<Invoice> allInvoices = dataStore.getInvoices();
        for (int i = 0; i < allInvoices.size(); i++) {
            Invoice inv = allInvoices.get(i);
            if (inv.getMemberId() == memberId) {
                result.add(inv);
            }
        }
        return result;
    }

    public List<Payment> getPaymentsForMember(int memberId) {
        List<Payment> result = new ArrayList<>();
        List<Payment> allPayments = dataStore.getPayments();
        for (int i = 0; i < allPayments.size(); i++) {
            Payment p = allPayments.get(i);
            if (p.getMemberId() == memberId) {
                result.add(p);
            }
        }
        return result;
    }

    public double getOutstandingBalance(int memberId) {
        double totalBalance = 0.0;
        List<Invoice> memberInvoices = getInvoicesForMember(memberId);
        for (int i = 0; i < memberInvoices.size(); i++) {
            Invoice inv = memberInvoices.get(i);
            totalBalance = totalBalance + inv.getBalance();
        }
        return totalBalance;
    }

    public String buildReceiptText(Invoice invoice) {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        String text = "";
        text = text + "====================================\n";
        text = text + "      GYM MANAGEMENT RECEIPT        \n";
        text = text + "====================================\n";
        text = text + "Invoice ID      : #" + invoice.getInvoiceId() + "\n";
        text = text + "Member ID       : " + invoice.getMemberId() + "\n";
        text = text + "Subscription ID : " + invoice.getSubscriptionId() + "\n";
        text = text + "Issue Date      : " + invoice.getIssueDate() + "\n";
        text = text + "Status          : " + invoice.getStatus() + "\n";
        text = text + "------------------------------------\n";
        text = text + "Total Amount    : " + String.format("%.2f", invoice.getTotalAmount()) + "\n";
        text = text + "Total Paid      : " + String.format("%.2f", invoice.getTotalPaid()) + "\n";
        text = text + "Remaining       : " + String.format("%.2f", invoice.getBalance()) + "\n";
        text = text + "------------------------------------\n";
        text = text + "Payments:\n";

        List<Payment> invoicePayments = invoice.getPayments();
        if (invoicePayments.size() == 0) {
            text = text + "  No payments recorded yet.\n";
        } else {
            for (int i = 0; i < invoicePayments.size(); i++) {
                Payment p = invoicePayments.get(i);
                text = text + "  #" + p.getPaymentId()
                        + " | " + p.getPaymentDate()
                        + " | " + p.getMethod()
                        + " | " + String.format("%.2f", p.getAmount()) + "\n";
            }
        }
        text = text + "====================================\n";
        return text;
    }
}
