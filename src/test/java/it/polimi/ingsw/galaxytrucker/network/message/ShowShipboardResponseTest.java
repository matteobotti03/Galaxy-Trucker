package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowShipboardResponseTest {
    @Test
    void constructor_initializesFieldsCorrectly() {
        Shipboard shipboard = new Shipboard();
        Integer credits = 10;
        Integer lastCredit = 3;
        ShowShipboardResponse response = new ShowShipboardResponse(shipboard, credits, lastCredit);
        assertEquals(shipboard, response.getShipboard());
        assertEquals(credits, response.getCredits());
        assertEquals(lastCredit, response.getLastCredit());
    }

    @Test
    void constructor_setsCorrectSenderAndMessageType() {
        ShowShipboardResponse response = new ShowShipboardResponse(new Shipboard(), 5, 1);
        assertEquals(Server.SERVER_NAME, response.getSender());
        assertEquals(MessageType.SHOW_SHIPBOARD_RESPONSE, response.getType());
    }
}