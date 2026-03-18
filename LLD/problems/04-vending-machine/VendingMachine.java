import java.util.HashMap;
import java.util.Map;

/**
 * Vending machine with State pattern. Concurrency: synchronized on this so one user at a time.
 */
public class VendingMachine {
    private final Map<String, ProductSlot> slots = new HashMap<>();
    private VendingMachineState state = VendingMachineState.IDLE;
    private String selectedSlotId;
    private int insertedCents;

    public void addSlot(ProductSlot slot) {
        slots.put(slot.getSlotId(), slot);
    }

    /**
     * Thread-safe: only one thread can run state machine at a time.
     */
    public synchronized boolean selectItem(String slotId) {
        if (state != VendingMachineState.IDLE) return false;
        ProductSlot slot = slots.get(slotId);
        if (slot == null || slot.isEmpty()) return false;
        selectedSlotId = slotId;
        state = VendingMachineState.SELECTING_ITEM;
        insertedCents = 0;
        return true;
    }

    public synchronized void insertCoin(int cents) {
        if (state != VendingMachineState.SELECTING_ITEM) return;
        insertedCents += cents;
    }

    /**
     * Returns true if dispensed, false if insufficient money or out of stock.
     */
    public synchronized boolean confirmAndDispense() {
        if (state != VendingMachineState.SELECTING_ITEM) return false;
        ProductSlot slot = slots.get(selectedSlotId);
        if (slot == null || slot.isEmpty()) return false;
        int price = slot.getProduct().getPriceCents();
        if (insertedCents < price) return false;
        state = VendingMachineState.DISPENSING;
        slot.decrement();
        int change = insertedCents - price;
        // In real machine: eject item, eject change
        insertedCents = 0;
        selectedSlotId = null;
        state = VendingMachineState.IDLE;
        return true;
    }

    /**
     * Cancel selection and return inserted money.
     */
    public synchronized int cancel() {
        if (state != VendingMachineState.SELECTING_ITEM) return 0;
        int refund = insertedCents;
        insertedCents = 0;
        selectedSlotId = null;
        state = VendingMachineState.IDLE;
        return refund;
    }

    public synchronized VendingMachineState getState() {
        return state;
    }
}
