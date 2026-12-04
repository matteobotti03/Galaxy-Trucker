package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

import java.io.Serializable;

/**
 * Represents a generic message used in the network communication layer of Galaxy Trucker.
 * <p>
 * This abstract base class defines the common structure for all messages exchanged
 * between clients and the server. Each message includes the sender identifier,
 * a {@link MessageType} that categorizes the message, and the ID of the lobby it belongs to.
 * </p>
 * <p>
 * Subclasses should extend this class to define specific message payloads and behavior.
 * Messages are serializable to allow remote transmission over the network.
 * </p>
 *
 * @author bona
 */
public abstract class Message implements Serializable {
    protected String sender;
    protected MessageType messageType;
    protected String lobbyId;

    /**
     * Constructs a new generic message.
     *
     * @param sender     the identifier of the player or system sending the message
     * @param messageType the type/category of the message, defined by {@link MessageType}
     * @param lobbyId    the ID of the lobby associated with this message
     */
    public Message(String sender, MessageType messageType, String lobbyId) {
        this.sender = sender;
        this.messageType = messageType;
        this.lobbyId = lobbyId;
    }



    /**
     * Returns the sender of this message.
     *
     * @return the sender's identifier as a string
     */
    public String getSender(){
        return this.sender;
    }



    /**
     * Returns the type of this message.
     *
     * @return the message type enum
     */
    public MessageType getType(){
        return this.messageType;
    }



    /**
     * Returns a string representation of the message, including sender and message type.
     *
     * @return a formatted string with message details
     */
    @Override
    public String toString() {
        return "Message{" +
                "sender='" + sender + '\'' +
                ", messageType=" + messageType +
                '}';
    }



    /**
     * Returns the lobby ID associated with this message.
     *
     * @return the lobby identifier
     */
    public String getLobbyId(){
        return this.lobbyId;
    }


}
