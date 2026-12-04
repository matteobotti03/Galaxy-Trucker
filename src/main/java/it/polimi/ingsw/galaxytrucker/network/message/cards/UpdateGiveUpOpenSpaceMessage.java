package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class UpdateGiveUpOpenSpaceMessage extends Message {

    public UpdateGiveUpOpenSpaceMessage() {
        super(Server.SERVER_NAME, MessageType.UPDATE_GIVEUP_OPENSPACE_MESSAGE, null);
    }


}
