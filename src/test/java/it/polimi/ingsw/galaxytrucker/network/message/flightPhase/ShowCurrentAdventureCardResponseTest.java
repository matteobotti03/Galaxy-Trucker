package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Epidemic;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.UnlockMenuNotification;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowCurrentAdventureCardResponseTest {
    @Test
    void constructor_setsCorrectSender() {
        AdventureCard adventureCard = new Epidemic("", "");
        ShowCurrentAdventureCardResponse message = new ShowCurrentAdventureCardResponse(adventureCard);
        assertEquals(Server.SERVER_NAME, message.getSender());
        assertNull(message.getLobbyId());
        assertEquals(adventureCard, message.getAdventureCard());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        AdventureCard adventureCard = new Epidemic("", "");
        ShowCurrentAdventureCardResponse message = new ShowCurrentAdventureCardResponse(adventureCard);
        assertEquals(MessageType.SHOW_CURRENT_ADVENTURE_CARD_RESPONSE, message.getType());
    }
}