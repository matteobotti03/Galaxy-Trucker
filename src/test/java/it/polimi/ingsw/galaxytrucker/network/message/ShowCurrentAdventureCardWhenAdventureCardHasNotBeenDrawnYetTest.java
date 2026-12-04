package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYetTest {
    @Test
    void constructor_setsCorrectSender() {
        ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet message = new ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet message = new ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet();
        assertEquals(MessageType.SHOW_CURRENT_ADVENTURE_CARD_RESPONSE, message.getType());
    }
}