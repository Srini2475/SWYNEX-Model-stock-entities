# Class diagram

```mermaid
classDiagram
    class StockMovement {
        -String movementId
        -Item item
        -Direction direction
        -int quantity
        -String warehouse
        +StockMovement(String, Item, Direction, int, String)
        +getMovementId() String
        +getItem() Item
        +getDirection() Direction
        +getQuantity() int
        +getWarehouse() String
        +toCsvRow() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    class Direction {
        <<enumeration>>
        IN
        OUT
        +fromText(String)$ Direction
    }

    class Item {
        -String sku
        +Item(String)
        +getSku() String
        +equals(Object) boolean
        +hashCode() int
        +toString() String
    }

    StockMovement --> Item : references
    StockMovement --> Direction : has
```

Both `StockMovement` and `Item` are `final` classes with `private final` fields assigned only in their constructors and no setters, keeping `movementId` and `sku` immutable after construction.
