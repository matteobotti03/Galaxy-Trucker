package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChooseLandingPlanetResponseTest {
    @Test
    void testConstructor() {
        String sender = "Player1";
        int planetIndex = 2;
        String lobby = "lobby_test";

        ChooseLandingPlanetResponse message = new ChooseLandingPlanetResponse(sender, planetIndex, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.CHOOSE_LANDING_PLANET_RESPONSE, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(planetIndex, message.getNumberOfPlanet());

        String str = message.toString();
        assertNotNull(str);
        assertTrue(str.contains("sender"));
        assertTrue(str.contains("numberOfPlanet"));
    }

}