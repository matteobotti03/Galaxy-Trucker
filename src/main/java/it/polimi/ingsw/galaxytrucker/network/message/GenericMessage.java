package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class GenericMessage extends Message {
    private final String genericMessage;

    public GenericMessage (String genericMessage) {
        super (Server.SERVER_NAME, MessageType.GENERIC_MESSAGE, null);
        this.genericMessage = genericMessage;
    }

    public String getGenericMessage () {
        return genericMessage;
    }
}
