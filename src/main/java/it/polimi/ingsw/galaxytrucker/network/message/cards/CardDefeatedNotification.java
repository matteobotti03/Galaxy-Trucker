package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CardDefeatedNotification extends Message {
    public CardDefeatedNotification() {
        super(Server.SERVER_NAME, MessageType.CARD_DEFEATED_NOTIFICATION, null);
    }
}
