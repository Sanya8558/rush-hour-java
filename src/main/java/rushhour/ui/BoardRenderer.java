package rushhour.ui;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.Vehicle;

import java.util.Arrays;

// A tábla állapotából konzolon megjeleníthető szöveget készít.
public class BoardRenderer {

    public String render(Board board) {
        char[][] cells = new char[board.rows()][board.columns()];

        // A pont az üres mezőt jelöli.
        for (char[] row : cells) {
            Arrays.fill(row, '.');
        }

        for (Vehicle vehicle : board.vehicles()) {
            for (int offset = 0; offset < vehicle.length(); offset++) {
                int row = vehicle.position().row();
                int column = vehicle.position().column();

                if (vehicle.orientation() == Orientation.HORIZONTAL) {
                    column += offset;
                } else {
                    row += offset;
                }

                cells[row][column] = vehicle.id();
            }
        }

        // A szélességek a nagyobb táblák felirataihoz is alkalmazkodnak.
        int rowWidth = String.valueOf(board.rows()).length();
        int cellWidth = Math.max(2, columnLabel(board.columns() - 1).length() + 1);
        String cellFormat = "%" + cellWidth + "s";
        StringBuilder text = new StringBuilder();

        // Az oszlopokat betűkkel, a sorokat egytől induló számokkal jelöljük.
        text.append(" ".repeat(rowWidth + 1));
        for (int column = 0; column < board.columns(); column++) {
            text.append(String.format(cellFormat, columnLabel(column)));
        }
        text.append(System.lineSeparator());

        for (int row = 0; row < board.rows(); row++) {
            text.append(String.format("%" + rowWidth + "d ", row + 1));

            for (int column = 0; column < board.columns(); column++) {
                text.append(String.format(cellFormat, cells[row][column]));
            }

            text.append(System.lineSeparator());
        }

        text.append(System.lineSeparator());
        text.append("Kijáratok:").append(System.lineSeparator());

        for (Exit exit : board.exits()) {
            text.append(exit.vehicleId()).append(": ");
            text.append(exitDescription(exit));
            text.append(System.lineSeparator());
        }

        return text.toString();
    }

    // Az oszlopnevek z után aa, ab és további betűkombinációkkal folytatódnak.
    private String columnLabel(int index) {
        StringBuilder label = new StringBuilder();
        int value = index + 1;

        while (value > 0) {
            value--;
            label.append((char) ('a' + value % 26));
            value /= 26;
        }

        return label.reverse().toString();
    }

    // A belső kijárati adatokat a játékos számára olvasható formára alakítjuk.
    private String exitDescription(Exit exit) {
        return switch (exit.side()) {
            case LEFT -> "bal oldal, " + (exit.index() + 1) + ". sor";
            case RIGHT -> "jobb oldal, " + (exit.index() + 1) + ". sor";
            case TOP -> "felső oldal, " + columnLabel(exit.index()) + " oszlop";
            case BOTTOM -> "alsó oldal, " + columnLabel(exit.index()) + " oszlop";
        };
    }
}