package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShieldCoordinatesBatteryComponentRemovalResponse extends Message {
    int x;
    int y;

    public ShieldCoordinatesBatteryComponentRemovalResponse(String sender, int x, int y, String lobbyId) {
        super(sender, MessageType.SHIELD_COORDINATES_BATTERY_COMPONENT_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() {return x;}
    public int getY() {return y;}

    @Override
    public String toString() {
        return "ShieldCoordinatesBatteryComponentRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
