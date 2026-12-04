package it.polimi.ingsw.galaxytrucker.controller.visitor;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.cards.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.GiveUpRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowFlightboardRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import java.util.ArrayList;
import java.util.List;

/**
 * A concrete {@link Visitor} that handles the resolution of {@link AdventureCard} types
 * during the flight phase of the game. It manages state updates, player decisions, and
 * communication with the {@link VirtualView} layer.
 *
 * This visitor handles complex cards like {@link AbandonedShip}, resolving crew requirements,
 * allowing crew removal, and progressing the game once all players have completed their actions.
 *
 * It also processes utility messages such as flightboard display, shipboard viewing,
 * and voluntary give-up requests.
 *
 * @author bona
 * @author Gioffreda
 * @author teobotti
 * @author boccolini
 */
public class ResolveVisitor implements Visitor {
    private final FlightBoard flightBoard;
    private Player activePlayer;
    private final Game game;
    private final GameController gameController;
    private VirtualView activeVirtualView;
    private GoodsBlock gb = null;


    /**
     * Constructs a new ResolveVisitor for handling the resolution of adventure cards.
     *
     * @param game           the current game instance
     * @param activePlayer   the player currently resolving the adventure card
     * @param gameController the controller handling game logic and interactions
     */
    public ResolveVisitor(Game game, Player activePlayer, GameController gameController) {
        this.flightBoard = game.getFlightBoard();
        setActivePlayer(activePlayer);
        this.game = game;
        this.gameController = gameController;
    }


    /**
     * Sets the active player who is currently resolving the adventure card.
     *
     * @param activePlayer the player to set as active
     */
    public void setActivePlayer(Player activePlayer) {this.activePlayer = activePlayer;}



    /**
     * Visits an {@link AbandonedShip} card to resolve its effects on the active player.
     * The method handles astronaut assignment and reward logic.
     *
     * @param abandonedShip the AbandonedShip card being resolved
     * @param message       the message containing any required information from the client
     * @throws InsufficientAstronautsException if the player lacks the astronauts needed to board the ship
     */
    @Override
    public void visit(AbandonedShip abandonedShip, Message message) throws InsufficientAstronautsException {
        switch (message) {
            case PlayCardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if (!mess.getPlayCard()) {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if (activePlayer == null) {
                            abandonedShip.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToPlayCard();
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), abandonedShip);
                                }
                            }
                        }
                    } else {
                        if (abandonedShip.checkMinCrewRequired(activePlayer)) {
                            if(abandonedShip.getCrewRequired() == activePlayer.getShipboard().getCrewNumber()) {
                                activePlayer.getShipboard().removeAllCrew();
                                abandonedShip.updateAbandonedShip(flightBoard, activePlayer);
                                abandonedShip.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                                return;
                            }
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if (activePlayer == null) {
                                abandonedShip.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToPlayCard();
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), abandonedShip);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesCrewRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (!abandonedShip.removeCrewMembers(activePlayer, x, y)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! Cannot remove crew members! You must remove other " + abandonedShip.getCrewStillToLose() + " crew members." + TUI.RESET);
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        } else if (abandonedShip.getCrewStillToLose() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n\n\n" + TUI.GREEN_BG + "Crew removed, you must remove other " + abandonedShip.getCrewStillToLose() + " crew members." + TUI.RESET);
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        } else {
                            abandonedShip.updateAbandonedShip(flightBoard, activePlayer);
                            abandonedShip.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
                        activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits an {@link AbandonedStation} card and processes all the messages sent by players during the resolution phase.
     * It handles the flow of accepting or skipping the card, loading goods, giving up, and showing shipboards or the adventure card.
     *
     * @param abandonedStation the AbandonedStation card currently being resolved
     * @param message          the message sent by a player during this phase
     */
    @Override
    public void visit(AbandonedStation abandonedStation, Message message) {
        switch (message) {
            case PlayCardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if (!mess.getPlayCard()) {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if (activePlayer == null) {
                            abandonedStation.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToPlayCard();
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), abandonedStation);
                                }
                            }
                        }
                    } else {
                        boolean checkPassed = abandonedStation.checkMinNumCrewMembers(activePlayer.getShipboard());
                        if (checkPassed) {
                            abandonedStation.updateAbandonedStation(activePlayer.getShipboard().getRocket(), flightBoard);
                            GoodsBlock goodsBlock = abandonedStation.getFirstGoodsBlockInRemainingList();
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            if(activePlayer.getShipboard().getNumCargoHolds() >= 1)
                                activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                            else {
                                activeVirtualView.showGenericMessage("\n\n\n" + TUI.YELLOW_BG + "your ship cannot host goods block!" + TUI.RESET);
                                abandonedStation.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if (activePlayer == null){
                                abandonedStation.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToPlayCard();
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), abandonedStation);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case LoadGoodsBlockResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        gb = null;
                        GoodsBlock goodsBlock = abandonedStation.getFirstGoodsBlockInRemainingList();
                        if(goodsBlock != null) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                        }
                        else {
                            abandonedStation.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else {
                        int x = mess.getXCoord() - 4;
                        int y = mess.getYCoord() - 3;
                        if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                            int index = mess.getIndex() - 1;
                            if (gb == null)
                                gb = abandonedStation.getCurrentGoodsBlock();
                            GoodsBlock resultgb = abandonedStation.loadGoodsBlock(activePlayer, x, y, index, gb);
                            if (resultgb == null) {
                                gb = null;
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.GREEN_BG + "Goods block loaded." + TUI.RESET);
                                GoodsBlock goodsBlock = abandonedStation.getFirstGoodsBlockInRemainingList();
                                if (goodsBlock != null) {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                                } else {
                                    abandonedStation.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            } else if (resultgb == gb){
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
                                activeVirtualView.askToLoadGoodBlock(gb, activePlayer.getShipboard());
                            } else {
                                gb = resultgb;
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.GREEN_BG + "Goods block loaded to replace another." + TUI.RESET);
                                activeVirtualView.askToLoadGoodBlock(resultgb, activePlayer.getShipboard());
                            }
                        }else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                            activeVirtualView.askToLoadGoodBlock(abandonedStation.getCurrentGoodsBlock(), activePlayer.getShipboard());
                        }
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits an {@link OpenSpace} card and handles all related message interactions during its resolution phase.
     * It processes battery usage for double engines, resolves card effects, handles player inputs for actions like giving up,
     * showing shipboards, or interacting with the adventure card.
     *
     * @param openSpace the OpenSpace card currently being resolved
     * @param message   the message received from a player during this phase
     */
    @Override
    public void visit(OpenSpace openSpace, Message message) {
        switch (message) {
            case NumDoubleEnginesActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleEnginesActivation = mess.getNumDoubleEngines();
                    if(numDoubleEnginesActivation > 0) {
                        if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleEnginesActivation) ||
                                (activePlayer.getShipboard().getNumDoubleEngines() < numDoubleEnginesActivation)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
                            activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                        }
                        else {
                            openSpace.saveNumDoubleEnginesActivation(activePlayer, numDoubleEnginesActivation);
                            openSpace.setFinalEnginePower(activePlayer, numDoubleEnginesActivation);
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        }
                    }
                    else {
                        openSpace.saveNumDoubleEnginesActivation(activePlayer, numDoubleEnginesActivation);
                        openSpace.setFinalEnginePower(activePlayer, numDoubleEnginesActivation);
                        openSpace.resolve(flightBoard, activePlayer);
                        if (openSpace.getFinalEnginePower() == 0) {
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv == gameController.getGame().getVirtualView(activePlayer.getName())) {
                                    vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You must leave the game after this. You attempted to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");
                                    vv.showMessage(new UpdateGiveUpOpenSpaceMessage());
                                } else
                                    vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + activePlayer.getName() + " must leave the game after. He attempt to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");

                            }
                        }
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, openSpace.getInitialStandings());
                        if(activePlayer == null) {
                            openSpace.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                        else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), openSpace);
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    int numBatteriesToRemove = 1;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (!openSpace.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries in this space!" + TUI.RESET);
                        }
                        if (openSpace.getNumDoubleEnginesActivation() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        } else {
                            openSpace.resolve(flightBoard, activePlayer);
                            if (openSpace.getFinalEnginePower() == 0) {
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv == gameController.getGame().getVirtualView(activePlayer.getName())) {
                                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You must leave the game after this. You attempted to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");
                                        vv.showMessage(new UpdateGiveUpOpenSpaceMessage());
                                    } else
                                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + activePlayer.getName() + " must leave the game after. He attempt to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");

                                }
                            }
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, openSpace.getInitialStandings());
                            if (activePlayer == null) {
                                openSpace.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), openSpace);
                                    }
                                }
                            }
                        }
                    }else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link PlanetCard} and handles all possible messages during its resolution.
     * Manages player decisions to play or skip the card, landing on planets, loading goods blocks,
     * and allows viewing of shipboards and the current adventure card.
     * Handles the full interaction logic between the player and the planet card.
     *
     * @param planetCard the PlanetCard currently being resolved
     * @param message    the message received from a player during this phase
     */
    @Override
    public void visit(PlanetCard planetCard, Message message) {
        switch (message) {
            case PlayCardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if (!mess.getPlayCard()) {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if(activePlayer == null) {
                            planetCard.updateFlightboard(flightBoard);
                            planetCard.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                        else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToPlayCard();
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), planetCard);
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askLandingPlanet(planetCard.getPlanetList().size(), activePlayer.getShipboard(), gameController.getCurrentAdventureCard());
                    }
                }
            }
            case ChooseLandingPlanetResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int indexOfChosenPlanet = mess.getNumberOfPlanet() - 1;
                    if (indexOfChosenPlanet >= 0 && indexOfChosenPlanet < planetCard.getPlanetList().size()) {
                        if (planetCard.getPlanetList().get(indexOfChosenPlanet).isPlanetFree()) {
                            planetCard.getPlanetList().get(indexOfChosenPlanet).setPlanetOccupied();
                            planetCard.getPlanetList().get(indexOfChosenPlanet).setPlanetOccupiedBy(activePlayer.getName());
                            planetCard.addPlayersThatPlayedCard(activePlayer);
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showShipboard(activePlayer.getShipboard(), activePlayer.getTotCredits(), activePlayer.getLastCredits());
                            GoodsBlock goodsBlock = planetCard.getPlanetList().get(indexOfChosenPlanet).getFirstGoodsBlockInRemainingList();
                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The planet is already occupied!" + TUI.RESET);
                            for (Planet planet : planetCard.getPlanetList()) {
                                if (planet.isPlanetFree()) {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToPlayCard();
                                    return;
                                }
                            }
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! All planets are occupied!" + TUI.RESET);
                            planetCard.updateFlightboard(flightBoard);
                            planetCard.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "Wrong number, retry!" + TUI.RESET);
                        activeVirtualView.askToPlayCard();
                    }
                }
            }
            case LoadGoodsBlockResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        gb = null;
                        GoodsBlock goodsBlock;
                        for(Planet planet : planetCard.getPlanetList())
                            if(planet.getPlanetOccupiedBy() != null && planet.getPlanetOccupiedBy().equals(activePlayer.getName())) {
                                goodsBlock = planet.getFirstGoodsBlockInRemainingList();
                                if (goodsBlock != null) {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                                }
                                else {
                                    activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                    if(activePlayer == null) {
                                        planetCard.updateFlightboard(flightBoard);
                                        planetCard.setCardResolved(true);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            vv.startErrorCheckingPhaseNotification();
                                        }
                                        gameController.switchToErrorCheckingPhase();
                                        break;
                                    }
                                    else {
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askToPlayCard();
                                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                                            if(vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), planetCard);
                                            }
                                        }
                                    }
                                }
                            }
                    } else {
                        int x = mess.getXCoord() - 4;
                        int y = mess.getYCoord() - 3;
                        if(x > 0 && x < 6 && y > 0 && y < 8 ) {

                            int index = mess.getIndex() - 1;
                            for (Planet planet : planetCard.getPlanetList())
                                if (planet.getPlanetOccupiedBy() != null && planet.getPlanetOccupiedBy().equals(activePlayer.getName())) {


                                    if (gb == null)
                                        gb = planet.getCurrentGoodsBlock();
                                    GoodsBlock resultgb = planet.loadGoodsBlock(activePlayer, x, y, index, gb);

                                    if (resultgb == null) {
                                        gb = null;
                                        GoodsBlock goodsBlock = planet.getFirstGoodsBlockInRemainingList();
                                        if (goodsBlock != null) {
                                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                                        } else {
                                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                            if (activePlayer == null) {
                                                planetCard.updateFlightboard(flightBoard);
                                                planetCard.setCardResolved(true);
                                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                                    vv.startErrorCheckingPhaseNotification();
                                                }
                                                gameController.switchToErrorCheckingPhase();
                                                break;
                                            } else {
                                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                                activeVirtualView.askToPlayCard();

                                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                                    if(vv != activeVirtualView) {
                                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), planetCard);
                                                    }
                                                }
                                            }
                                        }
                                    } else if (resultgb == gb){
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
                                        activeVirtualView.askToLoadGoodBlock(resultgb, activePlayer.getShipboard());
                                    } else {
                                        gb = resultgb;
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.showGenericMessage(TUI.GREEN_BG + "Goods block loaded to replace another." + TUI.RESET);
                                        activeVirtualView.askToLoadGoodBlock(resultgb, activePlayer.getShipboard());
                                    }
                                }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                            GoodsBlock goodsBlock = null;

                            for (Planet pl : planetCard.getPlanetList())
                                if (pl.getPlanetOccupiedBy() != null && pl.getPlanetOccupiedBy().equals(activePlayer.getName())) {
                                    goodsBlock = pl.getCurrentGoodsBlock();
                                }

                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());

                        }
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link Pirates} card and handles all message types involved in the resolution of a pirate encounter.
     * This includes managing double cannon activations, battery removals, shield usage, dice rolls for cannon fire,
     * and coordinating interactions with all virtual views involved. It ensures that combat, rewards, and defeat
     * consequences are handled appropriately for both successful and unsuccessful players.
     *
     * @param pirates the Pirates card currently being resolved
     * @param message the message received from a player during this phase
     */
    @Override
    public void visit(Pirates pirates, Message message) {
        switch (message) {
            case NumDoubleCannonsActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleCannonsActivation = mess.getNumDoubleCannons();
                    if(numDoubleCannonsActivation > 0) {
                        if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleCannonsActivation) ||
                                (activePlayer.getShipboard().getNumDoubleCannons() < numDoubleCannonsActivation)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                        } else {
                            pirates.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        pirates.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                        if(pirates.checkResult(activePlayer) == 1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the pirates!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the pirates!" + TUI.RESET);
                                }
                            }
                            activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                        } else if(pirates.checkResult(activePlayer) == -1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            pirates.addDefeatedPlayer(activePlayer);
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if(activePlayer == null) {
                                if(!pirates.getDefeatedPlayers().isEmpty()) {
                                    activePlayer = pirates.getDefeatedPlayers().getFirst();
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToRollDice();
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                        }
                                    }
                                } else {
                                    pirates.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                    }
                                }
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if(activePlayer == null) {
                                if (!pirates.getDefeatedPlayers().isEmpty()) {
                                    activePlayer = pirates.getDefeatedPlayers().getFirst();
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToRollDice();
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                        }
                                    }
                                } else{
                                    pirates.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesDoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (pirates.activateDoubleCannon(activePlayer, x, y)) {
                            if (pirates.getDoubleCannonToActivate() > 0) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET);
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case CoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (!pirates.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
                        }
                        if (pirates.getNumDoubleCannonsActivation() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        } else {
                            if(pirates.checkResult(activePlayer) == 1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the pirates!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the pirates!" + TUI.RESET);
                                    }
                                }
                                activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                            } else if(pirates.checkResult(activePlayer) == -1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                pirates.addDefeatedPlayer(activePlayer);
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    if(!pirates.getDefeatedPlayers().isEmpty()) {
                                        activePlayer = pirates.getDefeatedPlayers().getFirst();
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askToRollDice();
                                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                                            if(vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                            }
                                        }
                                    } else {
                                        pirates.setCardResolved(true);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            vv.startErrorCheckingPhaseNotification();
                                        }
                                        gameController.switchToErrorCheckingPhase();
                                    }
                                } else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                        }
                                    }
                                }
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    if (!pirates.getDefeatedPlayers().isEmpty()) {
                                        activePlayer = pirates.getDefeatedPlayers().getFirst();
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askToRollDice();
                                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                                            if(vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                            }
                                        }
                                    } else{
                                        pirates.setCardResolved(true);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            vv.startErrorCheckingPhaseNotification();
                                        }
                                        gameController.switchToErrorCheckingPhase();
                                    }
                                } else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ClaimRewardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(mess.getResponse()) {
                        pirates.updateFlightboard(flightBoard, activePlayer);
                    }
                    if(!pirates.getDefeatedPlayers().isEmpty()) {
                        activePlayer = pirates.getDefeatedPlayers().getFirst();
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askToRollDice();
                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                            if (vv != activeVirtualView) {
                                vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                            }
                        }
                    }
                    else {
                        pirates.setCardResolved(true);
                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                            vv.startErrorCheckingPhaseNotification();
                        }
                        gameController.switchToErrorCheckingPhase();
                    }
                }
            }
            case ThrowDiceResponse mess -> {
                if(mess.getSender().equals(pirates.getDefeatedPlayers().getFirst().getName())) {
                    int result = game.rollDice(game.getDice1()) + game.rollDice(game.getDice2());
                    activePlayer = pirates.getDefeatedPlayers().getFirst();
                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                    activeVirtualView.showDiceResult(result);
                    for(Player p : pirates.getDefeatedPlayers()) {
                        VirtualView vv = gameController.getVirtualViews().get(p.getName());
                        if(vv != activeVirtualView)
                            vv.showDiceResult(result);
                    }
                    for(Player pl : flightBoard.getStandingsPlayerList())
                        if(!pirates.getDefeatedPlayers().contains(pl)) {
                            VirtualView vv = gameController.getVirtualViews().get(pl.getName());
                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + "All players who lost the fight against the pirates are now being targeted by cannon fire. " + activePlayer.getName() + " rolled the dice and got a " + result + "!" + TUI.RESET);
                        }
                    int index = pirates.getFireIndex();
                    if(pirates.getCannonFireList().get(index).getDirection() == Coordinate.NORTH || pirates.getCannonFireList().get(index).getDirection() == Coordinate.SOUTH) {
                        pirates.setDiceResult(result - 3);
                    }
                    else
                        pirates.setDiceResult(result - 4);
                    if(pirates.getCannonFireList().get(index).isBig()) {
                        Boolean shipProtected = false;
                        for(Player player : pirates.getDefeatedPlayers())
                            pirates.fireHit(index, player.getShipboard(), player, shipProtected, flightBoard);
                        pirates.incrementFireIndex();
                        if(pirates.getFireIndex() < pirates.getCannonFireList().size()) {
                            activePlayer = pirates.getDefeatedPlayers().getFirst();
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                            for(Player p : pirates.getDefeatedPlayers()) {
                                VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                if(vv != activeVirtualView)
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                            }
                        } else {
                            pirates.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else {
                        while((activePlayer != null) &&
                                ((!activePlayer.getShipboard().isProtectedDirection(pirates.getCannonFireList().get(index).getDirection())) ||
                                        (activePlayer.getShipboard().getNumTotBatteries() < 1))) {
                            pirates.fireHit(pirates.getFireIndex(), activePlayer.getShipboard(), activePlayer, false, flightBoard);
                            activePlayer = pirates.getNextDefeatedPlayer(activePlayer);
                        }
                        if(activePlayer == null) {
                            pirates.incrementFireIndex();
                            if(pirates.getFireIndex() >= pirates.getCannonFireList().size()) {
                                pirates.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            } else {
                                activePlayer = pirates.getDefeatedPlayers().getFirst();
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                                for(Player p : pirates.getDefeatedPlayers()) {
                                    VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                    if(vv != activeVirtualView)
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                }
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                            for(Player p : pirates.getDefeatedPlayers()) {
                                VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                if(vv != activeVirtualView)
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                            }
                        }
                    }
                }
            }
            case ShieldActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        pirates.fireHit(pirates.getFireIndex(), activePlayer.getShipboard(), activePlayer, false, flightBoard);
                        activePlayer = pirates.getNextDefeatedPlayer(activePlayer);
                        while((activePlayer != null) &&
                                ((!activePlayer.getShipboard().isProtectedDirection(pirates.getCannonFireList().get(pirates.getFireIndex()).getDirection())) ||
                                        (activePlayer.getShipboard().getNumTotBatteries() < 1))) {
                            pirates.fireHit(pirates.getFireIndex(), activePlayer.getShipboard(), activePlayer, false, flightBoard);
                            activePlayer = pirates.getNextDefeatedPlayer(activePlayer);
                        }
                        if(activePlayer == null) {
                            pirates.incrementFireIndex();
                            if(pirates.getFireIndex() >= pirates.getCannonFireList().size()) {
                                pirates.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                            else {
                                activePlayer = pirates.getDefeatedPlayers().getFirst();
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                                for(Player p : pirates.getDefeatedPlayers()) {
                                    VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                    if(vv != activeVirtualView)
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                }
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                            for(Player p : pirates.getDefeatedPlayers()) {
                                VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                if(vv != activeVirtualView)
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                            }
                        }
                    }
                    else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                    }
                }
            }
            case ShieldCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (pirates.removeBatteriesForShield(activePlayer, x, y)) {
                            Boolean shipProtected = true;
                            pirates.fireHit(pirates.getFireIndex(), activePlayer.getShipboard(), activePlayer, shipProtected, flightBoard);
                            activePlayer = pirates.getNextDefeatedPlayer(activePlayer);
                            while ((activePlayer != null) &&
                                    ((!activePlayer.getShipboard().isProtectedDirection(pirates.getCannonFireList().get(pirates.getFireIndex()).getDirection())) ||
                                            (activePlayer.getShipboard().getNumTotBatteries() < 1))) {
                                pirates.fireHit(pirates.getFireIndex(), activePlayer.getShipboard(), activePlayer, false, flightBoard);
                                activePlayer = pirates.getNextDefeatedPlayer(activePlayer);
                            }
                            if (activePlayer == null) {
                                pirates.incrementFireIndex();
                                if (pirates.getFireIndex() >= pirates.getCannonFireList().size()) {
                                    pirates.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                } else {
                                    activePlayer = pirates.getDefeatedPlayers().getFirst();
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToRollDice();
                                    for(Player p : pirates.getDefeatedPlayers()) {
                                        VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                        if(vv != activeVirtualView)
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                    }
                                }
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                                for(Player p : pirates.getDefeatedPlayers()) {
                                    VirtualView vv = gameController.getVirtualViews().get(p.getName());
                                    if(vv != activeVirtualView)
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), pirates);
                                }
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());

                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link Slavers} card and manages the interaction flow during its resolution.
     * Handles player responses related to double cannon activations, battery and astronaut removals,
     * reward claiming, and provides the corresponding feedback via virtual views.
     * It coordinates game state transitions based on the combat outcome and maintains
     * the turn order for all active players until the card is resolved.
     *
     * @param slavers the Slavers card currently being resolved
     * @param message the message received from a player during this phase
     * @throws InsufficientAstronautsException if the player attempts to remove astronauts beyond what is available
     */
    @Override
    public void visit(Slavers slavers, Message message) throws InsufficientAstronautsException {
        switch (message) {
            case NumDoubleCannonsActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleCannonsActivation = mess.getNumDoubleCannons();
                    if(numDoubleCannonsActivation > 0) {
                        if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleCannonsActivation) ||
                                (activePlayer.getShipboard().getNumDoubleCannons() < numDoubleCannonsActivation)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                        }
                        else {
                            slavers.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        slavers.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                        if(slavers.checkResult(activePlayer) == 1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the slavers!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the slavers!" + TUI.RESET);
                                }
                            }
                            activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                        } else if(slavers.checkResult(activePlayer) == -1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            if(slavers.getLostAstronauts() >= activePlayer.getShipboard().getCrewNumber()) {
                                activePlayer.getShipboard().removeAllCrew();
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All your crew have been removed!" + TUI.RESET);
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    slavers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                    return;
                                }
                                else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), slavers);
                                        }
                                    }
                                    return;
                                }
                            }
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if(activePlayer == null) {
                                slavers.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), slavers);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesDoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {

                        if (slavers.activateDoubleCannon(activePlayer, x, y)) {
                            if (slavers.getDoubleCannonToActivate() > 0) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                            }
                        }
                        else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case CoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (!slavers.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
                        }
                        if (slavers.getNumDoubleCannonsActivation() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        } else {
                            if(slavers.checkResult(activePlayer) == 1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the slavers!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the slavers!" + TUI.RESET);
                                    }
                                }
                                activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                            } else if(slavers.checkResult(activePlayer) == -1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                if(slavers.getLostAstronauts() >= activePlayer.getShipboard().getCrewNumber()) {
                                    activePlayer.getShipboard().removeAllCrew();
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All your crew have been removed!" + TUI.RESET);
                                    activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                    if(activePlayer == null) {
                                        slavers.setCardResolved(true);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            vv.startErrorCheckingPhaseNotification();
                                        }
                                        gameController.switchToErrorCheckingPhase();
                                        return;
                                    }
                                    else {
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                                            if(vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), slavers);
                                            }
                                        }
                                        return;
                                    }
                                }
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                            } else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    slavers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                                else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), slavers);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case CoordinatesCrewRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {

                        int numAstronautsToRemove = 1;
                        if (!slavers.removeAstronauts(activePlayer, x, y, numAstronautsToRemove)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove astronauts or alien!" + TUI.RESET);
                        }
                        if (slavers.getAstronautsStillToLose() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        } else {
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if (activePlayer == null){
                                slavers.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), slavers);
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ClaimRewardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(mess.getResponse()) {
                        slavers.updateFlightboard(flightBoard, activePlayer);
                    }
                    slavers.setCardResolved(true);
                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                        vv.startErrorCheckingPhaseNotification();
                    }
                    gameController.switchToErrorCheckingPhase();
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link Smugglers} card and handles all interactions during its resolution phase.
     * This includes:
     * <ul>
     *     <li>Managing double cannon activation and battery consumption</li>
     *     <li>Handling reward claiming and goods block loading</li>
     *     <li>Applying penalties when the player loses (removal of goods blocks)</li>
     *     <li>Switching between players and coordinating UI notifications</li>
     * </ul>
     *
     * @param smugglers the Smugglers card being resolved
     * @param message the message received from a player
     */
    @Override
    public void visit(Smugglers smugglers, Message message) {
        switch (message) {
            case NumDoubleCannonsActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleCannonsActivation = mess.getNumDoubleCannons();
                    if(numDoubleCannonsActivation > 0) {
                        if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleCannonsActivation) ||
                                (activePlayer.getShipboard().getNumDoubleCannons() < numDoubleCannonsActivation)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                        }
                        else {
                            smugglers.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    }
                    else {
                        smugglers.saveNumDoubleCannonsActivation(activePlayer, numDoubleCannonsActivation);
                        if(smugglers.checkResult(activePlayer) == 1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the smugglers!" + TUI.RESET);
                                }
                            }
                            if(activePlayer.getShipboard().getNumCargoHolds() > 0)
                                activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "your ship cannot host goods block!" + TUI.RESET);
                                smugglers.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                        }
                        else if (smugglers.checkResult(activePlayer) == -1) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            if(activePlayer.getShipboard().getNumGoodsBlock() > smugglers.getNumCargoLost())
                                activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                            else {
                                activePlayer.getShipboard().removeAllGoodsBlock();
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All your goods block have been removed!" + TUI.RESET);
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    smugglers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                                else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), smugglers);
                                        }
                                    }
                                }
                            }
                        }
                        else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                }
                            }
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            if(activePlayer == null) {
                                smugglers.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), smugglers);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesDoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;

                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (smugglers.activateDoubleCannon(activePlayer, x, y)) {
                            if (smugglers.getDoubleCannonToActivate() > 0) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET);
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case CoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (!smugglers.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
                        }
                        if (smugglers.getNumDoubleCannonsActivation() > 0) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        } else {
                            if(smugglers.checkResult(activePlayer) == 1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + " defeated the smugglers!" + TUI.RESET);
                                    }
                                }
                                if(activePlayer.getShipboard().getNumCargoHolds() > 0)
                                    activeVirtualView.askToClaimReward(gameController.getCurrentAdventureCard());
                                else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "your ship cannot host goods block!" + TUI.RESET);
                                    smugglers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            }
                            else if (smugglers.checkResult(activePlayer) == -1) {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                if(activePlayer.getShipboard().getNumGoodsBlock() > smugglers.getNumCargoLost())
                                    activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                                else {
                                    activePlayer.getShipboard().removeAllGoodsBlock();
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All your goods block have been removed!" + TUI.RESET);
                                    activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                    if(activePlayer == null) {
                                        smugglers.setCardResolved(true);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            vv.startErrorCheckingPhaseNotification();
                                        }
                                        gameController.switchToErrorCheckingPhase();
                                    }
                                    else {
                                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                                            if(vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), smugglers);
                                            }
                                        }
                                    }
                                }
                            }
                            else {
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + activePlayer.getName() + "!" + TUI.RESET);
                                    }
                                }
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if(activePlayer == null) {
                                    smugglers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                                else {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), smugglers);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case CoordinatesGoodsBlockRemovalResponse mess -> {
                int x = mess.getX() - 4;
                int y = mess.getY() - 3;
                if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                    int index = mess.getIndex() - 1;
                    if (!smugglers.removeGoodsBlock(activePlayer, x, y, index)) {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove goods block!" + TUI.RESET);
                    }
                    if (smugglers.getGoodsBlockToRemove() > 0) {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                    } else {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if (activePlayer == null) {
                            smugglers.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                        else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), smugglers);
                                }
                            }
                        }
                    }
                } else {
                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                    activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                    activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                }
            }
            case ClaimRewardResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(mess.getResponse()){
                        smugglers.updateFlightBoard(flightBoard, activePlayer);
                        GoodsBlock goodsBlock = smugglers.getFirstGoodsBlockInRemainingList();
                        if(goodsBlock != null) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                        }
                    }
                    else {
                        smugglers.setCardResolved(true);
                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                            vv.startErrorCheckingPhaseNotification();
                        }
                        gameController.switchToErrorCheckingPhase();
                    }
                }
            }
            case LoadGoodsBlockResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        gb = null;
                        GoodsBlock goodsBlock = smugglers.getFirstGoodsBlockInRemainingList();
                        if(goodsBlock != null) {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                        }
                        else {
                            smugglers.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                    else {
                        int x = mess.getXCoord() - 4;
                        int y = mess.getYCoord() - 3;
                        if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                            int index = mess.getIndex() - 1;
                            if (gb == null)
                                gb = smugglers.getCurrentGoodsBlock();
                            GoodsBlock resultgb = smugglers.loadGoodsBlock(activePlayer, x, y, index, gb);

                            if (resultgb == null) {
                                gb = null;
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.GREEN_BG + "Goods block loaded." + TUI.RESET);
                                GoodsBlock goodsBlock = smugglers.getFirstGoodsBlockInRemainingList();
                                if (goodsBlock != null) {
                                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToLoadGoodBlock(goodsBlock, activePlayer.getShipboard());
                                } else {
                                    smugglers.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            } else if (resultgb == gb){
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
                                activeVirtualView.askToLoadGoodBlock(gb, activePlayer.getShipboard());
                            } else {
                                gb = resultgb;
                                activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage(TUI.GREEN_BG + "Goods block loaded to replace another." + TUI.RESET);
                                activeVirtualView.askToLoadGoodBlock(resultgb, activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                            activeVirtualView.askToLoadGoodBlock(smugglers.getCurrentGoodsBlock(), activePlayer.getShipboard());
                        }
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link StarDust} card. This card has no active effect to process,
     * so the method remains intentionally empty.
     *
     * @param starDust the StarDust card being resolved
     * @param message the message received from a player
     */
    @Override
    public void visit(StarDust starDust, Message message) {}



    /**
     * Visits an {@link Epidemic} card and processes its resolution.
     * This may result in the forced removal of crew members from a player's ship,
     * and can throw an exception if there are not enough astronauts to remove.
     *
     * @param epidemic the Epidemic card being resolved
     * @param message the message received from a player
     * @throws InsufficientAstronautsException if there are not enough astronauts to fulfill the effect
     */
    @Override
    public void visit(Epidemic epidemic, Message message) throws InsufficientAstronautsException {}



    /**
     * Visits a {@link MeteorSwarm} card and handles its complete resolution cycle.
     * <p>
     * This includes:
     * <ul>
     *   <li>Handling dice rolls to determine meteor trajectories</li>
     *   <li>Attempting automatic meteor resolution for each player</li>
     *   <li>Prompting players to use double cannons or shields</li>
     *   <li>Processing manual resolution including battery consumption</li>
     *   <li>Switching turns between players or ending the card if all meteors are resolved</li>
     *   <li>Managing standard requests such as showing shipboards or giving up</li>
     * </ul>
     *
     * @param meteorSwarm the MeteorSwarm adventure card to resolve
     * @param message the message received from a player during this phase
     */
    @Override
    public void visit(MeteorSwarm meteorSwarm, Message message) {
        switch (message) {
            case ThrowDiceResponse mess -> {
                if(mess.getSender().equals(flightBoard.getStandingsPlayerList().getFirst().getName())) {
                    int result = game.rollDice(game.getDice1()) + game.rollDice(game.getDice2());

                    if((meteorSwarm.getMeteorList().get(meteorSwarm.getIndexOfMeteorList()).getDirection() == Coordinate.NORTH) ||
                            (meteorSwarm.getMeteorList().get(meteorSwarm.getIndexOfMeteorList()).getDirection() == Coordinate.SOUTH)) {
                        meteorSwarm.setDiceResult(result - 3);
                    }
                    else
                        meteorSwarm.setDiceResult(result - 4);
                    for(Player p : flightBoard.getStandingsPlayerList()) {
                        VirtualView vv = gameController.getVirtualViews().get(p.getName());
                        vv.showDiceResult(result);
                    }
                    int res = 0;
                    while ((activePlayer != null) && (res == 0)) {
                        res = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(activePlayer);
                        if (res == 0)
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                    }
                    if(activePlayer == null) {
                        meteorSwarm.incrementIndexOfMeteorList();
                        if(meteorSwarm.getIndexOfMeteorList() < meteorSwarm.getMeteorList().size()) {
                            activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                            }
                        }
                        else {
                            meteorSwarm.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                    else {
                        if (res == 1) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToActivateDoubleCannon(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                }
                            }
                        }
                        if (res == 2) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                }
                            }
                        }
                    }
                }
            }
            case DoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    boolean response = mess.getResponse();
                    if(!response) {
                        meteorSwarm.resolveMeteor(activePlayer, response);
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        int res = 0;
                        while ((activePlayer != null) && (res == 0)) {
                            res = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(activePlayer);
                            if (res == 0)
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        }
                        if(activePlayer == null) {
                            meteorSwarm.incrementIndexOfMeteorList();
                            if(meteorSwarm.getIndexOfMeteorList() < meteorSwarm.getMeteorList().size()) {
                                activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                }
                            }
                            else {
                                meteorSwarm.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                        } else {
                            if (res == 1) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToActivateDoubleCannon(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                    }
                                }
                            }
                            if (res == 2) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                    }
                                }
                            }
                        }
                    }
                    else {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        for(VirtualView vv : gameController.getVirtualViews().values()) {
                            if(vv != activeVirtualView) {
                                vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                            }
                        }
                    }
                }
            }
            case CoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (!meteorSwarm.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                        } else {
                            meteorSwarm.resolveMeteor(activePlayer, true);
                            activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            int res = 0;
                            while ((activePlayer != null) && (res == 0)) {
                                res = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(activePlayer);
                                if (res == 0)
                                    activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                            }
                            if (activePlayer == null) {
                                meteorSwarm.incrementIndexOfMeteorList();
                                if (meteorSwarm.getIndexOfMeteorList() < meteorSwarm.getMeteorList().size()) {
                                    activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToRollDice();
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                    }
                                } else {
                                    meteorSwarm.setCardResolved(true);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        vv.startErrorCheckingPhaseNotification();
                                    }
                                    gameController.switchToErrorCheckingPhase();
                                }
                            } else {
                                if (res == 1) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToActivateDoubleCannon(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                        }
                                    }
                                }
                                if (res == 2) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ShieldActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    boolean response = mess.getResponse();
                    if(!response) {
                        meteorSwarm.resolveMeteor(activePlayer, response);
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        int res = 0;
                        while ((activePlayer != null) && (res == 0)) {
                            res = meteorSwarm.tryToResolveMeteorWithoutPlayerIntervention(activePlayer);
                            if (res == 0)
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        }
                        if(activePlayer == null) {
                            meteorSwarm.incrementIndexOfMeteorList();
                            if(meteorSwarm.getIndexOfMeteorList() < meteorSwarm.getMeteorList().size()) {
                                activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                }
                            }
                            else {
                                meteorSwarm.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                        } else {
                            if (res == 1) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToActivateDoubleCannon(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                    }
                                }
                            }
                            if (res == 2) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                                for(VirtualView vv : gameController.getVirtualViews().values()) {
                                    if(vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), meteorSwarm);
                                    }
                                }
                            }
                        }
                    } else {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link CombatZone1} card and handles its full resolution sequence.
     * <p>
     * This includes processing various player responses during the combat phase, such as:
     * <ul>
     *   <li>Choosing how many double engines or double cannons to activate</li>
     *   <li>Selecting coordinates for double cannon activation</li>
     *   <li>Removing batteries to activate components</li>
     *   <li>Removing crew due to insufficient engine power</li>
     *   <li>Rolling dice for cannon fire damage and handling shield activation</li>
     *   <li>Processing standard auxiliary actions like viewing shipboards or giving up</li>
     * </ul>
     * Handles transitions between player turns and shifts to the error-checking phase when complete.
     *
     * @param combatZone1 the {@code CombatZone1} adventure card to resolve
     * @param message the message received from a player during this resolution phase
     * @throws InsufficientAstronautsException if the player lacks enough crew to fulfill a requirement
     */
    @Override
    public void visit(CombatZone1 combatZone1, Message message) throws InsufficientAstronautsException {
        switch (message) {
            case NumDoubleEnginesActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleEnginesActivation = mess.getNumDoubleEngines();
                    if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleEnginesActivation) ||
                            (activePlayer.getShipboard().getNumDoubleEngines() < numDoubleEnginesActivation)) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
                        activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                        return;
                    }
                    combatZone1.getCombatZonePlayer(activePlayer).setNumDoubleEnginesToActivate(numDoubleEnginesActivation);
                    if(numDoubleEnginesActivation > 0) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                    } else {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if(activePlayer != null) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                }
                            }
                        } else {
                            activePlayer = combatZone1.getMinEnginePowerShip(flightBoard);
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least engine power, so you lose 2 crew members!" + TUI.RESET);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if (vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least engine power, so he loses 2 crew members!" + TUI.RESET);
                                }
                            }
                            if (activePlayer.getShipboard().getCrewNumber() > combatZone1.getLostAstronauts()) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                    }
                                }
                            }
                            else {
                                activePlayer.getShipboard().removeAllCrew();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All you crew have been removed!" + TUI.RESET);
                                activePlayer = combatZone1.getCombatZonePlayerList().getFirst().getPlayer();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            case NumDoubleCannonsActivationResponse mess ->  {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleCannonsActivation = mess.getNumDoubleCannons();
                    if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleCannonsActivation) ||
                            (activePlayer.getShipboard().getNumDoubleCannons() < numDoubleCannonsActivation)) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
                        activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                        return;
                    }
                    combatZone1.getCombatZonePlayer(activePlayer).setNumDoubleCannonsToActivate(numDoubleCannonsActivation);
                    if(numDoubleCannonsActivation > 0) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    } else {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if(activePlayer != null) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                }
                            }
                        } else {
                            activePlayer = combatZone1.getMinFirePowerShip(flightBoard);
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least fire power, so you'll be hit by cannon fires!" + TUI.RESET);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if (vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least fire power, so he'll be hit by cannon fires!" + TUI.RESET);
                                }
                            }
                            activeVirtualView.askToRollDice();
                        }
                    }
                }
            }
            case CoordinatesDoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;

                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (combatZone1.getCombatZonePlayer(activePlayer).chooseDoubleCannonToActivate(x, y)) {
                            if (combatZone1.getCombatZonePlayer(activePlayer).getNumDoubleCannonsStillToBeChosenForActivation() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                            } else {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET + "\n" + TUI.RED_BG + "Remember that you must choose different double cannons to activate." + TUI.RESET);
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case DoubleCannonCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;

                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (combatZone1.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            if (combatZone1.getCombatZonePlayer(activePlayer).getNumDoubleCannonsToActivate() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                            } else {
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if (activePlayer != null) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                        }
                                    }
                                } else {
                                    activePlayer = combatZone1.getMinFirePowerShip(flightBoard);
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one the least less fire power, so you'll be hit by cannon fires!" + TUI.RESET);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        if (vv != activeVirtualView) {
                                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one the least less fire power, so he'll be hit by cannon fires!" + TUI.RESET);
                                        }
                                    }
                                    activeVirtualView.askToRollDice();
                                }
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case DoubleEnginesCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (combatZone1.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            if (combatZone1.getCombatZonePlayer(activePlayer).getNumDoubleEnginesToActivate() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                            } else {
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if (activePlayer != null) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                        }
                                    }
                                } else {
                                    activePlayer = combatZone1.getMinEnginePowerShip(flightBoard);
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least engine power, so you lose 2 crew members!" + TUI.RESET);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        if (vv != activeVirtualView) {
                                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least engine power, so he loses 2 crew members!" + TUI.RESET);
                                        }
                                    }
                                    if (activePlayer.getShipboard().getCrewNumber() > combatZone1.getLostAstronauts()) {
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            if (vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                            }
                                        }
                                    }
                                    else {
                                        activePlayer.getShipboard().removeAllCrew();
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All you crew have been removed!" + TUI.RESET);
                                        activePlayer = combatZone1.getCombatZonePlayerList().getFirst().getPlayer();
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            if (vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone1);
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());

                    }
                }
            }
            case CoordinatesCrewRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numAstronautsToRemove = 1;
                        if (combatZone1.minEnginePowerShipPunishment(activePlayer, x, y, numAstronautsToRemove)) {
                            if (combatZone1.getCrewStillToLose() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                            } else {
                                activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove crew members!" + TUI.RESET);
                            activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
                        activeVirtualView.askCoordinatesCrewRemoval(activePlayer.getShipboard());
                    }
                }
            }
            case ThrowDiceResponse mess -> {
                if(activePlayer.getName().equals(mess.getSender())) {
                    int result = game.rollDice(game.getDice1()) + game.rollDice(game.getDice2());
                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                    activeVirtualView.showDiceResult(result);
                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                        if (vv != activeVirtualView) {
                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + mess.getSender() + " is being hit by cannon fire. He rolled the dice and got a " + result + "!" + TUI.RESET);
                        }
                    }
                    int cannonFireIndex = combatZone1.getCannonFireIndex();
                    if((combatZone1.getCannonFireList().get(cannonFireIndex).getDirection() == Coordinate.NORTH) ||
                            (combatZone1.getCannonFireList().get(cannonFireIndex).getDirection() == Coordinate.SOUTH)) {
                        combatZone1.setDiceResult(result - 3);
                    }
                    else
                        combatZone1.setDiceResult(result - 4);
                    if(combatZone1.getCannonFireList().get(cannonFireIndex).isBig()) {
                        Boolean shipProtected = false;
                        combatZone1.minFirePowerShipPunishment(activePlayer, shipProtected);
                        if(combatZone1.getCannonFireIndex() < combatZone1.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        } else {
                            combatZone1.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else if(activePlayer.getShipboard().isProtectedDirection(combatZone1.getCannonFireList().get(cannonFireIndex).getDirection())) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                    } else {
                        Boolean shipProtected = false;
                        combatZone1.minFirePowerShipPunishment(activePlayer, shipProtected);
                        if(combatZone1.getCannonFireIndex() < combatZone1.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        } else {
                            combatZone1.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                }
            }
            case ShieldActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        Boolean shipProtected = false;
                        combatZone1.minFirePowerShipPunishment(activePlayer, shipProtected);
                        if(combatZone1.getCannonFireIndex() < combatZone1.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        }
                        else {
                            combatZone1.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                    else {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                    }
                }
            }
            case ShieldCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (combatZone1.removeBatteriesForShield(activePlayer, x, y)) {
                            Boolean shipProtected = true;
                            combatZone1.minFirePowerShipPunishment(activePlayer, shipProtected);
                            if (combatZone1.getCannonFireIndex() < combatZone1.getCannonFireList().size()) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                            } else {
                                combatZone1.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }

                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());

                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }



    /**
     * Visits a {@link CombatZone2} card and manages its complete resolution flow.
     * <p>
     * This includes:
     * <ul>
     *   <li>Requesting and processing player input on double cannon and engine activations</li>
     *   <li>Handling coordinates for activating components and removing batteries accordingly</li>
     *   <li>Punishing players with the least firepower, engine power, or crew as needed</li>
     *   <li>Resolving cannon fire events including dice rolling and shield activation</li>
     *   <li>Processing standard auxiliary messages like viewing shipboards or giving up</li>
     * </ul>
     * The method ensures proper flow through all sub-phases of CombatZone2, including
     * alternating between players, tracking punishments, and determining when to advance
     * to the error-checking phase.
     *
     * @param combatZone2 the {@code CombatZone2} adventure card being resolved
     * @param message the message received from a player during the combat phase
     */
    @Override
    public void visit(CombatZone2 combatZone2, Message message) {
        switch (message) {
            case NumDoubleCannonsActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleCannonsActivation = mess.getNumDoubleCannons();
                    if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleCannonsActivation) ||
                            (activePlayer.getShipboard().getNumDoubleCannons() < numDoubleCannonsActivation)) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
                        activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                        return;
                    }
                    combatZone2.getCombatZonePlayer(activePlayer).setNumDoubleCannonsToActivate(numDoubleCannonsActivation);
                    if(numDoubleCannonsActivation > 0) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    } else {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if(activePlayer != null) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                }
                            }
                        } else {
                            activePlayer = combatZone2.getMinFirePowerShip(flightBoard);
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least fire power, so you lose 4 flight days!" + TUI.RESET);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if (vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least fire power, so he loses 4 flight days!" + TUI.RESET);
                                }
                            }
                            combatZone2.minFirePowerShipPunishment(activePlayer, flightBoard);
                            activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                }
                            }
                        }
                    }
                }
            }
            case CoordinatesDoubleCannonActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;

                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (combatZone2.getCombatZonePlayer(activePlayer).chooseDoubleCannonToActivate(x, y)) {
                            if (combatZone2.getCombatZonePlayer(activePlayer).getNumDoubleCannonsStillToBeChosenForActivation() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                            } else {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET + "\n" + TUI.RED_BG + "Remember that you must choose different double cannons to activate." + TUI.RESET);
                            activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case DoubleCannonCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;

                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (combatZone2.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            if (combatZone2.getCombatZonePlayer(activePlayer).getNumDoubleCannonsToActivate() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                            } else {
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if (activePlayer != null) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleCannonsActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                        }
                                    }
                                } else {
                                    activePlayer = combatZone2.getMinFirePowerShip(flightBoard);
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least fire power, so you lose 4 flight days!" + TUI.RESET);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        if (vv != activeVirtualView) {
                                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least fire power, so he loses 4 flight days!" + TUI.RESET);
                                        }
                                    }
                                    combatZone2.minFirePowerShipPunishment(activePlayer, flightBoard);
                                    activePlayer = flightBoard.getStandingsPlayerList().getFirst();
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                        }
                                    }
                                }
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(activePlayer.getShipboard());
                    }
                }
            }
            case NumDoubleEnginesActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int numDoubleEnginesActivation = mess.getNumDoubleEngines();
                    if((activePlayer.getShipboard().getNumTotBatteries() < numDoubleEnginesActivation) ||
                            (activePlayer.getShipboard().getNumDoubleEngines() < numDoubleEnginesActivation)) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
                        activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                        return;
                    }
                    combatZone2.getCombatZonePlayer(activePlayer).setNumDoubleEnginesToActivate(numDoubleEnginesActivation);
                    if(numDoubleEnginesActivation > 0) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                    } else {
                        activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                        if(activePlayer != null) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                            for(VirtualView vv : gameController.getVirtualViews().values()) {
                                if(vv != activeVirtualView) {
                                    vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                }
                            }
                        }
                        else {
                            activePlayer = combatZone2.getMinEnginePowerShip(flightBoard);
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least engine power, so you lose 3 goods block!" + TUI.RESET);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if (vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the least engine power, so he loses 3 goods block!" + TUI.RESET);
                                }
                            }
                            if(activePlayer.getShipboard().getNumGoodsBlock() > combatZone2.getGoodsBlockToRemove()) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                    }
                                }
                            }
                            else {
                                activePlayer.getShipboard().removeAllGoodsBlock();
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All you goods block have been removed!" + TUI.RESET);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv != activeVirtualView) {
                                        vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                    }
                                }
                                activePlayer = combatZone2.getMinCrewShip(flightBoard);
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the fewest crew members, so you'll be hit by cannon fires!" + TUI.RESET);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    if (vv != activeVirtualView) {
                                        vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the fewest crew members, so he'll be hit by cannon fires!" + TUI.RESET);
                                    }
                                }
                                activeVirtualView.askToRollDice();
                            }
                        }
                    }
                }
            }
            case DoubleEnginesCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        int numBatteriesToRemove = 1;
                        if (combatZone2.removeBatteries(activePlayer, x, y, numBatteriesToRemove)) {
                            if (combatZone2.getCombatZonePlayer(activePlayer).getNumDoubleEnginesToActivate() > 0) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                            } else {
                                activePlayer = game.setNextActivePlayerInOrder(activePlayer, flightBoard.getStandingsPlayerList());
                                if (activePlayer != null) {
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.askNumDoubleEnginesActivation(activePlayer.getShipboard());
                                    for(VirtualView vv : gameController.getVirtualViews().values()) {
                                        if(vv != activeVirtualView) {
                                            vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                        }
                                    }
                                } else {
                                    activePlayer = combatZone2.getMinEnginePowerShip(flightBoard);
                                    activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                    activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one the least engine power, so you lose 3 goods block!" + TUI.RESET);
                                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                                        if (vv != activeVirtualView) {
                                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one the least engine power, so he loses 3 goods block!" + TUI.RESET);
                                        }
                                    }
                                    if(activePlayer.getShipboard().getNumGoodsBlock() > combatZone2.getGoodsBlockToRemove()) {
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            if (vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                            }
                                        }
                                    }
                                    else {
                                        activePlayer.getShipboard().removeAllGoodsBlock();
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "All you goods block have been removed!" + TUI.RESET);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            if (vv != activeVirtualView) {
                                                vv.resolvingCardPhaseNotification(activePlayer.getName(), combatZone2);
                                            }
                                        }
                                        activePlayer = combatZone2.getMinCrewShip(flightBoard);
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the fewest crew members, so you'll be hit by cannon fires!" + TUI.RESET);
                                        for (VirtualView vv : gameController.getVirtualViews().values()) {
                                            if (vv != activeVirtualView) {
                                                vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the fewest crew members, so he'll be hit by cannon fires!" + TUI.RESET);
                                            }
                                        }
                                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                        activeVirtualView.askToRollDice();
                                    }
                                }
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(activePlayer.getShipboard());

                    }
                }
            }
            case CoordinatesGoodsBlockRemovalResponse mess -> {
                int x = mess.getX() - 4;
                int y = mess.getY() - 3;
                if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                    int index = mess.getIndex() - 1;
                    if (combatZone2.minEnginePowerShipPunishment(activePlayer, x, y, index)) {
                        if (combatZone2.getGoodsBlockToRemove() > 0) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());
                        } else {
                            activePlayer = combatZone2.getMinCrewShip(flightBoard);
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the fewest crew members, so you'll be hit by cannon fires!" + TUI.RESET);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                if (vv != activeVirtualView) {
                                    vv.showGenericMessage("\n" + TUI.YELLOW_BG + activePlayer.getName() + "'s ship is the one with the fewest crew members, so he'll be hit by cannon fires!" + TUI.RESET);
                                }
                            }
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        }
                    } else {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove goods block!" + TUI.RESET);
                        activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());

                    }
                } else {
                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                    activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                    activeVirtualView.askCoordinatesToRemoveGoodBlock(activePlayer.getShipboard());

                }
            }
            case ThrowDiceResponse mess -> {
                if(activePlayer.getName().equals(mess.getSender())) {
                    int result = game.rollDice(game.getDice1()) + game.rollDice(game.getDice2());
                    activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());
                    activeVirtualView.showDiceResult(result);
                    for (VirtualView vv : gameController.getVirtualViews().values()) {
                        if (vv != activeVirtualView) {
                            vv.showGenericMessage("\n" + TUI.YELLOW_BG + mess.getSender() + " is being hit by cannon fire. He rolled the dice and got a " + result + "!" + TUI.RESET);
                        }
                    }
                    int cannonFireIndex = combatZone2.getCannonFireIndex();
                    if((combatZone2.getCannonFireList().get(cannonFireIndex).getDirection() == Coordinate.NORTH) ||
                            (combatZone2.getCannonFireList().get(cannonFireIndex).getDirection() == Coordinate.SOUTH)) {
                        combatZone2.setDiceResult(result - 3);
                    }
                    else
                        combatZone2.setDiceResult(result - 4);
                    if(combatZone2.getCannonFireList().get(cannonFireIndex).isBig()) {
                        Boolean shipProtected = false;
                        combatZone2.minCrewMemberShipPunishment(activePlayer, shipProtected);
                        if(combatZone2.getCannonFireIndex() < combatZone2.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        }
                        else {
                            combatZone2.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    } else if(activePlayer.getShipboard().isProtectedDirection(combatZone2.getCannonFireList().get(cannonFireIndex).getDirection())) {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askToActivateShield(activePlayer.getShipboard());
                    } else {
                        Boolean shipProtected = false;
                        combatZone2.minCrewMemberShipPunishment(activePlayer, shipProtected);
                        if(combatZone2.getCannonFireIndex() < combatZone2.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        }
                        else {
                            combatZone2.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                }
            }
            case ShieldActivationResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    if(!mess.getResponse()) {
                        Boolean shipProtected = false;
                        combatZone2.minCrewMemberShipPunishment(activePlayer, shipProtected);
                        if(combatZone2.getCannonFireIndex() < combatZone2.getCannonFireList().size()) {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.askToRollDice();
                        }
                        else {
                            combatZone2.setCardResolved(true);
                            for (VirtualView vv : gameController.getVirtualViews().values()) {
                                vv.startErrorCheckingPhaseNotification();
                            }
                            gameController.switchToErrorCheckingPhase();
                        }
                    }
                    else {
                        activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                    }
                }
            }
            case ShieldCoordinatesBatteryComponentRemovalResponse mess -> {
                if(activePlayer.getName().equals(message.getSender())) {
                    int x = mess.getX() - 4;
                    int y = mess.getY() - 3;
                    if(x > 0 && x < 6 && y > 0 && y < 8 ) {
                        if (combatZone2.removeBatteriesForShield(activePlayer, x, y)) {
                            Boolean shipProtected = true;
                            combatZone2.minCrewMemberShipPunishment(activePlayer, shipProtected);
                            if (combatZone2.getCannonFireIndex() < combatZone2.getCannonFireList().size()) {
                                activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                                activeVirtualView.askToRollDice();
                            } else {
                                combatZone2.setCardResolved(true);
                                for (VirtualView vv : gameController.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                gameController.switchToErrorCheckingPhase();
                            }
                        } else {
                            activeVirtualView = game.getVirtualViews().get(activePlayer.getName());
                            activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
                            activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());
                        }
                    } else {
                        activeVirtualView = gameController.getVirtualViews().get(activePlayer.getName());

                        activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
                        activeVirtualView.askCoordinatesBatteryComponentRemovalForShieldActivation(activePlayer.getShipboard());

                    }
                }
            }
            case ShowFlightboardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showFlightboard(flightBoard);
                } else {
                    activeVirtualView.showFlightboard(flightBoard);
                }

            }
            case GiveUpRequest mess -> {
                flightBoard.addPlayerToPlayerWhoWantsToGiveUpList(game.getFlightBoard().getPlayerByNickname(message.getSender()));
                for (VirtualView vv : gameController.getVirtualViews().values()) {
                    if (vv == game.getVirtualViews().get(mess.getSender())){
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");

                    }
                    else
                        vv.showGenericMessage("\n\n" + TUI.YELLOW_BG + message.getSender() + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
                }
            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                } else {
                    activeVirtualView.showGenericMessage("This is your ship:");
                    activeVirtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
                }
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                activeVirtualView = gameController.getVirtualViews().get(sender);
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                } else {
                    activeVirtualView.chooseShipboardToShowNotification(otherPlayers);
                }
            }
            case ShowPlayersShipboard mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                } else {
                    activeVirtualView.showGenericMessage("This is the ship of " + nameChosen);
                    activeVirtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
                }

            }
            case ShowCurrentAdventureCardRequest mess -> {
                activeVirtualView = gameController.getVirtualViews().get(mess.getSender());
                if(activeVirtualView == null) {
                    activeVirtualView = gameController.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                } else {
                    activeVirtualView.showAdventureCard(gameController.getCurrentAdventureCard());
                }

            }
            default -> {
                activeVirtualView = gameController.getVirtualViews().get(message.getSender());
                activeVirtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }
}