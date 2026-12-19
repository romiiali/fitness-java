package gym.ui.admin;

import gym.model.Invoice;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.Payment;
import gym.model.Subscription;
import gym.model.enums.PaymentMethod;
import gym.service.PaymentService;
import gym.service.SubscriptionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminPaymentsPanel extends JPanel {
    private PaymentService paymentService;
    private SubscriptionService subscriptionService;

    private JComboBox<String> memberCombo;
    private JComboBox<String> planCombo;
    private JLabel subscriptionLabel;
    private JLabel balanceLabel;

    private DefaultTableModel invoicesTableModel;
    private JTable invoicesTable;
    private DefaultTableModel paymentsTableModel;

    private JTextField amountField;
    private JComboBox<PaymentMethod> methodCombo;

    private List<Member> loadedMembers = new ArrayList<>();
    private List<MembershipPlan> loadedPlans = new ArrayList<>();
    private boolean isLoading = false;

    public AdminPaymentsPanel() {
        this.paymentService = new PaymentService();
        this.subscriptionService = new SubscriptionService(paymentService);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel: Member selection, status, and subscription actions
        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        JPanel memberRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        memberRow.add(new JLabel("Member:"));
        memberCombo = new JComboBox<>();
        memberCombo.setPreferredSize(new Dimension(220, 26));
        memberCombo.addActionListener(e -> {
            if (!isLoading) {
                loadSelectedMemberData();
            }
        });
        memberRow.add(memberCombo);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshAll());
        memberRow.add(refreshButton);
        topPanel.add(memberRow);

        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 2));
        subscriptionLabel = new JLabel("Subscription: -");
        balanceLabel = new JLabel("Outstanding Balance: 0.00");
        infoRow.add(subscriptionLabel);
        infoRow.add(balanceLabel);
        topPanel.add(infoRow);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionRow.add(new JLabel("Plan:"));
        planCombo = new JComboBox<>();
        planCombo.setPreferredSize(new Dimension(200, 26));
        actionRow.add(planCombo);

        JButton assignButton = new JButton("Assign");
        JButton renewButton = new JButton("Renew");
        JButton freezeButton = new JButton("Freeze");
        JButton unfreezeButton = new JButton("Unfreeze");
        JButton cancelButton = new JButton("Cancel");

        assignButton.addActionListener(e -> handleAssign());
        renewButton.addActionListener(e -> handleRenew());
        freezeButton.addActionListener(e -> handleFreeze());
        unfreezeButton.addActionListener(e -> handleUnfreeze());
        cancelButton.addActionListener(e -> handleCancel());

        actionRow.add(assignButton);
        actionRow.add(renewButton);
        actionRow.add(freezeButton);
        actionRow.add(unfreezeButton);
        actionRow.add(cancelButton);
        topPanel.add(actionRow);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Invoices table + Payments history table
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
        invoicesScroll.setBorder(BorderFactory.createTitledBorder("Invoices"));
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
        paymentsScroll.setBorder(BorderFactory.createTitledBorder("Payment History"));
        tablesPanel.add(paymentsScroll);

        add(tablesPanel, BorderLayout.CENTER);

        // Bottom Panel: Record payment & print receipt
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Record Payment / Receipt"));

        bottomPanel.add(new JLabel("Amount:"));
        amountField = new JTextField(8);
        bottomPanel.add(amountField);

        bottomPanel.add(new JLabel("Method:"));
        methodCombo = new JComboBox<>(PaymentMethod.values());
        bottomPanel.add(methodCombo);

        JButton recordButton = new JButton("Record Payment");
        JButton receiptButton = new JButton("Print Receipt");

        recordButton.addActionListener(e -> handleRecordPayment());
        receiptButton.addActionListener(e -> handlePrintReceipt());

        bottomPanel.add(recordButton);
        bottomPanel.add(receiptButton);

        add(bottomPanel, BorderLayout.SOUTH);

        refreshAll();
    }

    public void refreshAll() {
        loadMembers();
        loadPlans();
        loadSelectedMemberData();
    }

    private void loadMembers() {
        isLoading = true;
        memberCombo.removeAllItems();
        loadedMembers.clear();

        List<Member> members = subscriptionService.getAllMembers();
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            loadedMembers.add(m);
            memberCombo.addItem(m.getMemberId() + " - " + m.getFullName());
        }
        isLoading = false;
    }

    private void loadPlans() {
        planCombo.removeAllItems();
        loadedPlans.clear();

        List<MembershipPlan> plans = subscriptionService.getAllPlans();
        for (int i = 0; i < plans.size(); i++) {
            MembershipPlan p = plans.get(i);
            loadedPlans.add(p);
            planCombo.addItem(p.toString());
        }
    }

    private Member getSelectedMember() {
        int index = memberCombo.getSelectedIndex();
        if (index < 0 || index >= loadedMembers.size()) {
            return null;
        }
        return loadedMembers.get(index);
    }

    private MembershipPlan getSelectedPlan() {
        int index = planCombo.getSelectedIndex();
        if (index < 0 || index >= loadedPlans.size()) {
            return null;
        }
        return loadedPlans.get(index);
    }

    private void loadSelectedMemberData() {
        invoicesTableModel.setRowCount(0);
        paymentsTableModel.setRowCount(0);

        Member member = getSelectedMember();
        if (member == null) {
            subscriptionLabel.setText("Subscription: -");
            balanceLabel.setText("Outstanding Balance: 0.00");
            return;
        }

        Subscription sub = subscriptionService.getLatestSubscriptionForMember(member.getMemberId());
        if (sub == null) {
            subscriptionLabel.setText("Subscription: None");
        } else {
            subscriptionLabel.setText("Subscription: " + sub.getStatus() + " (Ends: " + sub.getEndDate() + ")");
        }

        double balance = paymentService.getOutstandingBalance(member.getMemberId());
        balanceLabel.setText("Outstanding Balance: " + String.format("%.2f", balance));

        List<Invoice> invoices = paymentService.getInvoicesForMember(member.getMemberId());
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

        List<Payment> payments = paymentService.getPaymentsForMember(member.getMemberId());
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

    private void handleAssign() {
        Member member = getSelectedMember();
        MembershipPlan plan = getSelectedPlan();
        if (member == null || plan == null) {
            JOptionPane.showMessageDialog(this, "Please select a member and a plan.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            subscriptionService.assignSubscription(member, plan);
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Subscription assigned and invoice created.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRenew() {
        Member member = getSelectedMember();
        MembershipPlan plan = getSelectedPlan();
        if (member == null || plan == null) {
            JOptionPane.showMessageDialog(this, "Please select a member and a plan.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Subscription sub = subscriptionService.getLatestSubscriptionForMember(member.getMemberId());
        if (sub == null) {
            JOptionPane.showMessageDialog(this, "This member has no subscription to renew.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            subscriptionService.renewSubscription(sub, plan);
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Subscription renewed and invoice created.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleFreeze() {
        Member member = getSelectedMember();
        if (member == null) {
            return;
        }
        Subscription sub = subscriptionService.getLatestSubscriptionForMember(member.getMemberId());
        try {
            subscriptionService.freezeSubscription(sub);
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Subscription frozen.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUnfreeze() {
        Member member = getSelectedMember();
        if (member == null) {
            return;
        }
        Subscription sub = subscriptionService.getLatestSubscriptionForMember(member.getMemberId());
        try {
            subscriptionService.unfreezeSubscription(sub);
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Subscription unfrozen.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancel() {
        Member member = getSelectedMember();
        if (member == null) {
            return;
        }
        Subscription sub = subscriptionService.getLatestSubscriptionForMember(member.getMemberId());
        try {
            subscriptionService.cancelSubscription(sub);
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Subscription cancelled.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Invoice getSelectedInvoice() {
        int row = invoicesTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int invoiceId = (int) invoicesTableModel.getValueAt(row, 0);
        return paymentService.findInvoiceById(invoiceId);
    }

    private void handleRecordPayment() {
        Invoice invoice = getSelectedInvoice();
        if (invoice == null) {
            JOptionPane.showMessageDialog(this, "Please select an invoice from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            PaymentMethod method = (PaymentMethod) methodCombo.getSelectedItem();
            paymentService.recordPayment(invoice, amount, method);
            amountField.setText("");
            loadSelectedMemberData();
            JOptionPane.showMessageDialog(this, "Payment recorded successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a valid number.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePrintReceipt() {
        Invoice invoice = getSelectedInvoice();
        if (invoice == null) {
            JOptionPane.showMessageDialog(this, "Please select an invoice from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String receipt = paymentService.buildReceiptText(invoice);
        JTextArea textArea = new JTextArea(receipt, 16, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}

