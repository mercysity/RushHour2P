package hu.nye.bpi1116.model;

/**
 * Represents a single sliding action on the board.
 */
public record Move(String vehicleId, int delta) {
    @Override
    public String toString() {
        return vehicleId + (delta > 0 ? " +" + delta : " " + delta);
    }
}