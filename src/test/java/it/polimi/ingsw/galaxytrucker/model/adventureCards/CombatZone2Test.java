package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CombatZone2Test {

    private CombatZone2 combatZone2;
    private Shipboard shipboard;
    private Shipboard shipboard2;
    private Shipboard shipboard3;
    private FlightBoard flightBoard;
    private Player player;
    private Player player2;
    private Player player3;
    ArrayList<Player> playerList = new ArrayList<>();


    @BeforeEach
    void setUp() {
        List<CannonFire> cannonFireList1 = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList1.add(cf1);
        CannonFire cf2 = new CannonFire(false, Coordinate.WEST);
        cannonFireList1.add(cf2);
        CannonFire cf3 = new CannonFire(false, Coordinate.EAST);
        cannonFireList1.add(cf3);
        CannonFire cf4 = new CannonFire(true, Coordinate.SOUTH);
        cannonFireList1.add(cf4);
        combatZone2 = new CombatZone2("Combat Zone 2", 4, 3, cannonFireList1, "");
        shipboard = new Shipboard();
        shipboard2 = new Shipboard();
        shipboard3 = new Shipboard();
        player = new Player("Player1", shipboard);
        player2 = new Player("Player2", shipboard2);
        player3 = new Player("Player3", shipboard3);
        playerList.add(player);
        playerList.add(player2);
        playerList.add(player3);
        flightBoard = new FlightBoard(24);
        flightBoard.addNewPlayer(player);
        flightBoard.addNewPlayer(player2);
        flightBoard.addNewPlayer(player3);



    }



    @Test
    void decrementCrewStillToLose_decrementsCorrectly() {
        assertEquals(3, combatZone2.getGoodsBlockToRemove());
        combatZone2.decrementGoodsBlockToRemove();
        assertEquals(2, combatZone2.getGoodsBlockToRemove());
    }

    @Test
    void testRemoveBatteriesSuccess() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );


        boolean result = combatZone2.removeBatteriesForShield(player, 3, 3);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());


    }

    @Test
    void testRemoveBatteriesSuccess2() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );


        boolean result = combatZone2.removeBatteriesForShield(player, 3, 3);

        assertTrue(result);
        assertEquals(1, battery.getNumBatteries());

        result = combatZone2.removeBatteriesForShield(player, 3, 3);

        assertTrue(result);
        assertEquals(0, battery.getNumBatteries());


    }



    @Test
    void testRemoveBatteriesFailsOnInsufficientBatteries() {
        BatteryComponent battery = new BatteryComponent("BatteryComponent", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( battery );

        battery.removeBatteries(2);




        boolean result = combatZone2.removeBatteriesForShield(player, 3, 3);

        assertEquals(0, battery.getNumBatteries());
        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithNonBatteryComponent(){
        Engine engine = new Engine("Engine", 2,2,2,2,2, "");
        shipboard.getShip()[3][3].setPlacedPiece( engine );



        boolean result = combatZone2.removeBatteriesForShield(player, 3, 3);


        assertFalse(result);
    }



    @Test
    void testRemoveBatteriesWithEmptySlot(){


        boolean result = combatZone2.removeBatteriesForShield(player, 3, 3);


        assertFalse(result);
    }


    @Test
    public void testRemoveBatteries_Valid() {
        BatteryComponent batteryComponent = new BatteryComponent("Battery Component 1", 3, 3, 3, 3, 3, "");
        shipboard.placePiece(2, 2, batteryComponent);
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        boolean result = combatZone2.removeBatteries(player, 2, 2, 1);
        assertTrue(result);
        assertEquals(2, batteryComponent.getNumBatteries());
    }







    @Test
    public void testGetMinCrewShip_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        player.getShipboard().setNumTotAstronauts(1);
        player2.getShipboard().setNumTotAstronauts(1);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[2]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinCrewShip(flightBoard));
    }

    @Test
    public void testGetMinCrewShip_no_tie() {
        FlightBoard flightBoard = new FlightBoard(18);
        player.getShipboard().setNumTotAstronauts(1);
        player2.getShipboard().setNumTotAstronauts(3);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[1]);
        player2.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[3]);
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinCrewShip(flightBoard));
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
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinEnginePowerShip(flightBoard));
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
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinEnginePowerShip(flightBoard));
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
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinFirePowerShip(flightBoard));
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
        combatZone2.initializeCombatZonePlayerListForTest(playerList);
        assertEquals(player, combatZone2.getMinFirePowerShip(flightBoard));
    }




    @Test
    void testRemoveGoodsBlock_invalidPiece() {
        Engine engine = new Engine("Engine 1", 1, 2, 3, 2, 1, "");
        player.getShipboard().getShip()[4][4].setPlacedPiece(engine);
        boolean result = combatZone2.minEnginePowerShipPunishment(player, 4, 4, 0);

        assertFalse(result);
        assertEquals(3, combatZone2.getGoodsBlockToRemove());

    }


    @Test
    void testDecrementGoodsBlockToRemove() {
        GoodsBlock block1 = new GoodsBlock(2);
        CargoHolds normalHold = new CargoHolds("Normal", 1, 1, 0, 0, 3, false, "");
        normalHold.loadGoodsBlockAnyway(block1, 0);
        player.getShipboard().getShip()[5][5].setPlacedPiece(normalHold);

        boolean result = combatZone2.minEnginePowerShipPunishment(player, 5, 5, 0);

        assertTrue(result);
        assertEquals(2, combatZone2.getGoodsBlockToRemove());
    }


    @Test
    void testRemoveGoodsBlock_invalidIndex() {
        CargoHolds normalHold = new CargoHolds("Normal", 1, 1, 0, 0, 3, false, "");
        player.getShipboard().getShip()[5][5].setPlacedPiece(normalHold);

        boolean result = combatZone2.minEnginePowerShipPunishment(player, 5, 5, 0);

        assertFalse(result);
        assertEquals(3, combatZone2.getGoodsBlockToRemove());
    }



    @Test
    public void testFireHit_North_HitsPiece() {
        Cannon cannon1 = new Cannon("Cannon 1", 3, 3, 3, 3, 1, "");
        Cannon cannon2 = new Cannon("Cannon 2", 3, 3, 3, 3, 1, "");
        Cannon cannon3 = new Cannon("Cannon 3", 3, 3, 3, 3, 1, "");
        shipboard.getShip()[4][5].setPlacedPiece(cannon1);
        shipboard.getShip()[4][4].setPlacedPiece(cannon2);
        shipboard.getShip()[5][4].setPlacedPiece(cannon3);
        combatZone2.setDiceResult(4);
        assertEquals(Coordinate.NORTH, combatZone2.getCannonFireList().get(0).getDirection());
        combatZone2.minCrewMemberShipPunishment(player, false);
        assertFalse(shipboard.getShip()[5][4].getPlacedPiece().isEmpty());
        assertFalse(shipboard.getShip()[4][5].getPlacedPiece().isEmpty());
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isEmpty());

    }



    @Test
    public void testFireHit_ProtectedShip() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        combatZone2.setDiceResult(4);
        combatZone2.minCrewMemberShipPunishment(player, true);
        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_minCrewMemberShipPunishment_south_hitsPiece() {
        shipboard.placePiece(3,4, new Piece("", 3, 3, 3, 3, ""));
        shipboard.placePiece(4,4, new Piece("", 3, 3, 3, 3, ""));
        List<CannonFire> fireList = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        CannonFire cf2 = new CannonFire(true, Coordinate.SOUTH);
        fireList.add(cf1);
        fireList.add(cf2);
        CombatZone2 cz2 = new CombatZone2("", 3, 3, fireList, "");
        cz2.setDiceResult(4);
        cz2.minCrewMemberShipPunishment(player, false);
        assertTrue(shipboard.getShip()[4][4].getPlacedPiece().isEmpty());
        cz2.minCrewMemberShipPunishment(player, false);
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    void test_minCrewMemberShipPunishment_east_hitsPiece() {
        shipboard.placePiece(3,4, new Piece("", 3, 3, 3, 3, ""));
        shipboard.placePiece(3,5, new Piece("", 3, 3, 3, 3, ""));
        List<CannonFire> fireList = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.EAST);
        CannonFire cf2 = new CannonFire(true, Coordinate.EAST);
        fireList.add(cf1);
        fireList.add(cf2);
        CombatZone2 cz2 = new CombatZone2("", 3, 3, fireList, "");
        cz2.setDiceResult(3);
        cz2.minCrewMemberShipPunishment(player, false);
        assertTrue(shipboard.getShip()[3][5].getPlacedPiece().isEmpty());
        cz2.minCrewMemberShipPunishment(player, false);
        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
    }

    @Test
    public void testFireHit_AllDirections() {
        // NORTH
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[4][3].setPlacedPiece(cannon2);

        combatZone2.setDiceResult(4);
        combatZone2.minCrewMemberShipPunishment(player, false);
        combatZone2.minCrewMemberShipPunishment(player, false);
        combatZone2.setDiceResult(3);

        assertTrue(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
        assertTrue(shipboard.getShip()[4][3].getPlacedPiece().isEmpty());
    }

    @Test
    void testFireHit_doesNotHitWhenShipProtected() {
        Cannon cannon1 = new Cannon("Cannon 1", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[3][4].setPlacedPiece(cannon1);
        Cannon cannon2 = new Cannon("Cannon 2", 1, 0, 1, 0, 1, "");
        shipboard.getShip()[4][3].setPlacedPiece(cannon2);


        combatZone2.minCrewMemberShipPunishment(player, true);

        assertFalse(shipboard.getShip()[3][4].getPlacedPiece().isEmpty());
        assertFalse(shipboard.getShip()[4][3].getPlacedPiece().isEmpty());
    }

    @Test
    void test_minFirePowerShipPunishment() {
        Shipboard shipboard = new Shipboard();
        Player loser = new Player("testPlayer", shipboard);
        shipboard.getRocket().setTotFlightDays(5);
        combatZone2.minFirePowerShipPunishment(loser, new FlightBoard(18));
        assertEquals(1, shipboard.getRocket().getTotFlightDays());
    }

    @Test
    void test_getCannonFireIndex() {
        assertEquals(0, combatZone2.getCannonFireIndex());
        combatZone2.incrementFireIndex();
        assertEquals(1, combatZone2.getCannonFireIndex());
    }

    @Test
    void test_getFlightDays() {
        assertEquals(4, combatZone2.getFlightDays());
    }

    @Test
    void test_getLostBlocks() {
        assertEquals(3, combatZone2.getLostBlocks());
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        combatZone2.accept(visitor, message);
        verify(visitor).visit(combatZone2, message);
    }
}