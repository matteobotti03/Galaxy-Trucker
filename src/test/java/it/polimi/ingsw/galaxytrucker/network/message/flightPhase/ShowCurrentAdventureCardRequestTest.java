package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowCurrentAdventureCardRequestTest {
    @Test
    void constructor_setsCorrectSender() {
        ShowCurrentAdventureCardRequest message = new ShowCurrentAdventureCardRequest("sender", "lobby");
        assertEquals("sender", message.getSender());
        assertEquals("lobby", message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShowCurrentAdventureCardRequest message = new ShowCurrentAdventureCardRequest("sender", "lobby");
        assertEquals(MessageType.SHOW_CURRENT_ADVENTURE_CARD_REQUEST, message.getType());
    }
}