package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesBatteryComponentRemovalResponse extends Message {
    private int x, y;

    public CoordinatesBatteryComponentRemovalResponse(String sender, int x, int y, String lobbyId) {
        super(sender, MessageType.COORDINATES_BATTERY_COMPONENT_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "CoordinatesBatteryComponentRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
