package gym.model;

import gym.model.enums.EquipmentStatus;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A gym machine. It owns its maintenance records (composition). */
public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;
    private int equipmentId;
    private String name;
    private String brand;
    private LocalDate purchaseDate;
    private EquipmentStatus condition;
    private List<MaintenanceRecord> records;

    public Equipment(int equipmentId, String name, String brand, LocalDate purchaseDate) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.brand = brand;
        this.purchaseDate = purchaseDate;
        this.condition = EquipmentStatus.WORKING;
        this.records = new ArrayList<>();
    }

    /** WORKING -> UNDER_MAINTENANCE */
    public void logMaintenance(int recordId, String issue) {
        if (condition != EquipmentStatus.WORKING) {
            throw new IllegalStateException("Only working equipment can be sent to maintenance.");
        }
        records.add(new MaintenanceRecord(recordId, issue));
        condition = EquipmentStatus.UNDER_MAINTENANCE;
    }

    /** UNDER_MAINTENANCE -> WORKING */
    public void finishMaintenance(double cost) {
        if (condition != EquipmentStatus.UNDER_MAINTENANCE) {
            throw new IllegalStateException("This equipment is not under maintenance.");
        }
        MaintenanceRecord last = records.get(records.size() - 1);
        last.finish(cost);
        condition = EquipmentStatus.WORKING;
    }

    /** WORKING or UNDER_MAINTENANCE -> RETIRED */
    public void retire() {
        if (condition == EquipmentStatus.RETIRED) {
            throw new IllegalStateException("This equipment is already retired.");
        }
        condition = EquipmentStatus.RETIRED;
    }

    public int getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public EquipmentStatus getCondition() { return condition; }
    public List<MaintenanceRecord> getRecords() { return Collections.unmodifiableList(records); }
}
