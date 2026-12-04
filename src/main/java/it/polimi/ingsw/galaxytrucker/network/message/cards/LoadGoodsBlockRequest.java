package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class LoadGoodsBlockRequest extends Message {
    private final GoodsBlock goodsBlock;
    private final Shipboard shipboard;

    public LoadGoodsBlockRequest(GoodsBlock goodsBlock, Shipboard shipboard) {
        super(Server.SERVER_NAME, MessageType.LOAD_GOODSBLOCK_REQUEST, null);
        this.goodsBlock = goodsBlock;
        this.shipboard = shipboard;
    }

    public GoodsBlock getGoodsBlock() {
        return goodsBlock;
    }

    public Shipboard getShipboard() {
        return shipboard;
    }

    @Override
    public String toString() {
        return "LoadGoodsBlockRequest{" +
                "Server.SERVER_NAME=" + Server.SERVER_NAME +
                ", goodsBlock=" + goodsBlock +
                '}';
    }
}
