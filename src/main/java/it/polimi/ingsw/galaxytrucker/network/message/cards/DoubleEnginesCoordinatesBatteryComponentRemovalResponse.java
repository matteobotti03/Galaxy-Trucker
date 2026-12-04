package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DoubleEnginesCoordinatesBatteryComponentRemovalResponse extends Message {
    private int x, y;

    public DoubleEnginesCoordinatesBatteryComponentRemovalResponse(String sender, int x, int y, String lobbyId) {
        super(sender, MessageType.DOUBLE_ENGINES_COORDINATES_BATTERY_COMPONENT_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "DoubleEnginesCoordinatesBatteryComponentRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
