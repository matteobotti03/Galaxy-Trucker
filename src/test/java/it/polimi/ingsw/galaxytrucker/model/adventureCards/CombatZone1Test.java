package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CombatZone1Test {

    private Player player;
    private Shipboard shipboard;
    private CombatZone1 combatZone1;
    private Player player2;
    private Shipboard shipboard2;
    private List<Player> playerList;

    @BeforeEach
    void setup() {
        List<CannonFire> fireList = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        CannonFire cf2 = new CannonFire(true, Coordinate.SOUTH);
        fireList.add(cf1);
        fireList.add(cf2);
        shipboard = new Shipboard();
        player = new Player("testPlayer", shipboard);
        shipboard2 = new Shipboard();
        player2 = new Player("testPlayer2", shipboard2);
        combatZone1 = new CombatZone1("cz1", 3, 3, fireList, "");
        playerList = new ArrayList<>();
        playerList.add(player);
        playerList.add(player2);
    }

    @Test
    public void testRemoveBatteries_Valid() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 3, 3, 3, 3, 3, "");
        shipboard.placePiece(2, 2, batteryComponent);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        boolean result = combatZone1.removeBatteries(player, 2, 2, 1);
        assertTrue(result);
        assertEquals(2, batteryComponent.getNumBatteries());
    }


    @Test
    public void testRemoveBatteriesForShield_Valid() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 1, 0, 1, 0, 2, "");
        shipboard.getShip()[3][3].setPlacedPiece(batteryComponent);
        assertTrue(combatZone1.removeBatteriesForShield(player, 3, 3));
        assertEquals(1, batteryComponent.getNumBatteries());
    }



    @Test
    public void testRemoveBatteriesForShield_NotBattery() {
        Cannon cannon = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][3].setPlacedPiece(cannon);
        assertFalse(combatZone1.removeBatteriesForShield(player, 3, 3));
    }



    @Test
    public void testRemoveBatteriesForShield_EmptyCell() {
        assertFalse(combatZone1.removeBatteriesForShield(player, 0, 0));
    }


    @Test
    public void testGetMinCrewShip_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        player.getShipboard().setNumTotAstronauts(1);
        player2.getShipboard().setNumTotAstronauts(1);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinCrewShip(flightBoard));
    }

    @Test
    public void testGetMinCrewShip_no_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        player.getShipboard().setNumTotAstronauts(1);
        player2.getShipboard().setNumTotAstronauts(3);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinCrewShip(flightBoard));
    }

    @Test
    public void testGetMinEnginePowerShip_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        Engine engine1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine engine2 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(1, 1, engine1);
        shipboard2.placePiece(1, 1, engine2);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinEnginePowerShip(flightBoard));
    }

    @Test
    public void testGetMinEnginePowerShip_no_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        Engine engine1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine engine2 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine engine3 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(1, 1, engine1);
        shipboard2.placePiece(1, 1, engine2);
        shipboard2.placePiece(1, 2, engine3);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinEnginePowerShip(flightBoard));
    }

    @Test
    public void testGetMinFirePowerShip_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        Cannon cannon1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon cannon2 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(1, 1, cannon1);
        shipboard2.placePiece(1, 1, cannon2);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinFirePowerShip(flightBoard));
    }

    @Test
    public void testGetMinFirePowerShip_no_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        Cannon cannon1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon cannon2 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon cannon3 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard.placePiece(1, 1, cannon1);
        shipboard2.placePiece(1, 1, cannon2);
        shipboard2.placePiece(1, 2, cannon3);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        combatZone1.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone1.getMinFirePowerShip(flightBoard));
    }


    @Test
    void minEngineShipPunishment_onEmptySlot_doesNothing() {
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        combatZone1.minEnginePowerShipPunishment(player, 2, 2, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, combatZone1.getCrewStillToLose());
    }


    @Test
    void minEngineShipPunishment_onNonCabinPiece_doesNothing() {
        Cannon cannon = new Cannon("Cannon", 1, 1, 2, 0, 1, "");
        shipboard.getShip()[2][2].setPlacedPiece(cannon);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        combatZone1.minEnginePowerShipPunishment(player, 2, 2, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, combatZone1.getCrewStillToLose());
    }

    @Test
    void minEngineShipPunishment_withInsufficientAstronauts_fromCabin_doesNothing() {
        Cabins cabin = new Cabins("Cabin", 1, 1, 3, 0, 2, ""); // Nessun astronauta
        shipboard.getShip()[3][3].setPlacedPiece(cabin);
        Cabins cabin2 = new Cabins("Cabin 2", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        combatZone1.minEnginePowerShipPunishment(player, 3, 3, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, combatZone1.getCrewStillToLose());
        assertEquals(0, cabin.getNumAstronauts());

    }



    @Test
    void minEngineShipPunishment_withInsufficientAstronauts_fromCentralHousingUnit_doesNothing() {
        CentralHousingUnit centralHousingUnit = new CentralHousingUnit("Central Housing Unit 1", 1, 1, 3, 0, 2, "");
        centralHousingUnit.removeAstronauts(2);

        player.getShipboard().getShip()[3][3].setPlacedPiece(centralHousingUnit);
        Cabins cabin2 = new Cabins("Cabin 1", 1, 1, 3, 0, 2, "");
        cabin2.setCabinWithAstronauts();
        player.getShipboard().getShip()[2][3].setPlacedPiece(cabin2);
        shipboard.setBrownAlien(true);
        shipboard.setPurpleAlien(true);

        combatZone1.minEnginePowerShipPunishment(player, 3, 3, 1);

        assertEquals(2, shipboard.getNumTotAstronauts());
        assertEquals(4, shipboard.getCrewNumber());
        assertEquals(3, combatZone1.getCrewStillToLose());
        assertEquals(0, centralHousingUnit.getNumAstronauts());

    }

    @Test
    void minEngineShipPunishment_fromCabin_removesAstronauts() {
        Shipboard shipboard = new Shipboard();
        Cabins cabins = new Cabins("", 3, 3, 3, 3 ,2, "");
        cabins.setCabinWithAstronauts();
        shipboard.placePiece(3, 3, cabins);
        Player loser = new Player("", shipboard);
        shipboard.setNumTotAstronauts(2);
        assertEquals(2, shipboard.getNumTotAstronauts());
        combatZone1.minEnginePowerShipPunishment(loser, 3, 3, 1);
        assertEquals(1, shipboard.getNumTotAstronauts());
        assertEquals(1, shipboard.getCrewNumber());
    }

    @Test
    void minEngineShipPunishment_fromCentralHousingUnit_removesAstronauts() {
        Shipboard shipboard = new Shipboard();
        CentralHousingUnit chu = new CentralHousingUnit("", 3, 3, 3, 3 ,2, "");
        shipboard.placePiece(3, 3, chu);
        Player loser = new Player("", shipboard);
        shipboard.setNumTotAstronauts(2);
        combatZone1.minEnginePowerShipPunishment(loser, 3, 3, 1);
        assertEquals(1, shipboard.getNumTotAstronauts());
        assertEquals(1, shipboard.getCrewNumber());
    }

    @Test
    void minEngineShipPunishment_fromCabin_removesBrownAlien() {
        Shipboard shipboard = new Shipboard();
        Cabins cabins = new Cabins("", 3, 3, 3, 3 ,2, "");
        cabins.setAlienType(Color.BROWN);
        shipboard.placePiece(3, 3, cabins);
        Player loser = new Player("", shipboard);
        combatZone1.minEnginePowerShipPunishment(loser, 3, 3, 1);
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertEquals(0, shipboard.getCrewNumber());
    }

    @Test
    void minEngineShipPunishment_fromCabin_removesPurpleAlien() {
        Shipboard shipboard = new Shipboard();
        Cabins cabins = new Cabins("", 3, 3, 3, 3 ,2, "");
        cabins.setAlienType(Color.PURPLE);
        shipboard.placePiece(3, 3, cabins);
        Player loser = new Player("", shipboard);
        combatZone1.minEnginePowerShipPunishment(loser, 3, 3, 1);
        assertEquals(0, shipboard.getNumTotAstronauts());
        assertEquals(0, shipboard.getCrewNumber());
    }


    @Test
    void decrementCrewStillToLose_decrementsCorrectly() {
        assertEquals(3, combatZone1.getCrewStillToLose());
        combatZone1.decrementCrewStillToLose();
        assertEquals(2, combatZone1.getCrewStillToLose());
    }


    @Test
    public void testMinFirePowerShipPunishment_ProtectedShip() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        combatZone1.setDiceResult(4);
        combatZone1.minFirePowerShipPunishment(player, true);
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
    }



    @Test
    public void testMinFirePowerShipPunishment_AllDirections() {
        // NORTH
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[4][3].setPlacedPiece(cannon2);

        combatZone1.setDiceResult(4);
        combatZone1.minFirePowerShipPunishment(player, false);
        combatZone1.minFirePowerShipPunishment(player, false);
        combatZone1.setDiceResult(3);
        combatZone1.minFirePowerShipPunishment(player, false);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
        assertTrue(shipboard.getShip()[4][3].getPlacedPiece().isEmpty());
    }

    @Test
    void testMinFirePowerShipPunishment_doesNotHitWhenShipProtected() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon2);

        Shipboard shipboard1 = shipboard;

        combatZone1.minFirePowerShipPunishment(player, true);

        assertEquals(shipboard1, shipboard);
    }

    @Test
    void test_getFlightDays() {
        assertEquals(3, combatZone1.getFlightDays());
    }

    @Test
    void test_getLostAstronauts() {
        assertEquals(3, combatZone1.getLostAstronauts());
    }

    @Test
    void test_getCannonFireList() {
        List<CannonFire> fireList = new ArrayList<>();
        CannonFire cf1 = new CannonFire(true, Coordinate.EAST);
        fireList.add(cf1);
        CannonFire cf2 = new CannonFire(false, Coordinate.EAST);
        fireList.add(cf2);
        CombatZone1 cz1 = new CombatZone1("", 1, 1, fireList, "");
        assertEquals(fireList, cz1.getCannonFireList());
    }

    @Test
    void test_getCombatZOnePlayerList() {
        List<Player> czpList = new ArrayList<>();
        Player p1 = new Player("", new Shipboard());
        Player p2 = new Player("", new Shipboard());
        Player p3 = new Player("", new Shipboard());
        czpList.add(p1);
        czpList.add(p2);
        czpList.add(p3);
        combatZone1.initializeCombatZonePlayerListForTest(czpList);
        assertEquals(3, combatZone1.getCombatZonePlayerList().size());
        assertEquals(czpList.get(1), combatZone1.getCombatZonePlayerList().get(1).getPlayer());
    }

    @Test
    void test_getCannonFireIndex() {
        assertEquals(0, combatZone1.getCannonFireIndex());
        combatZone1.incrementFireIndex();
        assertEquals(1, combatZone1.getCannonFireIndex());
    }

    @Test
    void test_minCrewShipPunishment() {
        Player player = new Player("", new Shipboard());
        FlightBoard flightBoard = new FlightBoard(18);
        player.getShipboard().getRocket().setTotFlightDays(5);
        combatZone1.minCrewShipPunishment(player, flightBoard);
        assertEquals(2, player.getShipboard().getRocket().getTotFlightDays());
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        combatZone1.accept(visitor, message);
        verify(visitor).visit(combatZone1, message);
    }
}
