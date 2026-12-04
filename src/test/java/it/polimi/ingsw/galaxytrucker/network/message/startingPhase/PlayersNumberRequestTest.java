package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayersNumberRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        PlayersNumberRequest message = new PlayersNumberRequest();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        PlayersNumberRequest message = new PlayersNumberRequest();
        assertEquals(MessageType.PLAYERS_NUMBER_REQUEST, message.getType());
    }

    @Test
    void test_toString() {
        PlayersNumberRequest message = new PlayersNumberRequest();
        assertTrue(message.toString().contains("PlayersNumberRequest{"));
    }
}