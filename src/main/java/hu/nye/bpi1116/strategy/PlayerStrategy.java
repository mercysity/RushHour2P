package hu.nye.bpi1116.strategy;

import hu.nye.bpi1116.model.Board;
import hu.nye.bpi1116.model.Move;

/**
 * Strategy interface for selecting a move given the current board state.
 */
public interface PlayerStrategy {
    Move chooseMove(Board board);
}