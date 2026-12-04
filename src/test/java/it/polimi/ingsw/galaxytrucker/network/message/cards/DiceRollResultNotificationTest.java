package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiceRollResultNotificationTest {
    @Test
    void testConstructor() {
        int result = 5;

        DiceRollResultNotification message = new DiceRollResultNotification(result);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.DICE_ROLL_RESULT_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(result, message.getResult());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("Server.SERVER_NAME"));
        assertTrue(str.contains("result"));
    }

}