package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseStartingPositionRequestTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        String lobby = "lobby_test";
        int position = 2;

        ChooseStartingPositionRequest message = new ChooseStartingPositionRequest(sender, position, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.CHOOSE_STARTING_POSITION_REQUEST, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(position, message.getPosition());
    }

}