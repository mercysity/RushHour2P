package hu.nye.bpi1116.ui;

import hu.nye.bpi1116.model.*;
import hu.nye.bpi1116.persistence.BoardDao;
import hu.nye.bpi1116.strategy.PlayerStrategy;
import hu.nye.bpi1116.strategy.RandomMachineStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BoardDao boardDao = new BoardDao("jdbc:h2:./rushhour_db");
        Board board = BoardFactory.loadFromFileOrDefault(args.length > 0 ? args[0] : "");

        while (true) {
            System.out.println("\n=== TWO-PLAYER RUSH HOUR ===");
            System.out.println("1. Play Game (Human vs Random AI)");
            System.out.println("2. Board Editor (Add/Remove Vehicles & Save to DB)");
            System.out.println("3. Load Board from DB");
            System.out.println("4. Exit");
            System.out.print("Choose option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> playGame(board, scanner);
                case "2" -> board = editBoard(board, boardDao, scanner);
                case "3" -> {
                    System.out.print("Enter saved board name: ");
                    Board loaded = boardDao.loadBoard(scanner.nextLine().trim());
                    if (loaded != null) {
                        board = loaded;
                        System.out.println("Board loaded successfully!");
                    } else {
                        System.out.println("Board not found.");
                    }
                }
                case "4" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void playGame(Board board, Scanner scanner) {
        PlayerStrategy machineAI = new RandomMachineStrategy();
        logger.info("Starting new game session.");

        while (true) {
            printBoard(board);
            if (board.hasHumanWon()) {
                System.out.println("HUMAN WINS! Hero Car A reached the right exit.");
                logger.info("Game ended: Human won.");
                break;
            }
            if (board.hasMachineWon()) {
                System.out.println("MACHINE WINS! Hero Car B reached the left exit.");
                logger.info("Game ended: Machine won.");
                break;
            }

            System.out.print("Your move (e.g., 'A 2' or 'X -1', or 'quit'): ");
            String input = scanner.nextLine().trim();
            if ("quit".equalsIgnoreCase(input)) break;

            try {
                String[] parts = input.split("\\s+");
                Move humanMove = new Move(parts[0].toUpperCase(), Integer.parseInt(parts[1]));
                board = board.applyMove(humanMove);
                logger.info("Human executed move: {}", humanMove);
            } catch (Exception e) {
                System.out.println("Illegal move! Try again.");
                continue;
            }

            if (board.hasHumanWon()) {
                printBoard(board);
                System.out.println("HUMAN WINS!");
                logger.info("Game ended: Human won.");
                break;
            }

            Move aiMove = machineAI.chooseMove(board);
            System.out.println("Machine plays: " + aiMove);
            board = board.applyMove(aiMove);
        }
    }

    private static Board editBoard(Board currentBoard, BoardDao dao, Scanner scanner) {
        List<Vehicle> editableList = new ArrayList<>(currentBoard.getVehicles());
        while (true) {
            Board tempBoard = new Board(currentBoard.getRows(), currentBoard.getCols(),
                    currentBoard.getHumanExitRow(), currentBoard.getMachineExitRow(), editableList);
            printBoard(tempBoard);
            System.out.println("Editor: [A]dd obstacle, [R]emove vehicle, [S]ave to DB, [D]one");
            String cmd = scanner.nextLine().trim().toUpperCase();

            if ("A".equals(cmd)) {
                System.out.print("Enter ID, Orientation (H/V), Length, Row (1-based), Col (a-l): ");
                try {
                    String[] p = scanner.nextLine().trim().split("\\s+");
                    String id = p[0].toUpperCase();
                    Orientation ori = "H".equalsIgnoreCase(p[1]) ? Orientation.HORIZONTAL : Orientation.VERTICAL;
                    int len = Integer.parseInt(p[2]);
                    int r = Integer.parseInt(p[3]) - 1;
                    int c = p[4].toLowerCase().charAt(0) - 'a';
                    editableList.add(new Vehicle(id, VehicleType.OBSTACLE, ori, len, r, c));
                } catch (Exception e) {
                    System.out.println("Invalid format.");
                }
            } else if ("R".equals(cmd)) {
                System.out.print("Enter Vehicle ID to remove: ");
                String id = scanner.nextLine().trim().toUpperCase();
                editableList.removeIf(v -> v.getId().equals(id) && v.getType() == VehicleType.OBSTACLE);
            } else if ("S".equals(cmd)) {
                System.out.print("Enter board name to save in SQL DB: ");
                dao.saveBoard(scanner.nextLine().trim(), tempBoard);
            } else if ("D".equals(cmd)) {
                return tempBoard;
            }
        }
    }

    private static void printBoard(Board board) {
        char[][] grid = board.getGrid();
        System.out.print("   ");
        for (int c = 0; c < board.getCols(); c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < board.getRows(); r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < board.getCols(); c++) {
                System.out.print(grid[r][c] + " ");
            }
            if (r == board.getHumanExitRow()) System.out.print("-> [HUMAN EXIT]");
            if (r == board.getMachineExitRow()) System.out.print("<- [MACHINE EXIT]");
            System.out.println();
        }
    }
}