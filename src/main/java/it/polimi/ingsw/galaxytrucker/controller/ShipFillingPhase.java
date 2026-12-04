package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.CabinChosenMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseCrewBasedOnOthersMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseToFillCabinRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.util.ArrayList;
import java.util.List;


/**
 * Represents the ship filling phase of the game, where players assign astronauts or aliens
 * to their ship cabins. Players may choose to fill their cabins independently or take turns.
 *
 * This phase handles all logic related to crew placement, turn management, and transitions
 * to the next phase once all ships are filled.
 *
 * Supports displaying players' shipboards and interacting with specific cabin positions.
 *
 * @author teobotti
 */
public class ShipFillingPhase implements GamePhase{
    private final Game game;
    private final GameController controller;
    private int noCount = 0;
    private int filledShips = 0;
    private boolean fillInOrder = false;
    private final String shipFillingLock = "";

    /**
     * Constructs the ship filling phase, responsible for managing the placement of astronauts and aliens
     * into cabins based on players' choices, either in order or independently.
     *
     * @param controller the {@link GameController} managing the match state
     */
    public ShipFillingPhase(GameController controller) {
        game = controller.getGame();
        this.controller = controller;
    }


    @Override
    public void handleMessage(Message message) {
        VirtualView virtualView = game.getVirtualView(message.getSender());
        switch (message) {
            case ChooseCrewBasedOnOthersMessage mess -> {
                synchronized (shipFillingLock) {
                    if (!fillInOrder) {
                        if (!mess.getChoice()) {

                            noCount++;
                            if (noCount == game.getPlayers().size()) {
                                for (VirtualView vv : controller.getVirtualViews().values()) {
                                    vv.showGenericMessage(TUI.GREEN_BG + "Everyone chooses independently." + TUI.RESET);
                                    Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(controller.getNicknameFromVirtualView(vv)).getShipboard();

                                    if (shipboard.checkEmptyCabins()) {
                                        vv.indipendentCrewChoiceNotification();
                                    } else {
                                        filledShips++;
                                        vv.showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
                                        vv.waitOtherPlayersToFinish();
                                    }
                                }
                                if (filledShips == game.getPlayers().size()) {
                                    for (VirtualView vv : controller.getVirtualViews().values()) {
                                        vv.showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);
                                    }
                                    controller.switchToEliminationCheckingPhase();

                                }
                            } else {
                                virtualView.waitOtherPlayersToFinish();
                            }

                        } else {
                            fillInOrder = true;

                            String firstPlayer = null;
                            boolean done = false;


                            for (Player player : game.getPlayers()) {
                                Shipboard shipboard = player.getShipboard();
                                if (shipboard.checkEmptyCabins()) {
                                    firstPlayer = player.getName();
                                    break;
                                }
                            }


                            for (VirtualView vv : controller.getVirtualViews().values()) {
                                String nickname = controller.getNicknameFromVirtualView(vv);
                                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(nickname).getShipboard();

                                if (shipboard.checkEmptyCabins()) {
                                    if (nickname.equals(firstPlayer)) {
                                        vv.showGenericMessage("");
                                        vv.showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
                                        vv.indipendentCrewChoiceNotification();
                                    } else {
                                        vv.showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + firstPlayer + "'s turn." + TUI.RESET);
                                        vv.waitOtherPlayersToFinish();
                                    }
                                } else {
                                    filledShips++;
                                    if (firstPlayer != null) {
                                        vv.showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + firstPlayer + "'s turn." + TUI.RESET);
                                    }
                                    vv.showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
                                    vv.waitOtherPlayersToFinish();
                                }
                            }
                            if (filledShips == game.getPlayers().size()) {
                                for (VirtualView vv : controller.getVirtualViews().values()) {
                                    vv.showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);
                                }
                                controller.switchToEliminationCheckingPhase();
                            }
                        }
                    }
                }
            }
            case ChooseToFillCabinRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                virtualView.chooseCabinToFillNotification(shipboard);
            }
            case CabinChosenMessage mess -> {
                boolean result;
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                result = shipboard.placeCrew(mess.getRow() - 4, mess.getCol() - 3, mess.getChoice());
                if(!result) {
                    virtualView.showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
                } else {
                    virtualView.showGenericMessage(TUI.GREEN_BG + "Cabin filled." + TUI.RESET);
                }
                if(shipboard.checkEmptyCabins()) {
                    virtualView.unlockMenuNotification();
                } else {
                    synchronized (shipFillingLock) {
                        virtualView.showGenericMessage(TUI.GREEN_BG + "Your ship has been filled." + TUI.RESET);
                        filledShips++;
                        if (filledShips == game.getPlayers().size()) {
                            for (VirtualView vv : controller.getVirtualViews().values()) {
                                vv.showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);
                            }
                            controller.switchToEliminationCheckingPhase();

                        } else {
                            if (fillInOrder) {
                                Player player = game.getFlightBoard().getNextPlayer(game.getFlightBoard().getPlayerByNickname(mess.getSender()));
                                while (!player.getShipboard().checkEmptyCabins()) {
                                    player = game.getFlightBoard().getNextPlayer(game.getFlightBoard().getPlayerByNickname(player.getName()));
                                }
                                VirtualView virtualViewNextPlayer = controller.getVirtualViews().get(player.getName());
                                virtualViewNextPlayer.showGenericMessage("");
                                virtualViewNextPlayer.showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
                                virtualViewNextPlayer.indipendentCrewChoiceNotification();

                            }
                            virtualView.waitOtherPlayersToFinish();
                        }
                    }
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
                for (Player player : game.getPlayers()) {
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
            default -> {
                virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }
}
