package hu.nye.bpi1116.model;

/**
 * Represents a 1-dimensional vehicle on the NxM Rush Hour grid.
 */
public class Vehicle {
    private final String id;
    private final VehicleType type;
    private final Orientation orientation;
    private final int length;
    private final int row;
    private final int col;

    /**
     * Constructs a new Vehicle.
     *
     * @param id          Unique identifier (e.g., "A", "B", "X")
     * @param type        Role of the vehicle
     * @param orientation Fixed axis (HORIZONTAL or VERTICAL)
     * @param length      Number of occupied cells (typically 2 or 3)
     * @param row         Starting row index (0-based)
     * @param col         Starting column index (0-based)
     */
    public Vehicle(String id, VehicleType type, Orientation orientation, int length, int row, int col) {
        this.id = id;
        this.type = type;
        this.orientation = orientation;
        this.length = length;
        this.row = row;
        this.col = col;
    }

    /**
     * Returns a new Vehicle instance shifted by the specified delta along its axis.
     *
     * @param delta Positive or negative steps to slide
     * @return A new Vehicle at the updated coordinates
     */
    public Vehicle slide(int delta) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Vehicle(id, type, orientation, length, row, col + delta);
        } else {
            return new Vehicle(id, type, orientation, length, row + delta, col);
        }
    }

    public String getId() { return id; }
    public VehicleType getType() { return type; }
    public Orientation getOrientation() { return orientation; }
    public int getLength() { return length; }
    public int getRow() { return row; }
    public int getCol() { return col; }
}