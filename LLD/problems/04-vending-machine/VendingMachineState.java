/**
 * State pattern: each state defines allowed actions.
 */
public enum VendingMachineState {
    IDLE,           // ready for selection
    SELECTING_ITEM, // item selected, waiting for money
    DISPENSING      // dispensing item and change
}
