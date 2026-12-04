package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.*;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.util.ArrayList;
import java.util.List;


/**
 * Game phase responsible for checking player elimination conditions.
 * Handles give-up actions, validates survival status, and transitions to the next phase.
 * Players may be eliminated due to missing crew, being lapped, or ship destruction.
 *
 * @author Bona
 * @author Gioffreda
 * @author Boccolini
 * @author teobotti
 */
public class EliminationCheckingPhase implements GamePhase {
    private final GameController controller;
    private final Game game;
    private final FlightBoard flightBoard;
    private int numResponses = 0;
    private int numGiveUpPlayers = 0;
    private List<Player> copy = new ArrayList<>();
    private final String giveUpLock = "";



    /**
     * Constructs the elimination checking phase with the given game controller.
     * Initializes access to the {@link Game} instance and the {@link FlightBoard}.
     *
     * @param controller the main game controller managing the match
     */
    public EliminationCheckingPhase(GameController controller) {
        this.controller = controller;
        game = controller.getGame();
        flightBoard = game.getFlightBoard();
    }



    @Override
    public void handleMessage(Message message) {
        VirtualView virtualView = game.getVirtualView(message.getSender());
        if (virtualView == null) {
            virtualView = controller.getVirtualViewsOfPlayersWhoGaveUp().get(message.getSender());
        }

        switch (message) {
            case ShowFlightboardRequest mess -> {
                virtualView.showFlightboard(flightBoard);
            }
            case GiveUpRequest mess -> {
                synchronized (giveUpLock) {
                    if (mess.getGiveUp()) {
                        numResponses++;
                        numGiveUpPlayers++;

                        for (VirtualView vv : controller.getVirtualViews().values()) {
                            vv.playerGiveUpNotification(mess.getSender());
                        }

                        controller.handleGiveUpRequest(mess);

                    } else {
                        numResponses++;
                    }
                    if (numResponses == game.getPlayers().size() + numGiveUpPlayers && !game.getPlayers().isEmpty()) {
                        numResponses = 0;
                        numGiveUpPlayers = 0;

                        controller.startResolvingCardPhase();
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



    /**
     * Checks and handles player eliminations based on various conditions such as:
     * - declaring 0 engine power during Open Space card
     * - giving up voluntarily
     * - having no astronauts remaining
     * - being lapped on the flight track
     * - having a completely destroyed ship
     *
     * If all players are eliminated or give up, switches to the end phase.
     */
    public void checkElimination() {
        // During Open Space card, if engine power = 0 the players are added to the playersWhoGaveUpList, but not yet removed from the flight board
        // Proceeding to remove them from the flight board at this point
        for (Player player : flightBoard.getPlayerWhoWantsToGiveUp()) {

            VirtualView view = game.getVirtualView(player.getName());

            if(!controller.getVirtualViewsOfPlayersWhoGaveUp().containsKey(player.getName())){
                controller.addVirtualViewToVirtualViewsOfPlayerWhoGaveUp(view, player);

                controller.getVirtualViews().remove(player.getName());

                controller.getVirtualViewsOfPlayersWhoGaveUp().get(player.getName()).playerGiveUpNotification(player.getName());

                flightBoard.getPlayersWhoGaveUpList().add(player);
                game.removePlayer(player.getName(), view);
            }

            if (controller.getVirtualViewsOfPlayersWhoGaveUp().size() == controller.getGame().getFullPlayerList().size()) {
                controller.switchToEndPhase();
                return;
            }
        }


        copy = List.copyOf(flightBoard.getStandingsPlayerList());


        // Players are eliminated if they have 0 astronauts (aliens don't count) left on the ship
        for(Player player : copy) {
            player.getShipboard().updateNumAstronauts();
            player.getShipboard().updateNumAliens();
            if(player.getShipboard().getNumTotAstronauts() == 0) {
                for(VirtualView vv : controller.getVirtualViews().values()) {
                    vv.playerEliminationNotification(player.getName(), "insufficient number of astronauts!");
                }
                VirtualView view = game.getVirtualView(player.getName());

                if(!controller.getVirtualViewsOfPlayersWhoGaveUp().containsKey(player.getName())){
                    controller.addVirtualViewToVirtualViewsOfPlayerWhoGaveUp(view, player);

                    controller.getVirtualViews().remove(player.getName());

                    controller.getVirtualViewsOfPlayersWhoGaveUp().get(player.getName()).playerGiveUpNotification(player.getName());

                    flightBoard.getPlayersWhoGaveUpList().add(player);
                    game.removePlayer(player.getName(), view);
                }

                if(controller.getVirtualViewsOfPlayersWhoGaveUp().size() == controller.getGame().getFullPlayerList().size()) {
                    controller.switchToEndPhase();
                    return;
                }

            }
        }

        // Elimination of players getting lapped
        if (!flightBoard.getStandingsPlayerList().isEmpty()) {
            Player leader = flightBoard.getStandingsPlayerList().getFirst();

            copy = List.copyOf(flightBoard.getStandingsPlayerList());

            for (int i = 1; i < copy.size(); i++) {
                if (leader.getShipboard().getRocket().getTotFlightDays() > copy.get(i).getShipboard().getRocket().getTotFlightDays() + flightBoard.getNumTrackSlot()) {
                    Player player = copy.get(i);
                    for (VirtualView vv : controller.getVirtualViews().values()) {
                        vv.playerEliminationNotification(player.getName(), "lapped by another player!");
                    }

                    VirtualView view = game.getVirtualView(player.getName());

                    if(!controller.getVirtualViewsOfPlayersWhoGaveUp().containsKey(player.getName())){
                        controller.addVirtualViewToVirtualViewsOfPlayerWhoGaveUp(view, player);

                        controller.getVirtualViews().remove(player.getName());

                        controller.getVirtualViewsOfPlayersWhoGaveUp().get(player.getName()).playerGiveUpNotification(player.getName());

                        flightBoard.getPlayersWhoGaveUpList().add(player);
                        game.removePlayer(player.getName(), view);
                    }

                    if(controller.getVirtualViewsOfPlayersWhoGaveUp().size() == controller.getGame().getFullPlayerList().size()) {
                        controller.switchToEndPhase();
                        return;
                    }

                }
            }
        }

        copy = List.copyOf(flightBoard.getStandingsPlayerList());

        for(Player player : copy) {
            boolean res = false;
            for(int i=0; i<6 && !res; i++)
                for(int j=0; j<8 && !res; j++)
                    if(player.getShipboard().getShip()[i][j].getPlacedPiece().isPresent())
                        res = true;
            if(!res) {
                for(VirtualView vv : controller.getVirtualViews().values()) {
                    vv.playerEliminationNotification(player.getName(), "ship completely destroyed!");
                }
                VirtualView view = game.getVirtualView(player.getName());

                if(!controller.getVirtualViewsOfPlayersWhoGaveUp().containsKey(player.getName())){
                    controller.addVirtualViewToVirtualViewsOfPlayerWhoGaveUp(view, player);

                    controller.getVirtualViews().remove(player.getName());

                    controller.getVirtualViewsOfPlayersWhoGaveUp().get(player.getName()).playerGiveUpNotification(player.getName());

                    flightBoard.getPlayersWhoGaveUpList().add(player);
                    game.removePlayer(player.getName(), view);
                }

                if(controller.getVirtualViewsOfPlayersWhoGaveUp().size() == controller.getGame().getFullPlayerList().size()) {
                    controller.switchToEndPhase();
                    return;
                }

            }
        }
        for (VirtualView vv : controller.getVirtualViews().values()) {
            vv.giveUpMenuNotification();
        }

    }

}
