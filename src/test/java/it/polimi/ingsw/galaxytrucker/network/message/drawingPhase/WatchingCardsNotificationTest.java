package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WatchingCardsNotificationTest {
    @Test
    void testConstructor() {
        AdventureCard adv1 = new OpenSpace("", "");
        AdventureCard adv2 = new AbandonedShip("", 1, 4, 6, "");
        AdventureCard adv3 = new Epidemic("", "");

        ThreeCardsDeck deck = new ThreeCardsDeck(false, adv1, adv2, adv3);
        int index = 1;

        WatchingCardsNotification message = new WatchingCardsNotification(deck, index);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.WATCHING_CARDS_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(deck, message.getThreeCardsDeck());
        assertEquals(index, message.getIndex());
    }

}