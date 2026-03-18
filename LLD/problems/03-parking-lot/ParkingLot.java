import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Parking lot facade. Concurrency: per-slot locking via Slot.tryParkNonBlocking / tryUnpark.
 * No global lock; multiple vehicles can park/unpark different slots concurrently.
 */
public class ParkingLot {
    private final List<Floor> floors;
    private final ConcurrentHashMap<String, Ticket> ticketsByVehicle = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Slot> slotById = new ConcurrentHashMap<>();
    private final AtomicLong ticketIdGen = new AtomicLong(0);

    public ParkingLot(List<Floor> floors) {
        this.floors = floors;
        for (Floor f : floors) {
            for (Slot s : f.getSlots()) {
                slotById.put(s.getSlotId(), s);
            }
        }
    }

    /**
     * Park vehicle in first available slot of matching type. Thread-safe.
     */
    public Ticket park(Vehicle vehicle) {
        SlotType type = vehicle.getType();
        for (Floor floor : floors) {
            for (Slot slot : floor.getSlots()) {
                if (slot.getType() != type) continue;
                if (slot.tryParkNonBlocking(vehicle.getVehicleId())) {
                    Ticket ticket = new Ticket(
                        "T" + ticketIdGen.incrementAndGet(),
                        vehicle.getVehicleId(),
                        floor.getFloorId(),
                        slot.getSlotId(),
                        Instant.now());
                    ticketsByVehicle.put(vehicle.getVehicleId(), ticket);
                    return ticket;
                }
            }
        }
        return null; // no slot available
    }

    /**
     * Unpark by vehicle id. Thread-safe.
     */
    public boolean unpark(String vehicleId) {
        Ticket ticket = ticketsByVehicle.remove(vehicleId);
        if (ticket == null) return false;
        Slot slot = slotById.get(ticket.getSlotId());
        if (slot == null) return false;
        return slot.tryUnpark();
    }

    public Ticket getTicket(String vehicleId) {
        return ticketsByVehicle.get(vehicleId);
    }
}
