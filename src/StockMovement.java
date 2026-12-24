import java.util.Objects;

/**
 * Represents a single stock movement into or out of a warehouse.
 * All fields are immutable after construction, including movementId.
 */
public final class StockMovement {
    private final String movementId;
    private final Item item;
    private final Direction direction;
    private final int quantity;
    private final String warehouse;

    public StockMovement(
        String movementId,
        Item item,
        Direction direction,
        int quantity,
        String warehouse
    ) {
        if (movementId == null || movementId.trim().isEmpty()) {
            throw new IllegalArgumentException("Movement ID must not be blank");
        }
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction must not be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (warehouse == null || warehouse.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse must not be blank");
        }

        this.movementId = movementId.trim();
        this.item = item;
        this.direction = direction;
        this.quantity = quantity;
        this.warehouse = warehouse.trim();
    }

    public String getMovementId() {
        return movementId;
    }

    public Item getItem() {
        return item;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public String toCsvRow() {
        return movementId
            + "," + item.getSku()
            + "," + direction.name().toLowerCase()
            + "," + quantity
            + "," + warehouse;
    }

    // Identity is based on movementId because each movement has a unique immutable ID.
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StockMovement)) {
            return false;
        }
        StockMovement movement = (StockMovement) other;
        return movementId.equals(movement.movementId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(movementId);
    }

    @Override
    public String toString() {
        return "StockMovement{"
            + "movementId='" + movementId + "'"
            + ", item=" + item
            + ", direction=" + direction
            + ", quantity=" + quantity
            + ", warehouse='" + warehouse + "'"
            + "}";
    }
}
