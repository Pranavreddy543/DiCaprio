import java.time.Instant;

public class Ticket {
    private final String ticketId;
    private final String vehicleId;
    private final String floorId;
    private final String slotId;
    private final Instant startTime;

    public Ticket(String ticketId, String vehicleId, String floorId, String slotId, Instant startTime) {
        this.ticketId = ticketId;
        this.vehicleId = vehicleId;
        this.floorId = floorId;
        this.slotId = slotId;
        this.startTime = startTime;
    }

    public String getTicketId() { return ticketId; }
    public String getVehicleId() { return vehicleId; }
    public String getFloorId() { return floorId; }
    public String getSlotId() { return slotId; }
    public Instant getStartTime() { return startTime; }
}
