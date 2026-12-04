package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.util.ArrayList;
import java.util.List;

/**
 * Game phase that checks ship validity after the building phase.
 * Validates ship structure, connectors, engines, and cabin configuration.
 * Transitions to the next phase if all ships are valid or corrections are completed.
 *
 * @author Bona
 * @author Boccolini
 */
public class ErrorCheckingPhase implements GamePhase {
    private final Game game;
    private final GameController controller;
    private int numOfCorrectShips;
    private boolean firstTime = true;
    private boolean result = false;
    private final String errorCheckingLock = "";


    /**
     * Constructs the error checking phase using the given {@link GameController}.
     * It initializes references to the current {@link Game} and prepares to track valid ships.
     *
     * @param controller the main game controller handling the current match
     */
    public ErrorCheckingPhase(GameController controller) {
        game = controller.getGame();
        this.controller = controller;
        this.numOfCorrectShips = 0;
    }


    /**
     * Checks all players' ships for structural and configuration errors.
     * Notifies players of any detected issues. If all ships are correct,
     * advances to either the ship filling or elimination checking phase.
     */
    public void checkError() {
        synchronized (errorCheckingLock) {
            List<Player> playersCopy = new ArrayList<>(game.getPlayers());

            for (Player player : playersCopy) {
                VirtualView virtualView = game.getVirtualView(player.getName());
                if (player.getShipboard().checkSplitShip()) {
                    virtualView.splitShipNotification(player.getShipboard());
                } else if (!player.getShipboard().checkAdjacentConnectorsCompatibility()) {
                    virtualView.connectorsErrorNotification(player.getShipboard());
                } else if (!player.getShipboard().checkEnginesOrientation()) {
                    virtualView.enginesErrorNotification(player.getShipboard());
                } else if (!player.getShipboard().checkEmptyTiles()) {
                    virtualView.emptySpaceErrorNotification(player.getShipboard());
                } else {
                    virtualView.shipbordOkNotification(player.getShipboard());

                    numOfCorrectShips++;
                    if (numOfCorrectShips != game.getPlayers().size()) {
                        virtualView.waitOtherPlayersToFinish();
                    }

                }
            }

            if (numOfCorrectShips == game.getPlayers().size() && firstTime) {
                numOfCorrectShips = 0;
                firstTime = false;

                for (int i = 0; i < game.getPlayers().size() && !result; i++) {
                    Shipboard shipboard = game.getPlayers().get(i).getShipboard();

                    if (shipboard.checkEmptyCabins()) {
                        result = true;
                    }
                }

                if (result) {

                    controller.switchToShipFillingPhase();
                    game.getFlightBoard().changeStandings();

                    for (VirtualView vv : controller.getVirtualViews().values()) {
                        vv.startShipFillingPhase();
                    }
                } else {

                    for (VirtualView vv : controller.getVirtualViews().values()) {
                        vv.showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
                    }

                    controller.switchToEliminationCheckingPhase();

                }

            } else if (numOfCorrectShips == game.getPlayers().size() && !firstTime) {
                numOfCorrectShips = 0;
                controller.switchToEliminationCheckingPhase();
            }
        }
    }


    /**
     * Re-checks a single player's ship after a manual correction.
     * Notifies the player of remaining errors or marks the ship as valid.
     * If all ships are valid, proceeds to the next game phase.
     *
     * @param player the player whose ship should be re-evaluated
     */
    public void checkSinglePlayerError(Player player) {
        synchronized (errorCheckingLock) {

            VirtualView virtualView = game.getVirtualView(player.getName());
            if (player.getShipboard().checkSplitShip()) {
                virtualView.splitShipNotification(player.getShipboard());
            } else if (!player.getShipboard().checkAdjacentConnectorsCompatibility()) {
                virtualView.connectorsErrorNotification(player.getShipboard());
            } else if (!player.getShipboard().checkEnginesOrientation()) {
                virtualView.enginesErrorNotification(player.getShipboard());
            } else if (!player.getShipboard().checkEmptyTiles()) {
                virtualView.emptySpaceErrorNotification(player.getShipboard());
            } else {
                virtualView.shipbordOkNotification(player.getShipboard());

                numOfCorrectShips++;
                if (numOfCorrectShips != game.getPlayers().size()) {
                    virtualView.waitOtherPlayersToFinish();
                }
            }

            if (numOfCorrectShips == game.getPlayers().size() && firstTime) {
                numOfCorrectShips = 0;
                firstTime = false;

                for (int i = 0; i < game.getPlayers().size() && !result; i++) {
                    Shipboard shipboard = game.getPlayers().get(i).getShipboard();

                    if (shipboard.checkEmptyCabins()) {
                        result = true;
                    }
                }

                if (result) {

                    controller.switchToShipFillingPhase();
                    game.getFlightBoard().changeStandings();

                    for (VirtualView vv : controller.getVirtualViews().values()) {
                        vv.startShipFillingPhase();
                    }
                } else {

                    for (VirtualView vv : controller.getVirtualViews().values()) {
                        vv.showGenericMessage(TUI.GREEN_BG + "All the ships are already filled up!" + TUI.RESET);
                    }

                    controller.switchToEliminationCheckingPhase();

                }

            } else if (numOfCorrectShips == game.getPlayers().size() && !firstTime) {
                numOfCorrectShips = 0;
                controller.switchToEliminationCheckingPhase();
            }
        }
    }



    @Override
    public void handleMessage(Message message) {
        VirtualView virtualView = game.getVirtualView(message.getSender());
        if (virtualView == null) {
            virtualView = controller.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
        }

        switch (message) {
            case CoordinatesToDestroyBranch mess -> {
                Player player = game.getFlightBoard().getPlayerByNickname(mess.getSender());
                Shipboard shipboard = player.getShipboard();
                int row = mess.getRow() - 4;
                int col = mess.getCol() - 3;


                if(row > 0 && row < 6 && col > 0 && col < 8) {
                    if(shipboard.getShip()[row][col].getPlacedPiece().isPresent()) {
                        virtualView.showGenericMessage(TUI.GREEN_BG + "Branch removed." + TUI.RESET);
                        shipboard.destroyBranch(row, col);
                        checkSinglePlayerError(player);
                    }
                    else {
                        virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point to an empty space, try again!" + TUI.RESET);
                        virtualView.splitShipNotification(shipboard);
                    }
                } else {
                    virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point out of bounds, try again!" + TUI.RESET);
                    virtualView.splitShipNotification(shipboard);
                }


            }
            case RemovePieceRequest mess -> {
                Player player = game.getFlightBoard().getPlayerByNickname(mess.getSender());
                Shipboard shipboard = player.getShipboard();
                int row = mess.getRow() - 4;
                int col = mess.getCol() - 3;


                if(row > 0 && row < 6 && col > 0 && col < 8) {
                    if(shipboard.getShip()[row][col].getPlacedPiece().isPresent()) {
                        virtualView.showGenericMessage(TUI.GREEN_BG + "Piece removed." + TUI.RESET);
                        shipboard.destroy(row, col);
                        checkSinglePlayerError(player);
                    }
                    else {
                        virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point to an empty space, try again!" + TUI.RESET);
                        virtualView.errorNotification(shipboard, mess.getResponse());
                    }
                } else {
                    virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The coordinates point out of bounds, try again!" + TUI.RESET);
                    virtualView.errorNotification(shipboard, mess.getResponse());
                }


            }
            case ShowMyShipboardRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                virtualView.showGenericMessage("This is your ship:");
                virtualView.showShipboardResponse(shipboard, game.getFlightBoard().getPlayerByNickname(mess.getSender()).getTotCredits(), null);
            }
            case ShowAnotherShipboardRequest mess -> {
                String sender = mess.getSender();
                List<String> otherPlayers = new ArrayList<>();
                for (Player player : game.getFullPlayerList()) {
                    if (!player.getName().equals(sender)) {
                        otherPlayers.add(player.getName());
                    }
                }
                virtualView.chooseShipboardToShowNotification(otherPlayers);
            }
            case ShowPlayersShipboard mess -> {
                String nameChosen = mess.getNameChosen();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nameChosen).getShipboard();
                virtualView.showGenericMessage("This is the ship of " + nameChosen);
                virtualView.showShipboardResponse(shipboard, null, game.getFlightBoard().getPlayerByNickname(nameChosen).getLastCredits());
            }
            case ShowCurrentAdventureCardRequest mess -> {
                virtualView.showGenericMessage(TUI.RED_BG + "The Adventure Card has not been drawn yet!" + TUI.RESET);
                virtualView.showCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet();

            }
            default -> {
                virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }

    public void setFirstTime_forTest(boolean firstTime) {this.firstTime = firstTime;}
    public void setNumOfCorrectShips_forTest(int numOfCorrectShips) {this.numOfCorrectShips = numOfCorrectShips;}
    public int getNumOfCorrectShips_forTest() {return numOfCorrectShips;}
}
