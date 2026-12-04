package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ShowShipboardRequest extends Message {
    private final String player;

    public ShowShipboardRequest(String sender, String player, String lobbyId) {
        super(sender, MessageType.SHOW_SHIPBOARD_REQUEST, lobbyId);
        this.player = player;
    }

    public String getPlayersShipboard() {return player;}

    @Override
    public String toString() {
        return "ShowShipboardRequest{" +
                "sender=" + sender +
                ", playersShipboard=" + player +
                '}';
    }
}
