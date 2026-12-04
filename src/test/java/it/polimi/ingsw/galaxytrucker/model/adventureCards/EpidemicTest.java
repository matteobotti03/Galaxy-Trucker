package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.pieces.AlienAddOns;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class EpidemicTest {

    private Epidemic epidemic;
    private Shipboard shipboard;
    private Player player;
    private Cabins c1, c2, c3, c4, c5, c6;
    private AlienAddOns alienAddOns;

    @BeforeEach
    public void setup() {
        epidemic = new Epidemic("Epidemic", "");
        shipboard = new Shipboard();
        c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c2 = new Cabins("Cabin 2", 0, 0, 1, 0, 2, "");
        c3 = new Cabins("Cabin 3", 0, 0, 0, 1, 2, "");
        c4 = new Cabins("", 3, 3, 3, 3, 2, "");
        c5 = new Cabins("", 3, 3, 3, 3, 2, "");
        c6 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        c4.setCabinWithAstronauts();
        c5.setCabinWithAstronauts();
        c6.setCabinWithAstronauts();
        alienAddOns = new AlienAddOns("AlienAddOns Purple", 1, 3, 2 ,1, Color.PURPLE, "");
        shipboard.getShip()[5][2].setPlacedPiece(c1);
        shipboard.getShip()[2][4].setPlacedPiece(c2);
        shipboard.getShip()[2][5].setPlacedPiece(c3);
        shipboard.getShip()[2][6].setPlacedPiece(alienAddOns);
        c3.setAlienType(Color.PURPLE);
        player = new Player("Player", shipboard);



    }

    @Test
    public void testCabinWithAstronautAndAliens() throws InsufficientAstronautsException {
        epidemic.resolve(shipboard);
        assertEquals(2, c1.getNumAstronauts());
        assertEquals(1, c2.getNumAstronauts());
        assertEquals(0, c3.getNumAstronauts());
        assertFalse(c3.getAlienType().isPresent());

    }



    @Test
    public void testNotConnectedCabinsPreserveAstronauts() throws InsufficientAstronautsException {
        c1.turnLeft();
        assertEquals(2, c1.getNumAstronauts());
        assertEquals(2, c2.getNumAstronauts());
        assertTrue(c3.getAlienType().isPresent());

    }

    @Test
    void testAccept() {
        Message m = new GenericMessage("some message");
        ResolveVisitor rv = new ResolveVisitor(new Game(2), new Player("", new Shipboard()), new GameController(2));
        epidemic.accept(rv, m);
    }

    @Test
    void connectedNorth_true() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertTrue(epidemic.connectedNorth(shipboard, 3, 4));
    }

    @Test
    void connectedNorth_false() {
        shipboard.placePiece(4, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertFalse(epidemic.connectedNorth(shipboard, 4, 4));
    }

    @Test
    void connectedSouth_true() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertTrue(epidemic.connectedSouth(shipboard, 2, 4));
    }

    @Test
    void connectedSouth_false() {
        shipboard.placePiece(4, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(2, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertFalse(epidemic.connectedSouth(shipboard, 2, 4));
    }

    @Test
    void connectedEast_true() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(3, 5, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertTrue(epidemic.connectedEast(shipboard, 3, 4));
    }

    @Test
    void connectedEast_false() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(3, 6, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertFalse(epidemic.connectedEast(shipboard, 3, 4));
    }

    @Test
    void connectedWest_true() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(3, 5, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertTrue(epidemic.connectedWest(shipboard, 3, 5));
    }

    @Test
    void connectedWest_false() {
        shipboard.placePiece(3, 4, new Cabins("", 3, 3, 3, 3, 2, ""));
        shipboard.placePiece(3, 6, new Cabins("", 3, 3, 3, 3, 2, ""));
        assertFalse(epidemic.connectedWest(shipboard, 3, 6));
    }

    @Test
    void test_accept() throws InsufficientAstronautsException {
        Visitor visitor = mock(Visitor.class);
        Message message = mock(Message.class);
        epidemic.accept(visitor, message);
        verify(visitor).visit(epidemic, message);
    }
}
