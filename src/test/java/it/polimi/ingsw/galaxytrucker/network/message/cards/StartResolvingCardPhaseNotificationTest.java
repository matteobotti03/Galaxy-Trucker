package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AbandonedShip;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartResolvingCardPhaseNotificationTest {
    @Test
    void testConstructor() {
        String activePlayer = "Player1";
        AdventureCard card = new AbandonedShip("", 1, 4, 6, "");

        StartResolvingCardPhaseNotification message = new StartResolvingCardPhaseNotification(activePlayer, card);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.START_RESOLVING_CARD_PHASE_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(activePlayer, message.getActivePlayer());
        assertEquals(card, message.getCardDrawn());
    }

}