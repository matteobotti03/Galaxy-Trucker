package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.LobbyInfo;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AvailableLobbiesMessageTest {
    @Test
    void constructor_setsCorrectSender() {
        List<LobbyInfo> lobbyIds = new ArrayList<>();
        LobbyInfo lobbyInfo1 = new LobbyInfo("lobby1", 2, 4);
        LobbyInfo lobbyInfo2 = new LobbyInfo("lobby2", 1, 1);
        LobbyInfo lobbyInfo3 = new LobbyInfo("lobby3", 2, 3);
        lobbyIds.add(lobbyInfo1);
        lobbyIds.add(lobbyInfo2);
        lobbyIds.add(lobbyInfo3);
        AvailableLobbiesMessage mess = new AvailableLobbiesMessage(lobbyIds);
        assertEquals(Server.SERVER_NAME, mess.getSender());
        assertEquals(MessageType.JOIN_LOBBY, mess.messageType);
    }

    @Test
    void test_getLobbyIds() {
        List<LobbyInfo> lobbyIds = new ArrayList<>();
        LobbyInfo lobbyInfo1 = new LobbyInfo("lobby1", 2, 4);
        LobbyInfo lobbyInfo2 = new LobbyInfo("lobby2", 1, 1);
        LobbyInfo lobbyInfo3 = new LobbyInfo("lobby3", 2, 3);
        lobbyIds.add(lobbyInfo1);
        lobbyIds.add(lobbyInfo2);
        lobbyIds.add(lobbyInfo3);
        AvailableLobbiesMessage mess = new AvailableLobbiesMessage(lobbyIds);
        assertEquals(lobbyIds, mess.getLobbyIds());
    }
}