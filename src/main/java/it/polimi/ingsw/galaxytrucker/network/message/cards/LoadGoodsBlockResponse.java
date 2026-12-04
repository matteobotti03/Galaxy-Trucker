package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class LoadGoodsBlockResponse extends Message {
    private boolean response;
    private int xCoord;
    private int yCoord;
    private int index;

    public LoadGoodsBlockResponse(String sender, int xCoord, int yCoord, int index, boolean response, String lobbyId) {
        super(sender, MessageType.LOAD_GOODSBLOCK_RESPONSE, lobbyId);
        this.xCoord = xCoord;
        this.yCoord = yCoord;
        this.index = index;
        this.response = response;
    }

    public int getXCoord() { return xCoord; }
    public int getYCoord() { return yCoord; }
    public int getIndex() { return index; }
    public boolean getResponse() { return response; }

    @Override
    public String toString() {
        return "LoadGoodsBlockResponse{" +
                "sender=" + sender +
                ", response=" + response +
                ", xCoord=" + xCoord +
                ", yCoord=" + yCoord +
                ", index=" + index +
                '}';
    }
}