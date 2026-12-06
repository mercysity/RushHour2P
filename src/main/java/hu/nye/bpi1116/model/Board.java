package hu.nye.bpi1116.model;

import java.util.*;

/**
 * Represents the NxM Rush Hour board and encapsulates all movement and win-condition rules.
 */
public class Board {
    private final int rows;
    private final int cols;
    private final int humanExitRow;
    private final int machineExitRow;
    private final Map<String, Vehicle> vehicles;

    /**
     * Creates a new board state.
     *
     * @param rows           Total rows (N)
     * @param cols           Total columns (M)
     * @param humanExitRow   Row index where Human's Hero Car exits on the right edge
     * @param machineExitRow Row index where Machine's Hero Car exits on the left edge
     * @param vehicleList    List of vehicles currently on the board
     */
    public Board(int rows, int cols, int humanExitRow, int machineExitRow, List<Vehicle> vehicleList) {
        this.rows = rows;
        this.cols = cols;
        this.humanExitRow = humanExitRow;
        this.machineExitRow = machineExitRow;
        this.vehicles = new LinkedHashMap<>();
        for (Vehicle v : vehicleList) {
            this.vehicles.put(v.getId(), v);
        }
    }

    /**
     * Generates a 2D character grid representation of the current board.
     *
     * @return 2D char array where '.' denotes an empty cell
     */
    public char[][] getGrid() {
        char[][] grid = new char[rows][cols];
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }
        for (Vehicle v : vehicles.values()) {
            for (int i = 0; i < v.getLength(); i++) {
                int r = v.getOrientation() == Orientation.VERTICAL ? v.getRow() + i : v.getRow();
                int c = v.getOrientation() == Orientation.HORIZONTAL ? v.getCol() + i : v.getCol();
                if (r >= 0 && r < rows && c >= 0 && c < cols) {
                    grid[r][c] = v.getId().charAt(0);
                }
            }
        }
        return grid;
    }

    /**
     * Checks if sliding a vehicle by delta is valid (within bounds and no collisions).
     *
     * @param vehicleId ID of the vehicle to move
     * @param delta     Number of steps (negative = up/left, positive = down/right)
     * @return true if the move is legal
     */
    public boolean isValidMove(String vehicleId, int delta) {
        if (delta == 0 || !vehicles.containsKey(vehicleId)) {
            return false;
        }
        Vehicle v = vehicles.get(vehicleId);
        char[][] grid = getGrid();
        char idChar = v.getId().charAt(0);

        int step = delta > 0 ? 1 : -1;
        int steps = Math.abs(delta);

        for (int s = 1; s <= steps; s++) {
            Vehicle shifted = v.slide(s * step);
            for (int i = 0; i < shifted.getLength(); i++) {
                int r = shifted.getOrientation() == Orientation.VERTICAL ? shifted.getRow() + i : shifted.getRow();
                int c = shifted.getOrientation() == Orientation.HORIZONTAL ? shifted.getCol() + i : shifted.getCol();

                if (r < 0 || r >= rows || c < 0 || c >= cols) {
                    return false;
                }
                if (grid[r][c] != '.' && grid[r][c] != idChar) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Applies a valid move and returns the resulting new Board state.
     *
     * @param move The move to execute
     * @return A new Board instance reflecting the move
     * @throws IllegalArgumentException if the move is invalid
     */
    public Board applyMove(Move move) {
        if (!isValidMove(move.vehicleId(), move.delta())) {
            throw new IllegalArgumentException("Invalid move: " + move);
        }
        List<Vehicle> updated = new ArrayList<>();
        for (Vehicle v : vehicles.values()) {
            if (v.getId().equals(move.vehicleId())) {
                updated.add(v.slide(move.delta()));
            } else {
                updated.add(v);
            }
        }
        return new Board(rows, cols, humanExitRow, machineExitRow, updated);
    }

    /**
     * Generates all valid moves reachable in a single turn.
     *
     * @return List of all legal moves
     */
    public List<Move> getAllValidMoves() {
        List<Move> validMoves = new ArrayList<>();
        int maxDist = Math.max(rows, cols);
        for (Vehicle v : vehicles.values()) {
            for (int d = -maxDist; d <= maxDist; d++) {
                if (d != 0 && isValidMove(v.getId(), d)) {
                    validMoves.add(new Move(v.getId(), d));
                }
            }
        }
        return validMoves;
    }

    /**
     * Checks if the Human player has reached the right-side exit.
     */
    public boolean hasHumanWon() {
        return vehicles.values().stream()
                .filter(v -> v.getType() == VehicleType.HERO_HUMAN)
                .anyMatch(v -> v.getRow() == humanExitRow && (v.getCol() + v.getLength() == cols));
    }

    /**
     * Checks if the Machine player has reached the left-side exit.
     */
    public boolean hasMachineWon() {
        return vehicles.values().stream()
                .filter(v -> v.getType() == VehicleType.HERO_MACHINE)
                .anyMatch(v -> v.getRow() == machineExitRow && v.getCol() == 0);
    }

    /**
     * Creates a default 6x12 board configuration if no file/DB board is loaded.
     */
    public static Board createDefaultBoard() {
        List<Vehicle> defaults = List.of(
                new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, 2, 1),
                new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, 3, 9),
                new Vehicle("X", VehicleType.OBSTACLE, Orientation.VERTICAL, 3, 1, 4),
                new Vehicle("Y", VehicleType.OBSTACLE, Orientation.VERTICAL, 2, 2, 7),
                new Vehicle("Z", VehicleType.OBSTACLE, Orientation.HORIZONTAL, 3, 4, 2)
        );
        return new Board(6, 12, 2, 3, defaults);
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getHumanExitRow() { return humanExitRow; }
    public int getMachineExitRow() { return machineExitRow; }
    public Collection<Vehicle> getVehicles() { return Collections.unmodifiableCollection(vehicles.values()); }
}