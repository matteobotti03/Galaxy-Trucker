package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Lobby;
import it.polimi.ingsw.galaxytrucker.network.LobbyInfo;
import it.polimi.ingsw.galaxytrucker.network.Server;

import java.util.List;

public class AvailableLobbiesMessage extends Message {
    private final List<LobbyInfo> lobbyIds;

    public AvailableLobbiesMessage(List<LobbyInfo> lobbyIds) {
        super(Server.SERVER_NAME, MessageType.JOIN_LOBBY, null );
        this.lobbyIds = lobbyIds;
    }

    public List<LobbyInfo> getLobbyIds() {
        return lobbyIds;
    }
}