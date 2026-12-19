package gym.ui.admin;

import gym.model.Equipment;
import gym.model.MaintenanceRecord;
import gym.service.EquipmentService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Admin screen: the equipment table on top, and the maintenance records of the selected row below. */
public class EquipmentPanel extends JPanel {
    private final EquipmentService service = new EquipmentService();
    private final DefaultTableModel equipmentModel =
            Forms.readOnlyModel("ID", "Name", "Brand", "Purchase date", "Condition");
    private final DefaultTableModel recordModel =
            Forms.readOnlyModel("Record ID", "Problem", "Date", "Cost", "Status");
    private final JTable equipmentTable = new JTable(equipmentModel);

    public EquipmentPanel() {
        setLayout(new BorderLayout(5, 5));
        equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        equipmentTable.getSelectionModel().addListSelectionListener(e -> showRecords());

        JScrollPane topTable = new JScrollPane(equipmentTable);
        topTable.setBorder(BorderFactory.createTitledBorder("Equipment"));
        JScrollPane bottomTable = new JScrollPane(new JTable(recordModel));
        bottomTable.setBorder(BorderFactory.createTitledBorder("Maintenance records of the selected equipment"));

        JPanel tables = new JPanel(new GridLayout(2, 1, 5, 5));
        tables.add(topTable);
        tables.add(bottomTable);

        JButton addButton = new JButton("Add Equipment");
        JButton reportButton = new JButton("Report Problem");
        JButton finishButton = new JButton("Finish Repair");
        JButton retireButton = new JButton("Retire");
        addButton.addActionListener(e -> addEquipment());
        reportButton.addActionListener(e -> reportProblem());
        finishButton.addActionListener(e -> finishRepair());
        retireButton.addActionListener(e -> retire());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addButton);
        buttons.add(reportButton);
        buttons.add(finishButton);
        buttons.add(retireButton);

        add(tables, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    /** Fills the equipment table again and keeps the same row selected. */
    private void refresh() {
        int row = equipmentTable.getSelectedRow();
        equipmentModel.setRowCount(0);
        for (Equipment e : service.getAll()) {
            equipmentModel.addRow(new Object[]{e.getEquipmentId(), e.getName(), e.getBrand(),
                    e.getPurchaseDate(), e.getCondition()});
        }
        if (row >= 0) {
            equipmentTable.setRowSelectionInterval(row, row);
        }
    }

    private void showRecords() {
        recordModel.setRowCount(0);
        int row = equipmentTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        Equipment equipment = service.getAll().get(row);
        for (MaintenanceRecord r : equipment.getRecords()) {
            recordModel.addRow(new Object[]{r.getRecordId(), r.getIssueDescription(),
                    r.getMaintenanceDate(), r.getCost(), r.getStatus()});
        }
    }

    /** Returns the selected equipment, or null (with a message) if no row is selected. */
    private Equipment selected() {
        int row = equipmentTable.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select equipment first.");
            return null;
        }
        return service.getAll().get(row);
    }

    private void addEquipment() {
        JTextField name = new JTextField(20);
        JTextField brand = new JTextField(20);
        JTextField date = new JTextField(20);
        JPanel form = Forms.grid("Name:", name, "Brand:", brand, "Purchase date (yyyy-MM-dd):", date);

        Forms.showForm(this, "Add Equipment", form,
                () -> service.add(name.getText(), brand.getText(), date.getText()));
        refresh();
    }

    private void reportProblem() {
        Equipment equipment = selected();
        if (equipment == null) {
            return;
        }
        JTextField problem = new JTextField(20);
        JPanel form = Forms.grid("Problem:", problem);

        Forms.showForm(this, "Report Problem", form,
                () -> service.logMaintenance(equipment, problem.getText()));
        refresh();
    }

    private void finishRepair() {
        Equipment equipment = selected();
        if (equipment == null) {
            return;
        }
        JTextField cost = new JTextField(20);
        JPanel form = Forms.grid("Repair cost:", cost);

        Forms.showForm(this, "Finish Repair", form,
                () -> service.finishMaintenance(equipment, cost.getText()));
        refresh();
    }

    private void retire() {
        Equipment equipment = selected();
        if (equipment == null) {
            return;
        }
        if (Forms.confirm(this, "Retire " + equipment.getName() + "? This cannot be undone.")) {
            Forms.run(this, () -> service.retire(equipment));
            refresh();
        }
    }
}
