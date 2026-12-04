package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cannon;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class StarDustTest {

    private StarDust starDust;
    private Player player;
    private Shipboard shipboard;
    private FlightBoard flightBoard;

    @BeforeEach
    void setUp() {
        starDust = new StarDust("Star Dust", "");
        shipboard = new Shipboard();
        player = new Player("TestPlayer", shipboard);
        flightBoard = new FlightBoard(24);
        flightBoard.addNewPlayer(player);
        player.getShipboard().getRocket().setCurrentPosition(flightBoard.getPath()[15]);
        player.getShipboard().getRocket().setTotFlightDays(15);
        flightBoard.getPath()[15].setOccupied();
    }

    @Test
    void testConstructor() {
        assertEquals("Star Dust", starDust.getName());
    }

    @Test
    void testResolve_withNoExposedConnectors() {
        starDust.resolve(flightBoard, player);
        assertEquals(flightBoard.getPath()[15], player.getShipboard().getRocket().getCurrentPosition());
        assertTrue(flightBoard.getPath()[15].isOccupied());
        assertEquals(15, player.getShipboard().getRocket().getTotFlightDays());
    }

    @Test
    void testResolve_withExposedConnectors() {
        // Simula dei connettori esposti sovrascrivendo il metodo nel Shipboard
        Cannon cannon1 = new Cannon("Cannon 1", 1, 3, 1, 2, 1, "");
        Cannon cannon2 = new Cannon("Cannon 2", 1, 2, 3, 1, 1, "");
        Cannon cannon3 = new Cannon("Cannon 3", 3, 1, 1, 1, 1, "");
        shipboard.getShip()[4][5].setPlacedPiece(cannon1);
        shipboard.getShip()[4][6].setPlacedPiece(cannon2);
        shipboard.getShip()[4][7].setPlacedPiece(cannon3);

        starDust.resolve(flightBoard, player);
        assertEquals(8, player.getShipboard().countExposedConnectors());
        assertEquals(7, player.getShipboard().getRocket().getCurrentPosition().getNum());
        assertEquals(flightBoard.getPath()[7], player.getShipboard().getRocket().getCurrentPosition());
        assertTrue(flightBoard.getPath()[7].isOccupied());
        assertEquals(7, player.getShipboard().getRocket().getTotFlightDays());
        assertFalse(flightBoard.getPath()[15].isOccupied());

    }

    @Test
    void testAccept() {
        Message m = new GenericMessage("some message");
        ResolveVisitor rv = new ResolveVisitor(new Game(2), new Player("", new Shipboard()), new GameController(2));
        starDust.accept(rv, m);
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        starDust.accept(visitor, message);
        verify(visitor).visit(starDust, message);
    }
}
