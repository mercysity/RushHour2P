package hu.nye.bpi1116;

import hu.nye.bpi1116.model.*;
import hu.nye.bpi1116.persistence.BoardDao;
import hu.nye.bpi1116.strategy.RandomMachineStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void testValidHorizontalSlide() {
        Board board = Board.createDefaultBoard();
        assertTrue(board.isValidMove("A", 1));
        Board next = board.applyMove(new Move("A", 1));
        assertEquals('A', next.getGrid()[2][2]);
    }

    @Test
    void testCollisionPreventsSlide() {
        Board board = Board.createDefaultBoard();
        // Vehicle A is at row 2, cols 1-2. Obstacle X blocks column 4 on row 2.
        assertFalse(board.isValidMove("A", 3));
        assertThrows(IllegalArgumentException.class, () -> board.applyMove(new Move("A", 3)));
    }

    @Test
    void testOutOfBoundsPreventsSlide() {
        Board board = Board.createDefaultBoard();
        assertFalse(board.isValidMove("A", -5));
    }

    @Test
    void testHumanWinCondition() {
        Vehicle heroA = new Vehicle("A", VehicleType.HERO_HUMAN, Orientation.HORIZONTAL, 2, 2, 10);
        Board board = new Board(6, 12, 2, 3, List.of(heroA));
        assertTrue(board.hasHumanWon());
        assertFalse(board.hasMachineWon());
    }

    @Test
    void testMachineWinCondition() {
        Vehicle heroB = new Vehicle("B", VehicleType.HERO_MACHINE, Orientation.HORIZONTAL, 2, 3, 0);
        Board board = new Board(6, 12, 2, 3, List.of(heroB));
        assertTrue(board.hasMachineWon());
        assertFalse(board.hasHumanWon());
    }

    @Test
    void testRandomMachineChoosesValidMove() {
        Board board = Board.createDefaultBoard();
        RandomMachineStrategy ai = new RandomMachineStrategy();
        Move move = ai.chooseMove(board);
        assertTrue(board.isValidMove(move.vehicleId(), move.delta()));
    }

    @Test
    void testDatabaseSaveAndLoad() {
        BoardDao dao = new BoardDao("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        Board original = Board.createDefaultBoard();
        dao.saveBoard("test_map", original);

        Board loaded = dao.loadBoard("test_map");
        assertNotNull(loaded);
        assertEquals(original.getRows(), loaded.getRows());
        assertEquals(original.getCols(), loaded.getCols());
        assertEquals(original.getVehicles().size(), loaded.getVehicles().size());
    }
}