public class ProductSlot {
    private final String slotId;
    private final Product product;
    private int quantity;

    public ProductSlot(String slotId, Product product, int quantity) {
        this.slotId = slotId;
        this.product = product;
        this.quantity = quantity;
    }

    public String getSlotId() { return slotId; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public boolean isEmpty() { return quantity <= 0; }
    public void decrement() { if (quantity > 0) quantity--; }
}
