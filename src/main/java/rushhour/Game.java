package rushhour;

import rushhour.logic.BoardValidator;
import rushhour.logic.DefaultBoardFactory;
import rushhour.model.Board;
import rushhour.ui.BoardRenderer;

// Elindítja a játékot; jelenleg az ellenőrzött kezdőpályát jeleníti meg.
public class Game {

    public void start() {
        System.out.println("Üdvözöllek a Rush Hour játékban!");

        // A megjelenítés előtt ellenőrizzük a létrehozott kezdőpályát.
        Board board = new DefaultBoardFactory().create();
        new BoardValidator().validate(board);

        System.out.println(new BoardRenderer().render(board));
        System.out.println("A = ember, B = gép, a többi betű = mozgatható akadály.");
        System.out.println("A parancsok kezelése még fejlesztés alatt áll.");
    }
}