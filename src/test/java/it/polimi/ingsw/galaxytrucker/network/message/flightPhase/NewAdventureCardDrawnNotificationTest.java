package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Epidemic;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NewAdventureCardDrawnNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        AdventureCard card = new Epidemic("", "");
        NewAdventureCardDrawnNotification message = new NewAdventureCardDrawnNotification(card);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(card, message.getAdventureCard());
        assertNull(message.getLobbyId());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        AdventureCard card = new Epidemic("", "");
        NewAdventureCardDrawnNotification message = new NewAdventureCardDrawnNotification(card);
        assertEquals(MessageType.NEW_ADVENTURE_CARD_DRAWN_NOTIFICATION, message.getType());
    }

    @Test
    void test_toString() {
        AdventureCard card = new Epidemic("", "");
        NewAdventureCardDrawnNotification message = new NewAdventureCardDrawnNotification(card);
        assertTrue(message.toString().contains("NewAdventureCardDrawnNotification{Server.SERVER_NAME=GalaxyTruckerServer, adventureCard=it.polimi.ingsw.galaxytrucker.model.adventureCards"));
    }
}