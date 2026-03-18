public class Vehicle {
    private final String vehicleId;
    private final SlotType type;

    public Vehicle(String vehicleId, SlotType type) {
        this.vehicleId = vehicleId;
        this.type = type;
    }

    public String getVehicleId() { return vehicleId; }
    public SlotType getType() { return type; }
}
