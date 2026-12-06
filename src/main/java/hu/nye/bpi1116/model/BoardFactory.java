package hu.nye.bpi1116.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory class responsible for instantiating Board objects from files or defaults.
 */
public class BoardFactory {

    /**
     * Loads a board from a CSV/text file, or returns the default board if the file does not exist.
     */
    public static Board loadFromFileOrDefault(String filePath) {
        if (filePath == null || filePath.isBlank() || !Files.exists(Path.of(filePath))) {
            return Board.createDefaultBoard();
        }
        try {
            List<String> lines = Files.readAllLines(Path.of(filePath));
            String[] header = lines.get(0).split(",");
            int rows = Integer.parseInt(header[0].trim());
            int cols = Integer.parseInt(header[1].trim());
            int hExit = Integer.parseInt(header[2].trim());
            int mExit = Integer.parseInt(header[3].trim());

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i).isBlank()) continue;
                String[] parts = lines.get(i).split(",");
                vehicles.add(new Vehicle(
                        parts[0].trim(),
                        VehicleType.valueOf(parts[1].trim()),
                        Orientation.valueOf(parts[2].trim()),
                        Integer.parseInt(parts[3].trim()),
                        Integer.parseInt(parts[4].trim()),
                        Integer.parseInt(parts[5].trim())
                ));
            }
            return new Board(rows, cols, hExit, mExit, vehicles);
        } catch (IOException | RuntimeException e) {
            return Board.createDefaultBoard();
        }
    }
}