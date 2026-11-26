package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Exit;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Side;
import rushhour.model.Vehicle;

import java.util.List;

// Létrehozza a játék beégetett kezdőpályáját.
public class DefaultBoardFactory {

    public Board create() {
        // A és B a céljárművek, C és D mozgatható akadályok.
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', Orientation.HORIZONTAL, 2, new Position(2, 1)),
                new Vehicle('B', Orientation.HORIZONTAL, 2, new Position(3, 9)),
                new Vehicle('C', Orientation.VERTICAL, 3, new Position(1, 5)),
                new Vehicle('D', Orientation.VERTICAL, 2, new Position(3, 7))
        );

        // A jobbra, B balra hagyhatja el a táblát a saját sorában.
        List<Exit> exits = List.of(
                new Exit('A', Side.RIGHT, 2),
                new Exit('B', Side.LEFT, 3)
        );

        return new Board(6, 12, vehicles, exits);
    }
}