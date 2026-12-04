package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuiReferenceMessageResponseTest {
    @Test
    void constructor_setsFieldsCorrectly() {
        Shipboard shipboard = new Shipboard();
        Integer credits = 42;
        GuiReferenceMessageResponse response = new GuiReferenceMessageResponse(shipboard, credits);
        assertEquals(Server.SERVER_NAME, response.getSender());
        assertEquals(MessageType.GUI_REFERENCE, response.getType());
        assertNull(response.getLobbyId());
        assertEquals(shipboard, response.getShipboard());
        assertEquals(credits, response.getCredits());
    }

    @Test
    void getShipboard_returnsCorrectObject() {
        Shipboard shipboard = new Shipboard();
        GuiReferenceMessageResponse response = new GuiReferenceMessageResponse(shipboard, 10);
        assertSame(shipboard, response.getShipboard());
    }

    @Test
    void getCredits_returnsCorrectValue() {
        GuiReferenceMessageResponse response = new GuiReferenceMessageResponse(new Shipboard(), 88);
        assertEquals(88, response.getCredits());
    }
}