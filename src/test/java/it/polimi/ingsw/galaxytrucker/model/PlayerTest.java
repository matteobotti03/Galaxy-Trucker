package it.polimi.ingsw.galaxytrucker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    private Player player;
    private Shipboard shipboard;



    @BeforeEach
    void setUp() {
        shipboard = new Shipboard();
        player = new Player("TestPlayer", shipboard);
    }

    @Test
    void testGetName() {
        assertEquals("TestPlayer", player.getName());
    }

    @Test
    void testInitialCredits() {
        assertEquals(0, player.getTotCredits());
        assertEquals(0, player.getLastCredits());
    }

    @Test
    void testAddCredits() {
        player.addCredits(23);
        assertEquals(23, player.getTotCredits());
        assertEquals(10, player.getLastCredits());
    }

    @Test
    void testSetTotCredits() {
        player.setTotCredits(4);
        assertEquals(4, player.getTotCredits());
    }



    @Test
    void testFirstPiecePlaced() {
        assertFalse(player.isFirstPiecePlaced());
        player.setFirstPiecePlaced(true);
        assertTrue(player.isFirstPiecePlaced());
    }

    @Test
    void testConnectedStatus() {
        assertTrue(player.isConnected());
        player.setConnected(false);
        assertFalse(player.isConnected());
    }



    @Test
    void testPoints() {
        assertEquals(0, player.getPoints());
        player.setPoints(2);
        assertEquals(2, player.getPoints());
        player.addPoints(3);
        assertEquals(5, player.getPoints());
    }



    @Test
    void testShipCompleted() {
        assertFalse(player.isShipCompleted());
        player.setShipCompleted(true);
        assertTrue(player.isShipCompleted());
    }

    @Test
    void toString_returnsCorrectFormat() {
        player.setPoints(42);
        assertEquals("Player name: TestPlayer\nPoints: 42\n", player.toString());
    }

    @Test
    void setPlaceholder_setsCorrectValue() {
        player.setPlaceholder("player's placeHolder");
        assertEquals("player's placeHolder", player.getPlaceholder());
    }

    @Test
    void getPlaceholder_returnsNullByDefault() {
        assertNull(player.getPlaceholder());
    }

}