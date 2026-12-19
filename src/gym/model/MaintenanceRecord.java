package gym.model;

import gym.model.enums.MaintenanceStatus;

import java.io.Serializable;
import java.time.LocalDate;

/** One problem that was reported for a piece of equipment. */
public class MaintenanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private int recordId;
    private String issueDescription;
    private LocalDate maintenanceDate;
    private double cost;
    private MaintenanceStatus status;

    public MaintenanceRecord(int recordId, String issueDescription) {
        this.recordId = recordId;
        this.issueDescription = issueDescription;
        this.maintenanceDate = LocalDate.now();
        this.cost = 0;
        this.status = MaintenanceStatus.OPEN;
    }

    /** The repair is finished, so now we know its cost. */
    public void finish(double cost) {
        this.cost = cost;
        this.status = MaintenanceStatus.DONE;
    }

    public int getRecordId() { return recordId; }
    public String getIssueDescription() { return issueDescription; }
    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public double getCost() { return cost; }
    public MaintenanceStatus getStatus() { return status; }
}
