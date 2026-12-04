package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesToDestroyBranchTest {
    @Test
    void constructor_setsCorrectSender() {
        CoordinatesToDestroyBranch message = new CoordinatesToDestroyBranch("sender", 3, 4, "lobbyId");
        assertEquals("sender", message.getSender());
        assertEquals("lobbyId", message.getLobbyId());
        assertEquals(3, message.getRow());
        assertEquals(4, message.getCol());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        CoordinatesToDestroyBranch message = new CoordinatesToDestroyBranch("sender", 3, 4, "lobbyId");
        assertEquals(MessageType.COORDINATES_TO_DESTROY_BRANCH, message.getType());
    }
}