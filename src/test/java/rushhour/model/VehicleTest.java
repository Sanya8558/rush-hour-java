package rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

// A jármű minimális hosszára vonatkozó szabályt ellenőrzi.
class VehicleTest {

    @Test
    void rejectsSingleCellVehicle() {
        // Egyetlen mezőt elfoglaló jármű nem hozható létre.
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(
                        'C', Orientation.HORIZONTAL, 1, new Position(0, 0)));
    }

    @Test
    void acceptsTwoCellVehicle() {
        // A kétmezős jármű már megfelel a minimális hossz követelményének.
        assertDoesNotThrow(
                () -> new Vehicle(
                        'C', Orientation.HORIZONTAL, 2, new Position(0, 0)));
    }
}