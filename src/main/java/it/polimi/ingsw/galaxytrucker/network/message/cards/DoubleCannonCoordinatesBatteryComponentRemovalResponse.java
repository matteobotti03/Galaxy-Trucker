package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DoubleCannonCoordinatesBatteryComponentRemovalResponse extends Message {
    private int x, y;

    public DoubleCannonCoordinatesBatteryComponentRemovalResponse(String sender, int x, int y, String lobbyId) {
        super(sender, MessageType.DOUBLE_CANNON_COORDINATES_BATTERY_COMPONENT_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "DoubleCannonCoordinatesBatteryComponentRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
