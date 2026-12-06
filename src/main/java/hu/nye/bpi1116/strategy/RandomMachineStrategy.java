package hu.nye.bpi1116.strategy;

import hu.nye.bpi1116.model.Board;
import hu.nye.bpi1116.model.Move;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

/**
 * Machine opponent strategy: generates all valid 1-turn moves and picks one uniformly at random.
 */
public class RandomMachineStrategy implements PlayerStrategy {
    private static final Logger logger = LoggerFactory.getLogger(RandomMachineStrategy.class);
    private final Random random = new Random();

    @Override
    public Move chooseMove(Board board) {
        List<Move> possibleMoves = board.getAllValidMoves();
        if (possibleMoves.isEmpty()) {
            throw new IllegalStateException("No valid moves available for Machine!");
        }
        Move chosen = possibleMoves.get(random.nextInt(possibleMoves.size()));
        logger.info("Machine evaluated {} possible moves and selected: {}", possibleMoves.size(), chosen);
        return chosen;
    }
}