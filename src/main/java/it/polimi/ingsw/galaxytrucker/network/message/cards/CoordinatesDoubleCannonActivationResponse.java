package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class CoordinatesDoubleCannonActivationResponse extends Message {
    int x;
    int y;

    public CoordinatesDoubleCannonActivationResponse(String sender, int x, int y, String lobbyId) {
        super(sender, MessageType.COORDINATES_DOUBLE_CANNON_ACTIVATION_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() {return x;}
    public int getY() {return y;}

    @Override
    public String toString() {
        return "CoordinatesDoubleCannonActivationResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
