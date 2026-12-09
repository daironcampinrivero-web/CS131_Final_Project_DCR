package chessDisplay;

import java.util.ArrayList;
import java.util.Scanner;


abstract class ChessPiece {
    private final boolean white;
    private int row;
    private int column;

    public ChessPiece(boolean white, int row, int column) {
        this.white = white;
        this.row = row;
        this.column = column;
    }

    public boolean isWhite() {
        return white;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public void moveTo(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public abstract String getSymbol();
}

class King extends ChessPiece {
    public King(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2654" : "\u265A";
    }
}

class Queen extends ChessPiece {
    public Queen(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2655" : "\u265B";
    }
}

class Rook extends ChessPiece {
    public Rook(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2656" : "\u265C";
    }
}

class Bishop extends ChessPiece {
    public Bishop(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2657" : "\u265D";
    }
}

class Knight extends ChessPiece {
    public Knight(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2658" : "\u265E";
    }
}

class Pawn extends ChessPiece {
    public Pawn(boolean white, int row, int column) {
        super(white, row, column);
    }

    @Override
    public String getSymbol() {
        return isWhite() ? "\u2659" : "\u265F";
    }
}

class ChessBoard {
    // this list holds ChessPiece objects, including subclasses.
    private final ArrayList<ChessPiece> pieces = new ArrayList<>();

    public void addPiece(String type, boolean white, String square) {
        int[] position = parseSquare(square);

        if (findPieceAt(position[0], position[1]) != null) {
            throw new IllegalArgumentException("That square is already occupied.");
        }

        ChessPiece piece = createPiece(type, white, position[0], position[1]);
        pieces.add(piece);
    }
    public void clearBoard() {
        pieces.clear();
    }

    public void setupStandardPosition() {
        clearBoard();

        String[] backRank = {
            "ROOK", "KNIGHT", "BISHOP", "QUEEN",
            "KING", "BISHOP", "KNIGHT", "ROOK"
        };

        for (int column = 0; column < 8; column++) {
            String file = String.valueOf((char) ('A' + column));

            addPiece(backRank[column], true, file + "1");  
            addPiece("PAWN", true, file + "2");
            addPiece("PAWN", false, file + "7");           
            addPiece(backRank[column], false, file + "8"); 
        }
    }

    
    public void movePiece(String from, String to) {
        int[] source = parseSquare(from);
        int[] destination = parseSquare(to);

        ChessPiece piece = findPieceAt(source[0], source[1]);

        if (piece == null) {
            throw new IllegalArgumentException("There is no piece on " + from + ".");
        }

        if (findPieceAt(destination[0], destination[1]) != null) {
            throw new IllegalArgumentException("The destination square is occupied.");
        }

        piece.moveTo(destination[0], destination[1]);
    }

    public void removePiece(String square) {
        int[] position = parseSquare(square);
        ChessPiece piece = findPieceAt(position[0], position[1]);

        if (piece == null) {
            throw new IllegalArgumentException("There is no piece on " + square + ".");
        }

        pieces.remove(piece);
    }

    public void display() {
        System.out.println("\n  A B C D E F G H");

        for (int row = 7; row >= 0; row--) {
            System.out.print((row + 1) + " ");

            for (int column = 0; column < 8; column++) {
                ChessPiece piece = findPieceAt(row, column);

                // Polymorphism: each piece supplies its own Unicode symbol.
                System.out.print((piece == null ? "." : piece.getSymbol()) + " ");
            }

            System.out.println((row + 1));
        }

        System.out.println("  A B C D E F G H\n");
    }

    private ChessPiece findPieceAt(int row, int column) {
        for (ChessPiece piece : pieces) {
            if (piece.getRow() == row && piece.getColumn() == column) {
                return piece;
            }
        }

        return null;
    }

    private ChessPiece createPiece(String type, boolean white, int row, int column) {
        switch (type.trim().toUpperCase()) {
            case "KING":
                return new King(white, row, column);
            case "QUEEN":
                return new Queen(white, row, column);
            case "ROOK":
                return new Rook(white, row, column);
            case "BISHOP":
                return new Bishop(white, row, column);
            case "KNIGHT":
                return new Knight(white, row, column);
            case "PAWN":
                return new Pawn(white, row, column);
            default:
                throw new IllegalArgumentException("Unknown piece type.");
        }
    }

    // Converts a square  into row and column numbers.
    private int[] parseSquare(String square) {
        String coordinate = square.trim().toUpperCase();

        if (!coordinate.matches("[A-H][1-8]")) {
            throw new IllegalArgumentException(
                "Invalid square. Use a coordinate from A1 to H8."
            );
        }

        int column = coordinate.charAt(0) - 'A';
        int row = coordinate.charAt(1) - '1';

        return new int[] { row, column };
    }
}

public class Main {
    public static void main(String[] args) {
        ChessBoard board = new ChessBoard();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                System.out.println("Chessboard Editor");
                System.out.println("1. Display board");
                System.out.println("2. Add a piece");
                System.out.println("3. Move a piece");
                System.out.println("4. Remove a piece");
                System.out.println("5. Clear board");
                System.out.println("6. Set up standard starting position");
                System.out.println("0. Quit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            board.display();
                            break;

                        case "2":
                            System.out.print("Piece type (King, Queen, Rook, Bishop, Knight, Pawn): ");
                            String type = scanner.nextLine();

                            System.out.print("Color (W for white, B for black): ");
                            String color = scanner.nextLine().trim().toUpperCase();

                            if (!color.equals("W") && !color.equals("B")) {
                                throw new IllegalArgumentException("Color must be W or B.");
                            }

                            System.out.print("Square (for example, E2): ");
                            String addSquare = scanner.nextLine();

                            board.addPiece(type, color.equals("W"), addSquare);
                            System.out.println("Piece added.");
                            break;

                        case "3":
                            System.out.print("Move piece from: ");
                            String from = scanner.nextLine();

                            System.out.print("Move piece to: ");
                            String to = scanner.nextLine();

                            board.movePiece(from, to);
                            System.out.println("Piece moved.");
                            break;

                        case "4":
                            System.out.print("Remove piece from square: ");
                            String removeSquare = scanner.nextLine();

                            board.removePiece(removeSquare);
                            System.out.println("Piece removed.");
                            break;
                        case "5":
                            board.clearBoard();
                            System.out.println("Board cleared.");
                            board.display();
                            break;

                        case "6":
                            board.setupStandardPosition();
                            System.out.println("Standard starting position set up.");
                            board.display();
                            break;

                        case "0":
                            running = false;
                            System.out.println("Goodbye!");
                            break;

                        default:
                            System.out.println("Please choose one of the listed options.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }

                System.out.println();
            }
        }
    }
}
