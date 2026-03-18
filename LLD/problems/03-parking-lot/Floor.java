import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Floor {
    private final String floorId;
    private final List<Slot> slots = new CopyOnWriteArrayList<>();

    public Floor(String floorId) {
        this.floorId = floorId;
    }

    public String getFloorId() { return floorId; }
    public List<Slot> getSlots() { return slots; }

    public void addSlot(Slot slot) {
        slots.add(slot);
    }
}
