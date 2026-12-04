package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ErrorMessage extends Message {
    private final String errorText;

    public ErrorMessage(String sender, String errorText) {
        super(sender, MessageType.ERROR, null);
        this.errorText = errorText;
    }

    public String getErrorText() {
        return errorText;
    }

    @Override
    public String toString() {
        return super.toString() + "Error: " + errorText;
    }
}