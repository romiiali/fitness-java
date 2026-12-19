package gym.service;

import gym.data.DataStore;
import gym.model.Equipment;
import gym.util.Validator;

import java.time.LocalDate;
import java.util.List;

/** The rules for equipment and its maintenance. */
public class EquipmentService {
    private final DataStore store = DataStore.getInstance();

    public List<Equipment> getAll() {
        return store.getEquipment();
    }

    public Equipment add(String name, String brand, String purchaseDate) {
        String validName = Validator.required(name, "Name");
        String validBrand = Validator.required(brand, "Brand");
        LocalDate validDate = Validator.pastDate(purchaseDate, "Purchase date");

        Equipment equipment = new Equipment(store.nextId(), validName, validBrand, validDate);
        store.getEquipment().add(equipment);
        store.save();
        return equipment;
    }

    public void logMaintenance(Equipment equipment, String issue) {
        String validIssue = Validator.required(issue, "Problem");
        equipment.logMaintenance(store.nextId(), validIssue);
        store.save();
    }

    public void finishMaintenance(Equipment equipment, String cost) {
        double validCost = Validator.nonNegativeDouble(cost, "Cost");
        equipment.finishMaintenance(validCost);
        store.save();
    }

    public void retire(Equipment equipment) {
        equipment.retire();
        store.save();
    }
}
