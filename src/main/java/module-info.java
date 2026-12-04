module it.polimi.ingsw.galaxytrucker {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires java.naming;
    requires java.smartcardio;
    requires java.rmi;
    requires java.desktop;

    exports it.polimi.ingsw.galaxytrucker.model.pieces;
    opens it.polimi.ingsw.galaxytrucker.model.pieces to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.exceptions;
    opens it.polimi.ingsw.galaxytrucker.exceptions to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.enumerations;
    opens it.polimi.ingsw.galaxytrucker.enumerations to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.model;
    opens it.polimi.ingsw.galaxytrucker.model to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.model.adventureCards;
    opens it.polimi.ingsw.galaxytrucker.model.adventureCards to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.view;
    opens it.polimi.ingsw.galaxytrucker.view to javafx.fxml;
    opens it.polimi.ingsw.galaxytrucker.network to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.network;
    exports it.polimi.ingsw.galaxytrucker.network.message;
    //exports it.polimi.ingsw.galaxytrucker.network.rmi.client;
    //opens it.polimi.ingsw.galaxytrucker.network.rmi.client to javafx.fxml;
    //exports it.polimi.ingsw.galaxytrucker.network.rmi.server;
    //opens it.polimi.ingsw.galaxytrucker.network.rmi.server to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.network.rmi;
    opens it.polimi.ingsw.galaxytrucker.network.rmi to javafx.fxml;
    //exports it.polimi.ingsw.galaxytrucker.model.adventureCardDecks;
    //opens it.polimi.ingsw.galaxytrucker.model.adventureCardDecks to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.controller;
    opens it.polimi.ingsw.galaxytrucker.controller to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.view.gui;
    opens it.polimi.ingsw.galaxytrucker.view.gui to javafx.fxml;
    exports it.polimi.ingsw.galaxytrucker.view.gui.controllers;
    opens it.polimi.ingsw.galaxytrucker.view.gui.controllers to javafx.fxml;
    opens it.polimi.ingsw.galaxytrucker.network.message to javafx.fxml;


}