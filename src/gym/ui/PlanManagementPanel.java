package gym.ui.admin;

import gym.model.MembershipPlan;
import gym.service.PaymentService;
import gym.service.SubscriptionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PlanManagementPanel extends JPanel {
    private SubscriptionService subscriptionService;
    private DefaultTableModel tableModel;
    private JTable plansTable;

    private JTextField nameField;
    private JTextField monthsField;
    private JTextField priceField;
    private int selectedPlanId = -1;

    public PlanManagementPanel() {
        PaymentService paymentService = new PaymentService();
        this.subscriptionService = new SubscriptionService(paymentService);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = {"ID", "Name", "Months", "Price"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        plansTable = new JTable(tableModel);
        plansTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        plansTable.getSelectionModel().addListSelectionListener(e -> fillFormFromSelectedRow());

        JScrollPane scrollPane = new JScrollPane(plansTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Membership Plans"));
        add(scrollPane, BorderLayout.CENTER);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Edit Plan"));

        formPanel.add(new JLabel("Plan Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Duration (Months):"));
        monthsField = new JTextField();
        formPanel.add(monthsField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        formPanel.add(priceField);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Plan");
        JButton updateButton = new JButton("Update Plan");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> addPlan());
        updateButton.addActionListener(e -> updatePlan());
        clearButton.addActionListener(e -> clearForm());

        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(clearButton);

        formPanel.add(new JLabel(""));
        formPanel.add(buttonsPanel);

        add(formPanel, BorderLayout.SOUTH);

        loadPlansTable();
    }

    private void loadPlansTable() {
        tableModel.setRowCount(0);
        List<MembershipPlan> plans = subscriptionService.getAllPlans();
        for (int i = 0; i < plans.size(); i++) {
            MembershipPlan p = plans.get(i);
            Object[] row = {p.getPlanId(), p.getName(), p.getDurationMonths(), p.getPrice()};
            tableModel.addRow(row);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = plansTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedPlanId = (int) tableModel.getValueAt(row, 0);
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        monthsField.setText(tableModel.getValueAt(row, 2).toString());
        priceField.setText(tableModel.getValueAt(row, 3).toString());
    }

    private void addPlan() {
        try {
            String name = nameField.getText();
            int months = Integer.parseInt(monthsField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            subscriptionService.createPlan(name, months, price);
            loadPlansTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Plan added successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Months and Price must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePlan() {
        if (selectedPlanId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a plan from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String name = nameField.getText();
            int months = Integer.parseInt(monthsField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());

            subscriptionService.updatePlan(selectedPlanId, name, months, price);
            loadPlansTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Plan updated successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Months and Price must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedPlanId = -1;
        nameField.setText("");
        monthsField.setText("");
        priceField.setText("");
        plansTable.clearSelection();
    }
}
