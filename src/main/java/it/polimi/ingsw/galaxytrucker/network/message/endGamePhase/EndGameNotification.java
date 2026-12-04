package it.polimi.ingsw.galaxytrucker.network.message.endGamePhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class EndGameNotification extends Message {
    public EndGameNotification() {super(Server.SERVER_NAME, MessageType.END_GAME_NOTIFICATION, null);}
}
