package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class CoordinatesGoodsBlockRemovalResponse extends Message {
    private int x, y;
    private int index;

    public CoordinatesGoodsBlockRemovalResponse(String sender, int x, int y, int index, String lobbyId) {
        super(sender, MessageType.COORDINATES_GOODSBLOCK_REMOVAL_RESPONSE, lobbyId);
        this.x = x;
        this.y = y;
        this.index = index;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getIndex() { return index; }

    @Override
    public String toString() {
        return "CoordinatesGoodsBlockRemovalResponse{" +
                "sender=" + sender +
                ", x=" + x +
                ", y=" + y +
                ", index=" + index +
                '}';
    }
}
