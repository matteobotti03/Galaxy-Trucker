package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Meteor;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShipboardTest {
    Shipboard shipboard;
    DoubleEngine doubleEngine1;
    DoubleEngine doubleEngine2;
    DoubleEngine doubleEngine3;
    DoubleCannon doubleCannon1;
    DoubleCannon doubleCannon2;
    DoubleCannon doubleCannon3;
    Piece piece1;
    Piece pieceNoConnectors1;
    Piece pieceNoConnectors2;
    Piece pieceNoConnectors3;
    Cabins cabin1;
    Cabins cabin2;
    Cabins cabin3;
    Engine engine1;
    BatteryComponent batteryComponent;
    ShieldGenerator shieldGenerator;
    ShieldGenerator shieldGenerator2;
    AlienAddOns purpleAlienAddOns;
    AlienAddOns brownAlienAddOns;
    AlienAddOns purpleAlienAddOns2;
    AlienAddOns brownAlienAddOns2;
    Piece pieceWithEveryConnector;

    @BeforeEach
    void setUp() {
        shipboard = new Shipboard();

        purpleAlienAddOns = new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, "");
        brownAlienAddOns = new AlienAddOns("", 3, 3, 3, 3, Color.BROWN, "");
        purpleAlienAddOns2 = new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, "");
        brownAlienAddOns2 = new AlienAddOns("", 0, 0, 0, 0, Color.BROWN, "");

        doubleCannon1 = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        doubleCannon2 = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        doubleCannon3 = new DoubleCannon("", 3, 3, 3, 3, 2, "");

        doubleEngine1 = new DoubleEngine("", 3, 3, 3 , 3, 2, "");
        doubleEngine2 = new DoubleEngine("", 3, 3, 3 , 3, 2, "");
        doubleEngine3 = new DoubleEngine("", 3, 3, 3 , 3, 2, "");

        piece1 = new Piece("", 3, 3, 3, 3, "");

        batteryComponent = new BatteryComponent("", 3, 3, 3, 3, 3, "");

        pieceNoConnectors1 = new Piece("", 0, 0, 0, 0, "");
        pieceNoConnectors2 = new Piece("", 0, 0, 0, 0, "");
        pieceNoConnectors3 = new Piece("", 0, 0, 0, 0, "");

        engine1 = new Engine("", 3, 3, 3, 3, 1, "");

        cabin1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabin2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabin3 = new Cabins("", 3, 3, 3, 3, 2, "");

        shieldGenerator = new ShieldGenerator("", 3, 3, 3, 3, "");
        shieldGenerator2 = new ShieldGenerator("", 3, 3, 3, 3, "");

        pieceWithEveryConnector = new Piece("", 0, 1, 2, 3, "");

    }


    @Test
    void testCalculateNumDoubleEngines_noDoubleEngines() {
        shipboard.placePiece(3, 4, piece1);
        shipboard.placePiece(3, 5, engine1);

        int num = shipboard.getNumDoubleEngines();

        assertEquals(0, num);
    }

    @Test
    void testCalculateNumDoubleEngines_oneDoubleEngines() {
        shipboard.placePiece(3, 4, doubleEngine1);
        shipboard.placePiece(3, 5, engine1);

        int num = shipboard.getNumDoubleEngines();

        assertEquals(1, num);
    }


    @Test
    void testCalculateNumDoubleEngines_multipleDoubleEngines() {
        shipboard.placePiece(3, 4, doubleEngine1);
        shipboard.placePiece(3, 5, engine1);
        shipboard.placePiece(2, 4, doubleEngine2);

        int num = shipboard.getNumDoubleEngines();

        assertEquals(2, num);
    }


    @Test
    void testCalculateNumDoubleCannons_noDoubleCannons() {
        shipboard.placePiece(3, 4, piece1);
        shipboard.placePiece(3, 5, engine1);

        int num = shipboard.getNumDoubleCannons();

        assertEquals(0, num);
    }

    @Test
    void testCalculateNumDoubleCannons_oneDoubleCannons() {
        shipboard.placePiece(3, 4, doubleCannon1);
        shipboard.placePiece(3, 5, engine1);

        int num = shipboard.getNumDoubleCannons();

        assertEquals(1, num);
    }


    @Test
    void testCalculateNumDoubleCannons_multipleDoubleCannons() {
        shipboard.placePiece(3, 4, doubleCannon1);
        shipboard.placePiece(3, 5, engine1);
        shipboard.placePiece(2, 4, doubleCannon2);

        int num = shipboard.getNumDoubleCannons();

        assertEquals(2, num);
    }


    @Test
    void testInitializeShipboard2() {
        shipboard.initializeShipboard2();

        assertTrue(shipboard.getShip()[1][3].getUsable());
        assertTrue(shipboard.getShip()[1][5].getUsable());
        assertTrue(shipboard.getShip()[2][2].getUsable());
        assertTrue(shipboard.getShip()[2][3].getUsable());
        assertTrue(shipboard.getShip()[2][4].getUsable());
        assertTrue(shipboard.getShip()[2][5].getUsable());
        assertTrue(shipboard.getShip()[2][6].getUsable());
        assertTrue(shipboard.getShip()[3][1].getUsable());
        assertTrue(shipboard.getShip()[3][2].getUsable());
        assertTrue(shipboard.getShip()[3][3].getUsable());
        assertTrue(shipboard.getShip()[3][4].getUsable());
        assertTrue(shipboard.getShip()[3][5].getUsable());
        assertTrue(shipboard.getShip()[3][6].getUsable());
        assertTrue(shipboard.getShip()[3][7].getUsable());
        assertTrue(shipboard.getShip()[4][1].getUsable());
        assertTrue(shipboard.getShip()[4][2].getUsable());
        assertTrue(shipboard.getShip()[4][3].getUsable());
        assertTrue(shipboard.getShip()[4][4].getUsable());
        assertTrue(shipboard.getShip()[4][5].getUsable());
        assertTrue(shipboard.getShip()[4][6].getUsable());
        assertTrue(shipboard.getShip()[4][7].getUsable());
        assertTrue(shipboard.getShip()[5][1].getUsable());
        assertTrue(shipboard.getShip()[5][2].getUsable());
        assertTrue(shipboard.getShip()[5][3].getUsable());
        assertTrue(shipboard.getShip()[5][5].getUsable());
        assertTrue(shipboard.getShip()[5][6].getUsable());
        assertTrue(shipboard.getShip()[5][7].getUsable());

    }


    @Test
    void testCountExposedConnectors_noPieces() {

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }


    @Test
    void testCountExposedConnectors_onePiece1() {
        shipboard.placePiece(3, 4, engine1);

        int num = shipboard.countExposedConnectors();

        assertEquals(4, num);
    }

    @Test
    void testCountExposedConnectors_onePiece2() {
        shipboard.initializeShipboard2();
        shipboard.placePiece(1, 3, doubleCannon2);

        int num = shipboard.countExposedConnectors();

        assertEquals(4, num);
    }

    @Test
    void testCountExposedConnectors_twoPiecesConnected() {
        shipboard.placePiece(1, 3, doubleCannon2);
        shipboard.placePiece(2, 3, doubleCannon1);

        int num = shipboard.countExposedConnectors();

        assertEquals(6, num);
    }

    @Test
    void testCountExposedConnectors_twoPiecesNotConnected() {
        shipboard.placePiece(5, 3, doubleCannon2);
        shipboard.placePiece(3, 6, doubleEngine1);

        int num = shipboard.countExposedConnectors();

        assertEquals(8, num);
    }

    @Test
    void testCountExposedConnectors_threePiecesConnected() {
        shipboard.placePiece(1, 3, doubleCannon2);
        shipboard.placePiece(2, 3, doubleCannon1);
        shipboard.placePiece(2, 2, doubleEngine1);

        int num = shipboard.countExposedConnectors();

        assertEquals(8, num);
    }




    @Test
    void testCountExposedConnectors_onePiece1_withoutConnectors() {
        shipboard.placePiece(3, 4, pieceNoConnectors1);

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }

    @Test
    void testCountExposedConnectors_onePiece2_withoutConnectors() {
        shipboard.initializeShipboard2();
        shipboard.placePiece(1, 3, pieceNoConnectors2);

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }

    @Test
    void testCountExposedConnectors_twoPiecesConnected_withoutConnectors() {
        shipboard.placePiece(1, 3, pieceNoConnectors3);
        shipboard.placePiece(2, 3, pieceNoConnectors1);

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }

    @Test
    void testCountExposedConnectors_twoPiecesNotConnected_withoutConnectors() {
        shipboard.placePiece(5, 3, pieceNoConnectors2);
        shipboard.placePiece(3, 6, pieceNoConnectors3);

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }

    @Test
    void testCountExposedConnectors_threePiecesNotConnected_withoutConnectors() {
        shipboard.placePiece(1, 3, pieceNoConnectors1);
        shipboard.placePiece(2, 3, pieceNoConnectors2);
        shipboard.placePiece(2, 2, pieceNoConnectors3);

        int num = shipboard.countExposedConnectors();

        assertEquals(0, num);
    }




    @Test
    void testDestroy_noPiece() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }


    @Test
    void testDestroy_generalPiece() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, piece1);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(piece1, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }


    @Test
    void testDestroy_batteryComponent() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, batteryComponent);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertEquals(3, shipboard.getNumTotBatteries());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(batteryComponent, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertEquals(0, shipboard.getNumTotBatteries());

    }

    @Test
    void testDestroy_cabinsWithAstronauts() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(3, 4);

        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(cabin1, shipboard.getScrapsList().get(0));
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_cabinsWithBrownAlien() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(3, 5);

        assertFalse(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(cabin2, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertFalse(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_cabinsWithPurpleAlien() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);

        assertTrue(shipboard.getShip()[3][6].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(3, 6);

        assertFalse(shipboard.getShip()[3][6].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(cabin2, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertFalse(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroyAndUpdateProtectedSides_shieldGenerator_onlyOneShield() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shieldGenerator.turnLeft();
        shieldGenerator.turnLeft();
        shipboard.placePiece(2, 2, shieldGenerator);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.getProtectedSouth());
        assertTrue(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertFalse(shipboard.getProtectedNorth());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(shieldGenerator, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertFalse(shipboard.getProtectedSouth());
        assertFalse(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertFalse(shipboard.getProtectedNorth());
    }

    @Test
    void testDestroyAndUpdateProtectedSides_shieldGenerator_withAnotherShield() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shieldGenerator.turnLeft();
        shieldGenerator.turnLeft();
        shipboard.placePiece(2, 2, shieldGenerator);
        shieldGenerator2.turnLeft();
        shipboard.placePiece(4, 4, shieldGenerator2);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.getProtectedSouth());
        assertTrue(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertTrue(shipboard.getProtectedNorth());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(shieldGenerator, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertFalse(shipboard.getProtectedSouth());
        assertTrue(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertTrue(shipboard.getProtectedNorth());
    }

    @Test
    void testDestroy_alienAddOns_withoutAlienAround() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, purpleAlienAddOns);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(purpleAlienAddOns, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_alienAddOns_removesAlienInCabin_purpleAlien() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(4, 6, purpleAlienAddOns);

        assertTrue(shipboard.getShip()[4][6].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(4, 6);

        assertFalse(shipboard.getShip()[4][6].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(purpleAlienAddOns, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertFalse(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_alienAddOns_removesAlienInCabin_brownAlien() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(4, 5, brownAlienAddOns);

        assertTrue(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(4, 5);

        assertFalse(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(brownAlienAddOns, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertFalse(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_alienAddOns_doesntRemoveAlienInCabin() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(4, 6, purpleAlienAddOns);
        shipboard.placePiece(2, 6, purpleAlienAddOns2);

        assertTrue(shipboard.getShip()[4][6].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(4, 6);

        assertFalse(shipboard.getShip()[4][6].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(purpleAlienAddOns, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void testDestroy_alienAddOns_removesAlienInCabin_brownAlienWithBrownAlienAddOnsNonConnected() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(4, 5, brownAlienAddOns);
        shipboard.placePiece(2, 5, brownAlienAddOns2);

        assertTrue(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroy(4, 5);

        assertFalse(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(brownAlienAddOns, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertFalse(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }




    @Test
    public void testCheckAlienAddOnsAround_NoAlienAddOnsAroundCabin() {
        shipboard.placePiece(1, 5, cabin1);

        int num = shipboard.checkAlienAddOnsAround(1, 5, Color.BROWN);

        assertEquals(0, num);
    }



    @Test
    public void testCheckAlienAddOnsAround_OneAlienAddOnsNorthConnected() {
        shipboard.placePiece(3, 3, cabin1);
        shipboard.placePiece(2, 3, brownAlienAddOns);

        int num = shipboard.checkAlienAddOnsAround(3, 3, Color.BROWN);
        int num2 = shipboard.checkAlienAddOnsAround(3, 3, Color.PURPLE);

        assertEquals(1, num);
        assertEquals(0, num2);

    }





    @Test
    public void testTwoAlienAddOnsConnectedNorthWest() {
        shipboard.placePiece(3, 3, cabin1);
        shipboard.placePiece(2, 3, purpleAlienAddOns2);
        shipboard.placePiece(3, 4, purpleAlienAddOns);

        int num = shipboard.checkAlienAddOnsAround(3, 3, Color.PURPLE);
        int num2 = shipboard.checkAlienAddOnsAround(3, 3, Color.BROWN);

        assertEquals(2, num);
        assertEquals(0, num2);
    }



    @Test
    public void testCheckAlienAddOnsAround_AlienAddOnsWithIncompatibleConnectors() {
        shipboard.placePiece(3, 3, new Cabins("", 2, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 3, new AlienAddOns("", 3, 1, 3, 3, Color.BROWN, ""));

        int num = shipboard.checkAlienAddOnsAround(3, 3, Color.BROWN);
        int num2 = shipboard.checkAlienAddOnsAround(3, 3, Color.PURPLE);

        assertEquals(0, num);
        assertEquals(0, num2);
    }



    @Test
    public void testCheckAlienAddOnsAround_AllFourAlienAddOnsConnected() {
        shipboard.placePiece(3, 3, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 3, new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, ""));
        shipboard.placePiece(4, 3, new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, ""));
        shipboard.placePiece(3, 4, new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, ""));
        shipboard.placePiece(3, 2, new AlienAddOns("", 3, 3, 3, 3, Color.PURPLE, ""));

        int num = shipboard.checkAlienAddOnsAround(3, 3, Color.BROWN);
        int num2 = shipboard.checkAlienAddOnsAround(3, 3, Color.PURPLE);

        assertEquals(0, num);
        assertEquals(4, num2);
    }




    @Test
    public void testDestroyBranch_OnePiece() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, piece1);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroyBranch(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(piece1, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }



    @Test
    public void testDestroyBranch_TwoConnectedPieces() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, piece1);
        shipboard.placePiece(2, 3, brownAlienAddOns);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[2][3].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroyBranch(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[2][3].getPlacedPiece().isPresent());
        assertEquals(2, shipboard.getScrapsList().size());
        assertEquals(piece1, shipboard.getScrapsList().get(0));
        assertEquals(brownAlienAddOns, shipboard.getScrapsList().get(1));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }



    @Test
    public void testDestroyBranch_TwoPiecesNotConnected() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);
        shipboard.placePiece(2, 2, piece1);
        shipboard.placePiece(2, 3, pieceNoConnectors1);

        assertTrue(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[2][3].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroyBranch(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[2][3].getPlacedPiece().isPresent());
        assertEquals(1, shipboard.getScrapsList().size());
        assertEquals(piece1, shipboard.getScrapsList().get(0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }




    @Test
    public void testDestroyBranch_ComplexShape() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(3, 6, cabin2);
        shipboard.placePiece(3, 7, cabin3);
        shipboard.placePiece(4, 7, doubleEngine1);
        shipboard.placePiece(5, 7, doubleCannon1);
        shipboard.placePiece(5, 6, pieceNoConnectors1);
        shipboard.placePiece(4, 5, shieldGenerator);
        shipboard.placePiece(5, 5, batteryComponent);

        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][6].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[3][7].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[4][7].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[5][7].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[5][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[5][6].getPlacedPiece().isPresent());
        assertEquals(0, shipboard.getScrapsList().size());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
        assertFalse(shipboard.getProtectedSouth());
        assertFalse(shipboard.getProtectedWest());
        assertTrue(shipboard.getProtectedEast());
        assertTrue(shipboard.getProtectedNorth());
        assertEquals(3, shipboard.getNumTotBatteries());


        shipboard.destroyBranch(3, 5);

        assertFalse(shipboard.getShip()[3][5].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][6].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[3][7].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[4][7].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[5][7].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[4][5].getPlacedPiece().isPresent());
        assertFalse(shipboard.getShip()[5][5].getPlacedPiece().isPresent());
        assertTrue(shipboard.getShip()[5][6].getPlacedPiece().isPresent());

        assertFalse(shipboard.getProtectedSouth());
        assertFalse(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertFalse(shipboard.getProtectedNorth());
        assertEquals(0, shipboard.getNumTotBatteries());
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertFalse(shipboard.getBrownAlien());
        assertFalse(shipboard.getPurpleAlien());
        assertEquals(7, shipboard.getScrapsList().size());

    }





    @Test
    public void testDestroyBranch_EmptySlot() {
        cabin1.setCabinWithAstronauts();
        cabin2.setAlienType(Color.BROWN);
        cabin3.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 4, cabin1);
        shipboard.placePiece(3, 5, cabin2);
        shipboard.placePiece(3, 6, cabin3);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());

        shipboard.destroyBranch(2, 2);

        assertFalse(shipboard.getShip()[2][2].getPlacedPiece().isPresent());
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertTrue(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }



    @Test
    void testCheckEmptyShip_EmptyShip() {
        assertTrue(shipboard.checkEmptyShip());
    }


    @Test
    void testCheckEmptyShip_NotEmptyShip() {
        shipboard.placePiece(5, 7, doubleCannon1);
        assertFalse(shipboard.checkEmptyShip());
    }



    @Test
    public void testCheckSplitShip_EmptyShip() {
        boolean result = shipboard.checkSplitShip();

        assertFalse(result);
    }




    @Test
    public void testCheckSplitShip_NoBranches() {
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(3, 6, cabin2);
        shipboard.placePiece(3, 7, cabin3);
        shipboard.placePiece(4, 7, doubleEngine1);
        shipboard.placePiece(5, 7, doubleCannon1);
        shipboard.placePiece(4, 5, shieldGenerator);
        shipboard.placePiece(5, 5, batteryComponent);

        boolean result = shipboard.checkSplitShip();

        assertFalse(result);
    }




    @Test
    public void testCheckSplitShip_TwoIsolatedPieces() {
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(5, 7, doubleCannon1);

        boolean result = shipboard.checkSplitShip();

        assertTrue(result);
    }




    @Test
    public void testCheckSplitShip_MultipleBranches() {
        shipboard.placePiece(2, 3, pieceNoConnectors1);
        shipboard.placePiece(2, 4, pieceNoConnectors2);
        shipboard.placePiece(2, 5, pieceNoConnectors3);

        boolean result = shipboard.checkSplitShip();

        assertTrue(result);
    }





    @Test
    public void testCheckSplitShip_TwoBranches() {
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(3, 6, cabin2);
        shipboard.placePiece(3, 7, cabin3);
        shipboard.placePiece(4, 7, doubleEngine1);
        shipboard.placePiece(5, 7, doubleCannon1);
        shipboard.placePiece(5, 6, pieceNoConnectors1);
        shipboard.placePiece(4, 5, shieldGenerator);
        shipboard.placePiece(5, 5, batteryComponent);

        boolean result = shipboard.checkSplitShip();

        assertTrue(result);
    }




    @Test
    public void testFlagSameBranch_SinglePiece() {
        shipboard.placePiece(3, 5, cabin1);
        int num = 1;

        shipboard.flagSameBranch(num, 3, 5);

        assertEquals(1, shipboard.getSupportShip()[3][5]);
        assertEquals(1, num);
    }




    @Test
    public void testFlagSameBranch_TwoConnectedPices() {
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(3, 6, cabin2);
        int num = 1;

        shipboard.flagSameBranch(num, 3, 5);

        assertEquals(1, shipboard.getSupportShip()[3][5]);
        assertEquals(1, shipboard.getSupportShip()[3][6]);
        assertEquals(1, num);
    }






    @Test
    public void testFlagSameBranch_TwoNotConnectedPices() {
        shipboard.placePiece(3, 5, cabin1);
        shipboard.placePiece(3, 6, pieceNoConnectors1);
        int num = 1;

        shipboard.flagSameBranch(num, 3, 5);

        assertEquals(0, shipboard.getSupportShip()[3][4]);
        assertEquals(1, shipboard.getSupportShip()[3][5]);
        assertEquals(0, shipboard.getSupportShip()[3][6]);
        assertEquals(1, num);
    }




    @Test
    public void testGetNorthernPieceRowInSpecificColumn_InvalidColumn() {
        Meteor meteor = new Meteor(false, Coordinate.NORTH);
        int result = shipboard.getNorthernPieceRowInSpecificColumn(meteor, 0);

        assertEquals(-1, result);
    }





    @Test
    public void testGetNorthernPieceRowInSpecificColumn_EmptyColumn() {
        Meteor meteor = new Meteor(false, Coordinate.NORTH);
        int result = shipboard.getNorthernPieceRowInSpecificColumn(meteor, 4);

        assertEquals(-1, result);
    }







    @Test
    public void testGetNorthernPieceRowInSpecificColumn_SmallMeteorPieceWithoutConnector() {
        Meteor meteor = new Meteor(false, Coordinate.NORTH);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        int result = shipboard.getNorthernPieceRowInSpecificColumn(meteor, 4);

        assertEquals(-1, result);
    }






    @Test
    public void testGetNorthernPieceRowInSpecificColumn_SmallMeteorPieceWithConnector() {
        Meteor meteor = new Meteor(false, Coordinate.NORTH);
        shipboard.placePiece(2, 4, piece1);
        shipboard.placePiece(3, 4, cabin1);
        int result = shipboard.getNorthernPieceRowInSpecificColumn(meteor, 4);

        assertEquals(2, result);
    }





    @Test
    public void testGetNorthernPieceRowInSpecificColumn_BigMeteor() {
        Meteor meteor = new Meteor(true, Coordinate.NORTH);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        shipboard.placePiece(3, 4, cabin1);
        int result = shipboard.getNorthernPieceRowInSpecificColumn(meteor, 4);

        assertEquals(2, result);
    }








    @Test
    public void testGetSouthernPieceRowInSpecificColumn_InvalidColumn() {
        int result = shipboard.getSouthernPieceRowInSpecificColumn(9);

        assertEquals(-1, result);
    }





    @Test
    public void testGetSouthernPieceRowInSpecificColumn_EmptyColumn() {
        int result = shipboard.getSouthernPieceRowInSpecificColumn(4);

        assertEquals(-1, result);
    }







    @Test
    public void testGetSouthernPieceRowInSpecificColumn_SmallMeteorPieceWithoutConnector() {
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        int result = shipboard.getSouthernPieceRowInSpecificColumn(4);

        assertEquals(-1, result);
    }






    @Test
    public void testGetSouthernPieceRowInSpecificColumn_SmallMeteorPieceWithConnector() {
        shipboard.placePiece(2, 4, piece1);
        shipboard.placePiece(3, 4, cabin1);
        int result = shipboard.getSouthernPieceRowInSpecificColumn(4);

        assertEquals(3, result);
    }




    @Test
    public void testGetEasternPieceColumnInSpecificRow_InvalidRow() {
        Meteor meteor = new Meteor(false, Coordinate.EAST);
        int result = shipboard.getEasternPieceColumnInSpecificRow(meteor, 0);

        assertEquals(-1, result);
    }





    @Test
    public void testGetEasternPieceColumnInSpecificRow_EmptyRow() {
        Meteor meteor = new Meteor(false, Coordinate.EAST);
        int result = shipboard.getEasternPieceColumnInSpecificRow(meteor, 4);

        assertEquals(-1, result);
    }







    @Test
    public void testGetEasternPieceColumnInSpecificRow_SmallMeteorPieceWithoutConnector() {
        Meteor meteor = new Meteor(false, Coordinate.EAST);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        int result = shipboard.getEasternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(-1, result);
    }






    @Test
    public void testGetEasternPieceColumnInSpecificRow_SmallMeteorPieceWithConnector() {
        Meteor meteor = new Meteor(false, Coordinate.EAST);
        shipboard.placePiece(2, 4, piece1);
        shipboard.placePiece(2, 5, cabin1);
        int result = shipboard.getEasternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(5, result);
    }





    @Test
    public void testGetEasternPieceColumnInSpecificRow_BigMeteor() {
        Meteor meteor = new Meteor(true, Coordinate.EAST);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        shipboard.placePiece(2, 3, cabin1);
        int result = shipboard.getEasternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(4, result);
    }







    @Test
    public void testGetWesternPieceColumnInSpecificRow_InvalidRow() {
        Meteor meteor = new Meteor(false, Coordinate.WEST);
        int result = shipboard.getWesternPieceColumnInSpecificRow(meteor, 0);

        assertEquals(-1, result);
    }





    @Test
    public void testGetWesternPieceColumnInSpecificRow_EmptyRow() {
        Meteor meteor = new Meteor(false, Coordinate.WEST);
        int result = shipboard.getWesternPieceColumnInSpecificRow(meteor, 4);

        assertEquals(-1, result);
    }







    @Test
    public void testGetWesternPieceColumnInSpecificRow_SmallMeteorPieceWithoutConnector() {
        Meteor meteor = new Meteor(false, Coordinate.WEST);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        int result = shipboard.getWesternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(-1, result);
    }






    @Test
    public void testGetWesternPieceColumnInSpecificRow_SmallMeteorPieceWithConnector() {
        Meteor meteor = new Meteor(false, Coordinate.WEST);
        shipboard.placePiece(2, 4, piece1);
        shipboard.placePiece(2, 5, cabin1);
        int result = shipboard.getWesternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(4, result);
    }





    @Test
    public void testGetWesternPieceColumnInSpecificRow_BigMeteor() {
        Meteor meteor = new Meteor(true, Coordinate.WEST);
        shipboard.placePiece(2, 4, pieceNoConnectors1);
        shipboard.placePiece(2, 5, cabin1);
        int result = shipboard.getWesternPieceColumnInSpecificRow(meteor, 2);

        assertEquals(4, result);
    }




    @Test
    void purple_and_brown_alien_returnsFalseWhenNoPiecesOnShip () {
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
    }

    @Test
    void purple_and_brown_alien_returnsFalseWhenNoCabins () {
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
    }

    @Test
    void purple_and_brown_alien_returnsFalseWhenCabinsWithoutAliens() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard.placePiece(3, 3, cabins);
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
    }

    @Test
    void returnsTrueWhenCabinsWithPurpleOrBrownAlien() {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 3, c1);
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c2.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 4, c2);
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.getBrownAlien());
    }

    @Test
    void getNumCargoHolds_returnsZeroWhenNoPiecesOnShip() {
        assertEquals(0, shipboard.getNumCargoHolds());
    }

    @Test
    void getNumCargoHolds_returnsZeroWhenOnlyOtherPieces() {
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertEquals(0, shipboard.getNumCargoHolds());
    }

    @Test
    void getNumCargoHolds_returnsOneWhenOneCargoHoldPresent() {
        shipboard.placePiece(3, 3, new CargoHolds("", 2, 2, 2, 2, 2, false, ""));
        assertEquals(1, shipboard.getNumCargoHolds());
    }

    @Test
    void getNumCargoHolds_returnsCorrectCountWithMultipleCargoHolds() {
        shipboard.placePiece(3, 3, new CargoHolds("", 2, 2, 2, 2, 2, false, ""));
        shipboard.placePiece(3, 5, new CargoHolds("", 2, 2, 2, 2, 2, true, ""));
        shipboard.placePiece(3, 6, new CargoHolds("", 2, 2, 2, 2, 2, false, ""));
        shipboard.placePiece(2, 5, new CargoHolds("", 2, 2, 2, 2, 2, true, ""));
        assertEquals(4, shipboard.getNumCargoHolds());
    }

    @Test
    void getNumGoodsBlock_returnsZeroWhenNoPieces() {
        assertEquals(0, shipboard.getNumGoodsBlock());
    }

    @Test
    void getNumGoodsBlock_returnsZeroWhenOnlyOtherPieces() {
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertEquals(0, shipboard.getNumGoodsBlock());
    }

    @Test
    void getNumGoodsBlock_returnsOneWhenOneGoodsBlockPresent() {
        CargoHolds ch = new CargoHolds("", 2, 2, 2, 2, 2, false, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        shipboard.placePiece(3, 3, ch);
        assertEquals(1, shipboard.getNumGoodsBlock());
    }

    @Test
    void getNumGoodsBlock_returnsCorrectCountWithMultipleGoodsBlocks() {
        CargoHolds ch1 = new CargoHolds("", 2, 2, 2, 2, 2, false, "");
        ch1.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch1.loadGoodsBlockAnyway(new GoodsBlock(2), 1);

        CargoHolds ch2 = new CargoHolds("", 2, 2, 2, 2, 3, true, "");
        ch2.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch2.loadGoodsBlockAnyway(new GoodsBlock(4), 2);

        shipboard.placePiece(3, 3, ch1);
        shipboard.placePiece(3, 5, ch2);

        assertEquals(4, shipboard.getNumGoodsBlock());
    }

    @Test
    void getNumGoodsBlock_ignoresEmptyCargoHoldSlots() {
        shipboard.placePiece(3, 3, new CargoHolds("", 2, 2, 2, 2, 2, true, ""));
        shipboard.placePiece(3, 6, new CargoHolds("", 2, 2, 2, 2, 2, true, ""));
        assertEquals(0, shipboard.getNumGoodsBlock());
    }

    @Test
    void removeAllGoodsBlock_doesNothingWhenNoPieces() {
        int initialGoodsBlock = shipboard.getNumGoodsBlock();
        shipboard.removeAllGoodsBlock();
        assertEquals(initialGoodsBlock, shipboard.getNumGoodsBlock());
    }

    @Test
    void removeAllGoodsBlock_doesNothingWhenOnlyOtherPieces() {
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        int initialGoodsBlock = shipboard.getNumGoodsBlock();
        shipboard.removeAllGoodsBlock();
        assertEquals(initialGoodsBlock, shipboard.getNumGoodsBlock());
    }

    @Test
    void removeAllGoodsBlock_clearsSingleOccupiedSlot() {
        CargoHolds ch = new CargoHolds("", 2, 2, 2, 2, 2, false, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        shipboard.placePiece(3, 3, ch);
        shipboard.removeAllGoodsBlock();
        assertEquals(0, shipboard.getNumGoodsBlock());
    }

    @Test
    void removeAllGoodsBlock_clearsMultipleOccupiedSlots() {
        CargoHolds ch1 = new CargoHolds("", 2, 2, 2, 2, 2, false, "");
        ch1.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch1.loadGoodsBlockAnyway(new GoodsBlock(2), 1);

        CargoHolds ch2 = new CargoHolds("", 2, 2, 2, 2, 3, true, "");
        ch2.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch2.loadGoodsBlockAnyway(new GoodsBlock(4), 2);

        shipboard.placePiece(3, 3, ch1);
        shipboard.placePiece(3, 5, ch2);

        shipboard.removeAllGoodsBlock();
        assertEquals(0, shipboard.getNumGoodsBlock());
    }

    @Test
    void checkEmptyCabins_returnsFalseWhenNoCabins() {
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertFalse(shipboard.checkEmptyCabins());
    }

    @Test
    void checkEmptyCabins_returnsFalseForCabinWithAstronauts() {
        Cabins cabins = new Cabins("", 2, 2, 2, 2, 2, "");
        cabins.setCabinWithAstronauts();
        shipboard.placePiece(3, 3, cabins);
        assertFalse(shipboard.checkEmptyCabins());
    }

    @Test
    void checkEmptyCabins_returnsFalseForCabinWithAlien() {
        Cabins cabins = new Cabins("", 2, 2, 2, 2, 2, "");
        cabins.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 3, cabins);
        assertFalse(shipboard.checkEmptyCabins());
        cabins.removeAlienType();
        cabins.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 3, cabins);
        assertFalse(shipboard.checkEmptyCabins());
    }

    @Test
    void checkEmptyCabins_returnsTrueForCompletelyEmptyCabin() {
        Cabins cabins = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, cabins);
        assertTrue(shipboard.checkEmptyCabins());
    }

    @Test
    void checkEmptyCabins_returnsTrueIfAtLeastOneCabinIsEmpty() {
        Cabins fullCabin = new Cabins("", 2, 2, 2, 2, 2, "");
        fullCabin.setCabinWithAstronauts();
        shipboard.placePiece(2, 2, fullCabin);
        Cabins emptyCabin = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(2, 5, emptyCabin);
        assertTrue(shipboard.checkEmptyCabins());
    }

    @Test
    void checkEmptyCabins_returnsFalseWhenAllCabinsAreFilled() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setCabinWithAstronauts();
        shipboard.placePiece(2, 2, c1);
        shipboard.placePiece(2, 4, c2);
        assertFalse(shipboard.checkEmptyCabins());
    }

    @Test
    void isItConnected_sameNonZeroConnectors_returnsTrue() {
        assertTrue(shipboard.isItConnected(1, 1));
        assertTrue(shipboard.isItConnected(2, 2));
        assertTrue(shipboard.isItConnected(3, 3));
    }

    @Test
    void isItConnected_zeroConnectors_returnsFalse() {
        assertFalse(shipboard.isItConnected(0, 0));
        assertFalse(shipboard.isItConnected(0, 1));
        assertFalse(shipboard.isItConnected(2, 0));
    }

    @Test
    void isItConnected_validPairsWith3_returnsTrue() {
        assertTrue(shipboard.isItConnected(1, 3));
        assertTrue(shipboard.isItConnected(3, 1));
        assertTrue(shipboard.isItConnected(2, 3));
        assertTrue(shipboard.isItConnected(3, 2));
    }

    @Test
    void isItConnected_incompatiblePairs_returnsFalse() {
        assertFalse(shipboard.isItConnected(1, 2));
        assertFalse(shipboard.isItConnected(2, 1));
        assertFalse(shipboard.isItConnected(1, 0));
        assertFalse(shipboard.isItConnected(3, 0));
    }

    @Test
    void getAdjacentAlienAddOns_connectedAddonNorth_returnsTrue() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        AlienAddOns purple = new AlienAddOns("", 2, 2, 2,2, Color.PURPLE, "");
        shipboard.placePiece(2, 3, purple);
        assertTrue(shipboard.getAdjacentPurpleAlienAddOns(3, 3));
        AlienAddOns brown = new AlienAddOns("", 2, 2, 2,2, Color.BROWN, "");
        shipboard.placePiece(2, 3, brown);
        assertTrue(shipboard.getAdjacentBrownAlienAddOns(3, 3));
    }

    @Test
    void getAdjacentAlienAddOns_nonConnectedNonAddonEast_returnsFalse() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        AlienAddOns purple = new AlienAddOns("", 2, 2, 2,1, Color.PURPLE, "");
        shipboard.placePiece(3, 4, purple);
        assertFalse(shipboard.getAdjacentPurpleAlienAddOns(3, 3));
        AlienAddOns brown = new AlienAddOns("", 2, 2, 2,1, Color.BROWN, "");
        shipboard.placePiece(3, 4, brown);
        assertFalse(shipboard.getAdjacentBrownAlienAddOns(3, 3));
    }

    @Test
    void getAdjacentPurpleAlienAddOns_connectedNonPurpleAddonWest_returnsFalse() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        AlienAddOns brown = new AlienAddOns("", 2, 2, 2,2, Color.BROWN, "");
        shipboard.placePiece(2, 3, brown);
        assertFalse(shipboard.getAdjacentPurpleAlienAddOns(3, 3));
        shipboard.placePiece(2, 3, new Piece("", 3, 3, 3,3, ""));
        assertFalse(shipboard.getAdjacentPurpleAlienAddOns(3, 3));
    }

    @Test
    void getAdjacentBrownAlienAddOns_connectedNonBrownAddonWest_returnsFalse() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        AlienAddOns purple = new AlienAddOns("", 2, 2, 2,2, Color.PURPLE, "");
        shipboard.placePiece(2, 3, purple);
        assertFalse(shipboard.getAdjacentBrownAlienAddOns(3, 3));
        shipboard.placePiece(2, 3, new Piece("", 3, 3, 3,3, ""));
        assertFalse(shipboard.getAdjacentBrownAlienAddOns(3, 3));
    }

    @Test
    void getAdjacentAlienAddOns_noAdjacentPiece_returnsFalse() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        assertFalse(shipboard.getAdjacentBrownAlienAddOns(3, 3));
        assertFalse(shipboard.getAdjacentPurpleAlienAddOns(3, 3));

    }

    @Test
    void placeCrew_astronautsOnEmptyCabin_works() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        assertTrue(shipboard.placeCrew(3, 3, 0));
        assertEquals(2, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_astronautsReplacesAlien() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        c.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 3, c);
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.placeCrew(3, 3, 0));
        assertEquals(2, shipboard.getNumTotAstronauts());
        assertFalse(shipboard.getPurpleAlien());
    }

    @Test
    void placeCrew_astronautsOnNonCabin_fails() {
        shipboard.placePiece(3, 3, new Piece("", 3, 3, 3,3, ""));
        assertFalse(shipboard.placeCrew(3, 3, 0));
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_brownAlienWithAdjacentAddon_works() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        AlienAddOns brown = new AlienAddOns("", 2, 2, 2,2, Color.BROWN, "");
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(2, 3, brown);
        assertTrue(shipboard.placeCrew(3, 3, 1));
        assertTrue(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_brownAlienFailsIfAlreadyPresent() {
        Cabins c0 = new Cabins("", 2, 2, 2, 2, 2, "");
        c0.setAlienType(Color.BROWN);
        shipboard.placePiece(2, 2, c0);
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        AlienAddOns brown = new AlienAddOns("", 2, 2, 2,2, Color.BROWN, "");
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(4, 3, brown);
        assertFalse(shipboard.placeCrew(3, 3, 1));
        assertTrue(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_brownAlienFailsWithoutAddon() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        assertFalse(shipboard.placeCrew(3, 3, 1));
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_purpleAlienWithAdjacentAddon_works() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        AlienAddOns purple = new AlienAddOns("", 2, 2, 2,2, Color.PURPLE, "");
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(2, 3, purple);
        assertTrue(shipboard.placeCrew(3, 3, 0));
        assertTrue(shipboard.placeCrew(3, 3, 2));
        assertTrue(shipboard.getPurpleAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_purpleAlienFailsIfAlreadyPresent() {
        Cabins c0 = new Cabins("", 2, 2, 2, 2, 2, "");
        c0.setAlienType(Color.PURPLE);
        shipboard.placePiece(2, 2, c0);
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        AlienAddOns purple = new AlienAddOns("", 2, 2, 2,2, Color.PURPLE, "");
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(4, 3, purple);
        assertFalse(shipboard.placeCrew(3, 3, 2));
        assertTrue(shipboard.getPurpleAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void placeCrew_onEmptySlot_returnsFalse() {
        assertFalse(shipboard.placeCrew(3, 3, 0));
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void updateNumAliens_noCabins_setsFalseFlags() {
        shipboard.updateNumAliens();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
    }

    @Test
    void updateNumAliens_noAliens_setsFalseFlags() {
        shipboard.placePiece(3, 3, new Cabins("", 2, 2, 2, 2, 2, ""));
        shipboard.updateNumAliens();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
    }

    @Test
    void updateNumAliens_onlyBrown_setsBrownTrue() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        c.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 3, c);
        shipboard.updateNumAliens();
        assertFalse(shipboard.getPurpleAlien());
        assertTrue(shipboard.getBrownAlien());
    }

    @Test
    void updateNumAliens_onlyPurple_setsPurpleTrue() {
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        c.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 3, c);
        shipboard.updateNumAliens();
        assertFalse(shipboard.getBrownAlien());
        assertTrue(shipboard.getPurpleAlien());
    }

    @Test
    void updateNumAliens_bothAliens_setsBothTrue() {
        Cabins b = new Cabins("", 2, 2, 2, 2, 2, "");
        b.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 3, b);
        shipboard.updateNumAliens();
        assertFalse(shipboard.getPurpleAlien());
        assertTrue(shipboard.getBrownAlien());
        Cabins p = new Cabins("", 2, 2, 2, 2, 2, "");
        p.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 5, p);
        shipboard.updateNumAliens();
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.getBrownAlien());
    }

    @Test
    void updateNumAliens_multipleCabinsMixedAliens_flagsCorrect() {
        Cabins b = new Cabins("", 2, 2, 2, 2, 2, "");
        b.setAlienType(Color.BROWN);
        Cabins p = new Cabins("", 2, 2, 2, 2, 2, "");
        p.setAlienType(Color.PURPLE);
        Cabins c = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, b);
        shipboard.placePiece(4, 3, p);
        shipboard.placePiece(5, 3, c);
        shipboard.updateNumAliens();
        assertTrue(shipboard.getPurpleAlien());
        assertTrue(shipboard.getBrownAlien());
    }

    @Test
    void updateNumAstronauts_emptyShip_setsCountToZero() {
        shipboard.updateNumAstronauts();
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void updateNumAstronauts_onlyCabinsWithAstronauts_countsCorrectly() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setCabinWithAstronauts();
        c2.removeAstronauts(1);
        Cabins c3 = new Cabins("", 2, 2, 2, 2, 2, "");
        c3.setCabinWithAstronauts();
        Cabins c4 = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c1);
        shipboard.placePiece(3, 4, c2);
        shipboard.placePiece(3, 5, c3);
        shipboard.placePiece(3, 2, c4);
        shipboard.updateNumAstronauts();
        assertEquals(5, shipboard.getNumTotAstronauts());
    }

    @Test
    void updateNumAstronauts_onlyCentralHousingUnits_countsCorrectly() {
        CentralHousingUnit c = new CentralHousingUnit("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 3, c);
        shipboard.updateNumAstronauts();
        assertEquals(2, shipboard.getNumTotAstronauts());
    }

    @Test
    void updateNumAstronauts_mixedCabinsAndHousingUnits_countsCorrectly() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setCabinWithAstronauts();
        c2.removeAstronauts(1);
        Cabins c3 = new Cabins("", 2, 2, 2, 2, 2, "");
        c3.setCabinWithAstronauts();
        Cabins c4 = new Cabins("", 2, 2, 2, 2, 2, "");
        CentralHousingUnit c = new CentralHousingUnit("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 6, c);
        shipboard.placePiece(3, 3, c1);
        shipboard.placePiece(3, 4, c2);
        shipboard.placePiece(3, 5, c3);
        shipboard.placePiece(3, 2, c4);
        shipboard.updateNumAstronauts();
        assertEquals(7, shipboard.getNumTotAstronauts());
    }

    @Test
    void removeAllCrew_emptyShip_doesNothing() {
        shipboard.removeAllCrew();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void removeAllCrew_onlyCentralHousingUnits_removesAllAstronauts() {
        shipboard.placePiece(3, 3, new CentralHousingUnit("", 2, 2, 2, 2, 2, ""));
        shipboard.removeAllCrew();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void removeAllCrew_onlyCabinsWithAstronauts_removesAllAstronauts() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setCabinWithAstronauts();
        c2.removeAstronauts(1);
        Cabins c3 = new Cabins("", 2, 2, 2, 2, 2, "");
        c3.setCabinWithAstronauts();
        Cabins c4 = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 2, c1);
        shipboard.placePiece(3, 3, c2);
        shipboard.placePiece(3, 4, c3);
        shipboard.placePiece(3, 5, c4);
        shipboard.removeAllCrew();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void removeAllCrew_onlyCabinsWithAliens_removesAllAliens() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setAlienType(Color.PURPLE);
        Cabins c3 = new Cabins("", 2, 2, 2, 2, 2, "");
        c3.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 2, c1);
        shipboard.placePiece(3, 3, c2);
        shipboard.placePiece(3, 4, c3);
        shipboard.removeAllCrew();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void removeAllCrew_mixedCrew_removesAll() {
        Cabins c1 = new Cabins("", 2, 2, 2, 2, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 2, 2, 2, 2, 2, "");
        c2.setAlienType(Color.PURPLE);
        Cabins c3 = new Cabins("", 2, 2, 2, 2, 2, "");
        c3.setAlienType(Color.BROWN);
        Cabins c4 = new Cabins("", 2, 2, 2, 2, 2, "");
        shipboard.placePiece(3, 2, c1);
        shipboard.placePiece(3, 3, c2);
        shipboard.placePiece(3, 4, c3);
        shipboard.placePiece(3, 5, c4);
        shipboard.removeAllCrew();
        assertFalse(shipboard.getPurpleAlien());
        assertFalse(shipboard.getBrownAlien());
        assertEquals(0, shipboard.getNumTotAstronauts());
    }

    @Test
    void checkEnginesOrientation_emptyShip_returnsTrue() {
        assertTrue(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_allEnginesSouth_returnsTrue() {
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        DoubleEngine de1 = new DoubleEngine("", 3, 3, 3, 3, 2, "");
        shipboard.placePiece(3, 2, e1);
        shipboard.placePiece(3, 3, e2);
        shipboard.placePiece(3, 4, de1);
        assertTrue(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_engineFacingNorth_returnsFalse() {
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        e2.turnLeft();
        e2.turnLeft();
        DoubleEngine de1 = new DoubleEngine("", 3, 3, 3, 3, 2, "");
        shipboard.placePiece(3, 2, e1);
        shipboard.placePiece(3, 3, e2);
        shipboard.placePiece(3, 4, de1);
        assertFalse(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_doubleEngineFacingNorth_returnsFalse() {
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        DoubleEngine de1 = new DoubleEngine("", 3, 3, 3, 3, 2, "");
        de1.turnLeft();
        de1.turnLeft();
        shipboard.placePiece(3, 2, e1);
        shipboard.placePiece(3, 3, e2);
        shipboard.placePiece(3, 4, de1);
        assertFalse(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_engineFacingEast_returnsFalse() {
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        e2.turnRight();
        DoubleEngine de1 = new DoubleEngine("", 3, 3, 3, 3, 2, "");
        shipboard.placePiece(3, 2, e1);
        shipboard.placePiece(3, 3, e2);
        shipboard.placePiece(3, 4, de1);
        assertFalse(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_doubleEngineFacingWest_returnsFalse() {
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        DoubleEngine de1 = new DoubleEngine("", 3, 3, 3, 3, 2, "");
        de1.turnLeft();
        shipboard.placePiece(3, 2, e1);
        shipboard.placePiece(3, 3, e2);
        shipboard.placePiece(3, 4, de1);
        assertFalse(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEnginesOrientation_mixedPiecesNonEngine_returnsTrue() {
        shipboard.placePiece(3, 2, new Cabins("", 2, 2, 2, 2, 2, ""));
        shipboard.placePiece(3, 3, new CargoHolds("", 3, 3, 3, 3, 2, true, ""));
        shipboard.placePiece(1, 1, new Cannon("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(6, 6, new ShieldGenerator("", 3, 3, 3,3, ""));
        assertTrue(shipboard.checkEnginesOrientation());
    }

    @Test
    void checkEmptyTiles_emptyShip_returnsTrue() {
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_validEnginePlacement_returnsTrue() {
        shipboard.placePiece(3, 3, new Engine("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(5, 3, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(3, 4, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(2, 3, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_validDoubleEnginePlacement_returnsTrue() {
        shipboard.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(5, 3, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(3, 2, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(2, 3, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_invalidEnginePlacement_returnsFalse() {
        shipboard.placePiece(3, 3, new Engine("", 3, 3, 3, 3, 1, ""));
        shipboard.placePiece(4, 3, new Piece("", 3, 3,3, 3, ""));
        assertFalse(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_invalidDoubleEnginePlacement_returnsFalse() {
        shipboard.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(4, 3, new Piece("", 3, 3,3, 3, ""));
        assertFalse(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_validCannonPlacement_returnsTrue() {
        Cannon c = new Cannon("", 3, 3, 3, 3, 1, "");
        c.turnRight();
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(1, 3, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_validDoubleCannonPlacement_returnsTrue() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        dc.turnRight();
        shipboard.placePiece(3, 3, dc);
        shipboard.placePiece(1, 3, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_invalidCannonPlacement_returnsFalse() {
        Cannon c = new Cannon("", 3, 3, 3, 3, 1, "");
        c.turnRight();
        c.turnRight();
        shipboard.placePiece(3, 3, c);
        shipboard.placePiece(4, 3, new Piece("", 3, 3,3, 3, ""));
        assertFalse(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_invalidDoubleCannonPlacement_returnsFalse() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3, 3, 2, "");
        dc.turnLeft();
        shipboard.placePiece(3, 3, dc);
        shipboard.placePiece(3, 2, new Piece("", 3, 3,3, 3, ""));
        assertFalse(shipboard.checkEmptyTiles());
    }

    @Test
    void checkEmptyTiles_nonRelevantPiecesOnly_returnsTrue() {
        shipboard.placePiece(1, 1, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(1, 2, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(1, 3, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(2, 1, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(2, 2, new Piece("", 3, 3,3, 3, ""));
        shipboard.placePiece(2, 3, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.checkEmptyTiles());
    }

    @Test
    void isFull_allUsableTilesFilled_returnsTrue() {
        shipboard.initializeShipboard2();
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                shipboard.placePiece(i, j, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.isFull());
    }

    @Test
    void isFull_someUsableTilesEmpty_returnsFalse() {
        shipboard.initializeShipboard2();
        for(int i=0; i<3; i++)
            for(int j=2; j<4; j++)
                if(shipboard.getShip()[i][j].getUsable())
                    shipboard.placePiece(i, j, new Piece("", 3, 3,3, 3, ""));
        assertFalse(shipboard.isFull());
    }

    @Test
    void isFull_onlyUnusableTilesEmpty_returnsTrue() {
        shipboard.initializeShipboard2();
        for(int i=0; i<7; i++)
            for(int j=0; j<9; j++)
                if(shipboard.getShip()[i][j].getUsable())
                    shipboard.placePiece(i, j, new Piece("", 3, 3,3, 3, ""));
        assertTrue(shipboard.isFull());
    }

    @Test
    void isFull_noPiecesPlaced_returnsFalse() {
        shipboard.initializeShipboard2();
        assertFalse(shipboard.isFull());
    }

    @Test
    void placePiece_placesGenericPieceCorrectly() {
        Piece piece = new Piece("", 3, 3, 3, 3, "");
        shipboard.placePiece(3, 3, piece);
        assertFalse(shipboard.getShip()[3][3].getPlacedPiece().isEmpty());
        assertEquals(piece, shipboard.getShip()[3][3].getPlacedPiece());
    }

    @Test
    void placePiece_placesBatteryComponent_updatesBatteryCount() {
        BatteryComponent bc = new BatteryComponent("", 3, 3, 3, 3, 3, "");
        shipboard.placePiece(3, 3, bc);
        shipboard.placePiece(3, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(3, 1, new BatteryComponent("", 3, 3, 3, 3, 0, ""));
        assertEquals(5, shipboard.getNumTotBatteries());
    }

    @Test
    void placePiece_placesShieldGenerator_updatesCorrectSidesNorth() {
        shipboard.placePiece(3, 3, new ShieldGenerator("", 3, 3,3, 3, ""));
        assertTrue(shipboard.getProtectedEast());
        assertTrue(shipboard.getProtectedNorth());
        assertFalse(shipboard.getProtectedSouth());
        assertFalse(shipboard.getProtectedWest());
    }

    @Test
    void placePiece_placesShieldGenerator_updatesCorrectSidesEast() {
        ShieldGenerator s = new ShieldGenerator("", 3, 3,3, 3, "");
        s.turnRight();
        shipboard.placePiece(3, 3, s);
        assertTrue(shipboard.getProtectedEast());
        assertTrue(shipboard.getProtectedSouth());
        assertFalse(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedNorth());
    }

    @Test
    void placePiece_placesShieldGenerator_updatesCorrectSidesSouth() {
        ShieldGenerator s = new ShieldGenerator("", 3, 3,3, 3, "");
        s.turnRight();
        s.turnRight();
        shipboard.placePiece(3, 3, s);
        assertTrue(shipboard.getProtectedSouth());
        assertTrue(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedNorth());
        assertFalse(shipboard.getProtectedEast());
    }

    @Test
    void placePiece_placesShieldGenerator_updatesCorrectSidesWest() {
        ShieldGenerator s = new ShieldGenerator("", 3, 3,3, 3, "");
        s.turnLeft();
        shipboard.placePiece(3, 3, s);
        assertTrue(shipboard.getProtectedNorth());
        assertTrue(shipboard.getProtectedWest());
        assertFalse(shipboard.getProtectedEast());
        assertFalse(shipboard.getProtectedSouth());
    }

    @Test
    void compatible_sameNonZeroConnectors_returnsTrue() {
        assertTrue(shipboard.compatible(1, 1));
        assertTrue(shipboard.compatible(2, 2));
        assertTrue(shipboard.compatible(3, 3));
    }

    @Test
    void compatible_zeroConnectors_returnsFalse() {
        assertTrue(shipboard.compatible(0, 0));
        assertFalse(shipboard.compatible(0, 1));
        assertFalse(shipboard.compatible(2, 0));
    }

    @Test
    void compatible_validPairsWith3_returnsTrue() {
        assertTrue(shipboard.compatible(1, 3));
        assertTrue(shipboard.compatible(3, 1));
        assertTrue(shipboard.compatible(2, 3));
        assertTrue(shipboard.compatible(3, 2));
    }

    @Test
    void compatible_incompatiblePairs_returnsFalse() {
        assertFalse(shipboard.compatible(1, 2));
        assertFalse(shipboard.compatible(2, 1));
        assertFalse(shipboard.compatible(1, 0));
        assertFalse(shipboard.compatible(3, 0));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInSameRow() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        shipboard.placePiece(3, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInPreviousRow() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnLeft();
        shipboard.placePiece(2, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.WEST, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInNextRow() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        shipboard.placePiece(4, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns0_whenOrientationDoesNotMatch() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        shipboard.placePiece(3, 3, dc);
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.WEST, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns0_whenNoDoubleCannonPresent() {
        DoubleCannon dc1 = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc1.turnLeft();
        shipboard.placePiece(1, 3, dc1);
        DoubleCannon dc2 = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc2.turnLeft();
        shipboard.placePiece(5, 3, dc2);
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.WEST, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_ignoresNonDoubleCannonPieces() {
        Cannon c = new Cannon("", 3, 3, 3,3, 1, "");
        c.turnRight();
        shipboard.placePiece(3, 3, c);
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInSameRow() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnRight();
        shipboard.placePiece(3, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInPreviousRow() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnRight();
        shipboard.placePiece(2, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenFoundInNextRow() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnRight();
        shipboard.placePiece(4, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns0_whenOrientationDoesNotMatch() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnLeft();
        shipboard.placePiece(3, 3, c);
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns0_whenOnlyDoubleCannonPresent() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        shipboard.placePiece(3, 3, dc);
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns0_whenNoCannonPresent() {
        Cannon c1 = new Cannon("", 3, 3, 3,3, 2, "");
        c1.turnLeft();
        shipboard.placePiece(1, 3, c1);
        Cannon c2 = new Cannon("", 3, 3, 3,3, 2, "");
        c2.turnLeft();
        shipboard.placePiece(5, 3, c2);
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.WEST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_ignoresNonSingleCannonPieces() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 1, "");
        dc.turnRight();
        shipboard.placePiece(3, 3, dc);
        shipboard.placePiece(3, 4, new Piece("", 2, 2, 2, 2, ""));
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenRowIsLessThan1() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnRight();
        shipboard.placePiece(1, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.EAST, 0));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection_returns1_whenRowIsGreaterThan5() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnLeft();
        shipboard.placePiece(5, 2, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificOrAdjacentRowAndPointsTowardSpecificDirection(Coordinate.WEST, 6));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenFoundWithCorrectOrientation() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        shipboard.placePiece(3, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenOrientationDoesNotMatch() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        shipboard.placePiece(3, 3, dc);
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenOnlySingleCannonsPresent() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        shipboard.placePiece(3, 3, c);
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenNoCannonsPresent() {
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertEquals(0, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenFoundAtFirstRow() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        dc.turnRight();
        shipboard.placePiece(1, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenFoundAtLastRow() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        dc.turnRight();
        dc.turnRight();
        shipboard.placePiece(6, 3, dc);
        assertEquals(1, shipboard.getIfDoubleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenSingleCannonWithCorrectOrientationIsPresent() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        shipboard.placePiece(3, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenCannonOrientationDoesNotMatch() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnLeft();
        c.turnLeft();
        shipboard.placePiece(3, 3, c);
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenOnlyDoubleCannonsArePresent() {
        DoubleCannon dc = new DoubleCannon("", 3, 3, 3,3, 2, "");
        shipboard.placePiece(3, 3, dc);
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns0_whenNoCannonsPresent() {
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
        shipboard.placePiece(3, 3, new Piece("", 2, 2, 2, 2, ""));
        assertEquals(0, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenColumnIndexIsOutOfBoundsLow() {
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 0));
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, -2));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenColumnIndexIsOutOfBoundsHigh() {
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 8));
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.NORTH, 10));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenCannonIsAtFirstRowOfColumn() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnLeft();
        c.turnLeft();
        shipboard.placePiece(1, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection_returns1_whenCannonIsAtLastRowOfColumn() {
        Cannon c = new Cannon("", 3, 3, 3,3, 2, "");
        c.turnLeft();
        c.turnLeft();
        shipboard.placePiece(6, 3, c);
        assertEquals(1, shipboard.getIfSingleCannonIsPresentInSpecificColumAndPointsTowardSpecificDirection(Coordinate.SOUTH, 3));
    }

    @Test
    void getNickname_returnsCorrectNickname() {
        Shipboard shipboard = new Shipboard();
        String nickname = "player";
        shipboard.setNickname(nickname);
        assertEquals("player", shipboard.getNickname());
    }

    @Test
    void setCentralHousingUnit_placesDefaultUnitWhenColorIsNull() {
        Shipboard shipboard = new Shipboard();
        shipboard.ship = new Slot[7][9];
        for (int i = 0; i < 7; i++)
            for (int j = 0; j < 9; j++)
                shipboard.ship[i][j] = new Slot(null, true);

        shipboard.setCentralHousingUnit();

        Piece placed = shipboard.ship[3][4].getPlacedPiece();
        assertTrue(placed.isPresent());
        assertInstanceOf(CentralHousingUnit.class, placed.get());
    }

    @Test
    void setCentralHousingUnit_placesCorrectUnitForBlue() {
        shipboard.initializeShipboard2();
        shipboard.setColor("blue");
        shipboard.setCentralHousingUnit();
        assertEquals("/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing2.jpg", shipboard.getShip()[3][4].getPlacedPiece().getImagePath());
        shipboard.setColor("green");
        shipboard.setCentralHousingUnit();
        assertEquals("/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing1.jpg", shipboard.getShip()[3][4].getPlacedPiece().getImagePath());
        shipboard.setColor("yellow");
        shipboard.setCentralHousingUnit();
        assertEquals("/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralhousing4.jpg", shipboard.getShip()[3][4].getPlacedPiece().getImagePath());
        shipboard.setColor("red");
        shipboard.setCentralHousingUnit();
        assertEquals("/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing3.jpg", shipboard.getShip()[3][4].getPlacedPiece().getImagePath());
        shipboard.setColor(null);
        shipboard.setCentralHousingUnit();
        assertEquals("/it/polimi/ingsw/galaxytrucker/Pieces/CentralHousingUnit/centralHousing1.jpg", shipboard.getShip()[3][4].getPlacedPiece().getImagePath());

    }

    @Test
    void isProtectedDirection_returnsFalse_whenNoBatteries() throws Exception {
        Shipboard shipboard = new Shipboard();
        shipboard.setNumTotBatteries(0);
        shipboard.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        assertFalse(shipboard.isProtectedDirection(Coordinate.NORTH));
    }

    @Test
    void isProtectedDirection_returnsTrue_whenProtectedNorthAndHasBattery() throws Exception {
        Shipboard shipboard = new Shipboard();
        shipboard.setNumTotBatteries(1);
        shipboard.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        assertTrue(shipboard.isProtectedDirection(Coordinate.NORTH));
    }

    @Test
    void isProtectedDirection_returnsFalse_whenNotProtectedSouthButHasBattery() throws Exception {
        Shipboard shipboard = new Shipboard();
        shipboard.setNumTotBatteries(1);
        shipboard.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        assertFalse(shipboard.isProtectedDirection(Coordinate.SOUTH));
    }

    @Test
    void isProtectedDirection_returnsTrue_whenProtectedEast() throws Exception {
        Shipboard shipboard = new Shipboard();
        shipboard.setNumTotBatteries(1);
        shipboard.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        assertTrue(shipboard.isProtectedDirection(Coordinate.EAST));
    }

    @Test
    void isProtectedDirection_returnsTrue_whenProtectedWest() throws Exception {
        Shipboard shipboard = new Shipboard();
        shipboard.setNumTotBatteries(1);
        ShieldGenerator shield = new ShieldGenerator("", 3, 3, 3, 3, "");
        shield.turnLeft();
        shipboard.placePiece(3, 3, shield);
        assertTrue(shipboard.isProtectedDirection(Coordinate.WEST));
    }
}