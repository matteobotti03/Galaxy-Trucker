package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShowPlayersShipboardTest {
    @Test
    void testShowPlayersShipboard() {
        String sender = "Player1";
        String lobby = "lobby_test";
        String nameChosen = "OtherPlayer";

        ShowPlayersShipboard message = new ShowPlayersShipboard(sender, nameChosen, lobby);

        assertEquals(sender, message.getSender());
        assertEquals(MessageType.SHOW_PLAYERS_SHIPBOARD, message.getType());
        assertEquals(lobby, message.getLobbyId());
        assertEquals(nameChosen, message.getNameChosen());
    }

}