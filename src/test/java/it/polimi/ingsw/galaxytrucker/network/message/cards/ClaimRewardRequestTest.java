package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.CannonFire;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.Pirates;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClaimRewardRequestTest {
    @Test
    void testConstructor() {

        List<CannonFire> cannonFireList = new ArrayList<>();
        CannonFire c1 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c1);
        CannonFire c2 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList.add(c2);
        CannonFire c3 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c3);

        AdventureCard card = new Pirates("", 6, 7, 2, cannonFireList, "");

        ClaimRewardRequest message = new ClaimRewardRequest(card);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CLAIM_REWARD_REQUEST, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(card, message.getCard());
    }

}