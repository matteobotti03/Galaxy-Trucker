package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.PlanetCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseLandingPlanetRequestTest {
    @Test
    void testConstructor() {
        Shipboard shipboard = new Shipboard();
        AdventureCard card = new PlanetCard("", 2, null, "");

        ChooseLandingPlanetRequest message = new ChooseLandingPlanetRequest(3, shipboard, card);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CHOOSE_LANDING_PLANET_REQUEST, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(3, message.getMaxNumber());
        assertEquals(shipboard, message.getShipboard());
        assertEquals(card, message.getCard());
    }

}