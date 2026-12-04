package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesCrewRemovalResponse extends Message {
    private int x, y;

    public CoordinatesCrewRemovalResponse(String sender, int x, int y,String lobbyId) {
        super(sender, MessageType.COORDINATES_CREW_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "CoordinatesCrewRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
