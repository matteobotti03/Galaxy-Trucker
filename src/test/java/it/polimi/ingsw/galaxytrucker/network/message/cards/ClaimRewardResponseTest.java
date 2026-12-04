package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClaimRewardResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        boolean response = true;
        String lobby = "lobby_test";

        ClaimRewardResponse message = new ClaimRewardResponse(sender, response, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.CLAIM_REWARD_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertTrue(message.getResponse());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("response"));
    }
}