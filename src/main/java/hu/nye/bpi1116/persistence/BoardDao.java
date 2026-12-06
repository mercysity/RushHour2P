package hu.nye.bpi1116.persistence;

import hu.nye.bpi1116.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for saving and loading edited Rush Hour boards via JDBC.
 */
public class BoardDao {
    private static final Logger logger = LoggerFactory.getLogger(BoardDao.class);
    private final String jdbcUrl;

    public BoardDao(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initSchema();
    }

    private void initSchema() {
        String createBoards = """
                CREATE TABLE IF NOT EXISTS boards (
                    board_name VARCHAR(50) PRIMARY KEY,
                    rows_count INT,
                    cols_count INT,
                    human_exit_row INT,
                    machine_exit_row INT
                );
                """;
        String createVehicles = """
                CREATE TABLE IF NOT EXISTS vehicles (
                    board_name VARCHAR(50),
                    vehicle_id VARCHAR(10),
                    vehicle_type VARCHAR(20),
                    orientation VARCHAR(15),
                    length INT,
                    row_idx INT,
                    col_idx INT,
                    PRIMARY KEY (board_name, vehicle_id),
                    FOREIGN KEY (board_name) REFERENCES boards(board_name) ON DELETE CASCADE
                );
                """;
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {
            stmt.execute(createBoards);
            stmt.execute(createVehicles);
        } catch (SQLException e) {
            logger.error("Failed to initialize database schema", e);
        }
    }

    /**
     * Saves a board configuration under a given name in the SQL database.
     */
    public void saveBoard(String boardName, Board board) {
        String upsertBoard = "MERGE INTO boards KEY(board_name) VALUES (?, ?, ?, ?, ?)";
        String deleteOldVehicles = "DELETE FROM vehicles WHERE board_name = ?";
        String insertVehicle = "INSERT INTO vehicles VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "")) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBoard = conn.prepareStatement(upsertBoard);
                 PreparedStatement psDel = conn.prepareStatement(deleteOldVehicles);
                 PreparedStatement psVeh = conn.prepareStatement(insertVehicle)) {

                psBoard.setString(1, boardName);
                psBoard.setInt(2, board.getRows());
                psBoard.setInt(3, board.getCols());
                psBoard.setInt(4, board.getHumanExitRow());
                psBoard.setInt(5, board.getMachineExitRow());
                psBoard.executeUpdate();

                psDel.setString(1, boardName);
                psDel.executeUpdate();

                for (Vehicle v : board.getVehicles()) {
                    psVeh.setString(1, boardName);
                    psVeh.setString(2, v.getId());
                    psVeh.setString(3, v.getType().name());
                    psVeh.setString(4, v.getOrientation().name());
                    psVeh.setInt(5, v.getLength());
                    psVeh.setInt(6, v.getRow());
                    psVeh.setInt(7, v.getCol());
                    psVeh.addBatch();
                }
                psVeh.executeBatch();
                conn.commit();
                logger.info("Board '{}' successfully saved to database.", boardName);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            logger.error("Error saving board '{}'", boardName, e);
        }
    }

    /**
     * Loads a board configuration by name from the SQL database.
     */
    public Board loadBoard(String boardName) {
        String selectBoard = "SELECT * FROM boards WHERE board_name = ?";
        String selectVehicles = "SELECT * FROM vehicles WHERE board_name = ?";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             PreparedStatement psBoard = conn.prepareStatement(selectBoard);
             PreparedStatement psVeh = conn.prepareStatement(selectVehicles)) {

            psBoard.setString(1, boardName);
            ResultSet rsBoard = psBoard.executeQuery();
            if (!rsBoard.next()) {
                return null;
            }

            int rows = rsBoard.getInt("rows_count");
            int cols = rsBoard.getInt("cols_count");
            int hExit = rsBoard.getInt("human_exit_row");
            int mExit = rsBoard.getInt("machine_exit_row");

            psVeh.setString(1, boardName);
            ResultSet rsVeh = psVeh.executeQuery();
            List<Vehicle> vehicles = new ArrayList<>();
            while (rsVeh.next()) {
                vehicles.add(new Vehicle(
                        rsVeh.getString("vehicle_id"),
                        VehicleType.valueOf(rsVeh.getString("vehicle_type")),
                        Orientation.valueOf(rsVeh.getString("orientation")),
                        rsVeh.getInt("length"),
                        rsVeh.getInt("row_idx"),
                        rsVeh.getInt("col_idx")
                ));
            }
            logger.info("Board '{}' loaded from database.", boardName);
            return new Board(rows, cols, hExit, mExit, vehicles);
        } catch (SQLException e) {
            logger.error("Error loading board '{}'", boardName, e);
            return null;
        }
    }
}