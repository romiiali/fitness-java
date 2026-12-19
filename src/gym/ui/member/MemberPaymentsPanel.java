package gym.ui.member;

import gym.model.Invoice;
import gym.model.Member;
import gym.model.Payment;
import gym.model.Subscription;
import gym.service.PaymentService;
import gym.service.SubscriptionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MemberPaymentsPanel extends JPanel {
    private Member currentMember;
    private PaymentService paymentService;
    private SubscriptionService subscriptionService;

    private JLabel memberNameLabel;
    private JLabel subscriptionLabel;
    private JLabel balanceLabel;

    private DefaultTableModel invoicesTableModel;
    private JTable invoicesTable;
    private DefaultTableModel paymentsTableModel;

    public MemberPaymentsPanel(Member currentMember) {
        this.currentMember = currentMember;
        this.paymentService = new PaymentService();
        this.subscriptionService = new SubscriptionService(paymentService);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel: Member info, subscription status, and balance
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JPanel headerRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 2));
        memberNameLabel = new JLabel("Member: -");
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadMemberData());
        headerRow.add(memberNameLabel);
        headerRow.add(refreshButton);
        topPanel.add(headerRow);

        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 2));
        subscriptionLabel = new JLabel("Subscription: -");
        balanceLabel = new JLabel("Outstanding Balance: 0.00");
        infoRow.add(subscriptionLabel);
        infoRow.add(balanceLabel);
        topPanel.add(infoRow);

        add(topPanel, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        String[] invoiceColumns = {"Invoice ID", "Sub ID", "Total", "Paid", "Balance", "Status", "Issue Date"};
        invoicesTableModel = new DefaultTableModel(invoiceColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        invoicesTable = new JTable(invoicesTableModel);
        invoicesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane invoicesScroll = new JScrollPane(invoicesTable);
        invoicesScroll.setBorder(BorderFactory.createTitledBorder("My Invoices"));
        tablesPanel.add(invoicesScroll);

        String[] paymentColumns = {"Payment ID", "Invoice ID", "Amount", "Method", "Date"};
        paymentsTableModel = new DefaultTableModel(paymentColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable paymentsTable = new JTable(paymentsTableModel);
        JScrollPane paymentsScroll = new JScrollPane(paymentsTable);
        paymentsScroll.setBorder(BorderFactory.createTitledBorder("My Payment History"));
        tablesPanel.add(paymentsScroll);

        add(tablesPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton receiptButton = new JButton("Print Receipt");
        receiptButton.addActionListener(e -> handlePrintReceipt());
        bottomPanel.add(receiptButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadMemberData();
    }

    public void loadMemberData() {
        invoicesTableModel.setRowCount(0);
        paymentsTableModel.setRowCount(0);

        if (currentMember == null) {
            memberNameLabel.setText("Member: -");
            subscriptionLabel.setText("Subscription: -");
            balanceLabel.setText("Outstanding Balance: 0.00");
            return;
        }

        int memberId = currentMember.getMemberId();
        memberNameLabel.setText("Member: " + memberId + " - " + currentMember.getFullName());

        Subscription sub = subscriptionService.getLatestSubscriptionForMember(memberId);
        if (sub == null) {
            subscriptionLabel.setText("Subscription: None");
        } else {
            subscriptionLabel.setText("Subscription: " + sub.getStatus() + " (Ends: " + sub.getEndDate() + ")");
        }

        double balance = paymentService.getOutstandingBalance(memberId);
        balanceLabel.setText("Outstanding Balance: " + String.format("%.2f", balance));

        List<Invoice> invoices = paymentService.getInvoicesForMember(memberId);
        for (int i = 0; i < invoices.size(); i++) {
            Invoice inv = invoices.get(i);
            Object[] row = {
                    inv.getInvoiceId(),
                    inv.getSubscriptionId(),
                    String.format("%.2f", inv.getTotalAmount()),
                    String.format("%.2f", inv.getTotalPaid()),
                    String.format("%.2f", inv.getBalance()),
                    inv.getStatus(),
                    inv.getIssueDate()
            };
            invoicesTableModel.addRow(row);
        }

        List<Payment> payments = paymentService.getPaymentsForMember(memberId);
        for (int i = 0; i < payments.size(); i++) {
            Payment p = payments.get(i);
            Object[] row = {
                    p.getPaymentId(),
                    p.getInvoiceId(),
                    String.format("%.2f", p.getAmount()),
                    p.getMethod(),
                    p.getPaymentDate()
            };
            paymentsTableModel.addRow(row);
        }
    }

    private void handlePrintReceipt() {
        int row = invoicesTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an invoice from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int invoiceId = (int) invoicesTableModel.getValueAt(row, 0);
        Invoice invoice = paymentService.findInvoiceById(invoiceId);
        if (invoice == null) {
            JOptionPane.showMessageDialog(this, "Invoice not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String receipt = paymentService.buildReceiptText(invoice);
        JTextArea textArea = new JTextArea(receipt, 16, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}
