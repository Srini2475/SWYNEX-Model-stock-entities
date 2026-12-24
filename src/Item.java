import java.util.Objects;

/**
 * Represents a warehouse stock item.
 * The SKU is set once in the constructor and cannot be changed later.
 */
public final class Item {
    private final String sku;

    public Item(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU must not be blank");
        }
        this.sku = sku.trim();
    }

    public String getSku() {
        return sku;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Item)) {
            return false;
        }
        Item item = (Item) other;
        return sku.equals(item.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "Item{sku='" + sku + "'}";
    }
}
