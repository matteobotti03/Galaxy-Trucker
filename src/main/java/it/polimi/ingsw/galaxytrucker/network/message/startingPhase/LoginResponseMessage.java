package it.polimi.ingsw.galaxytrucker.network.message.startingPhase;

import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class LoginResponseMessage extends Message {
    private boolean isSenderOk;
    private String message;
    private boolean connectionSuccessful;

    // il server risponde con esito e un messaggio di testo
    public LoginResponseMessage(boolean isSenderOk, String message, boolean connectionSuccessful) {
        super(Server.SERVER_NAME, MessageType.LOGIN_RESPONSE, null);
        this.isSenderOk = isSenderOk;
        this.message = message;
        this.connectionSuccessful = connectionSuccessful;
    }

    public boolean isSenderOk() {
        return isSenderOk;
    }

    public String getMessage() {
        return message;
    }

    public boolean isConnectionSuccessful() {
        return connectionSuccessful;
    }

    @Override
    public String toString() {
        return "LoginResponseMessage{" +
                "sender='" + sender +
                ", isSenderOk=" + isSenderOk +
                ", message='" + message +
                ", connectionSuccessful=" + connectionSuccessful +
                '}';
    }
}
