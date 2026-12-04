package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.*;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.StartFirstTimerRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents the draw phase of the game.
 * During this phase, players assemble their shipboards by placing components,
 * choosing face-up or standby pieces, and interacting with the drawing system.
 *
 * It also manages:
 * - Timer-related messages
 * - Viewing adventure cards
 * - Choosing rocket starting positions
 * - Ship validation and player readiness
 *
 * Once all players are done assembling their ships, the game transitions to the error checking phase.
 *
 * @author teobotti
 */
public class DrawPhase implements GamePhase {
    GameController controller;
    private Game game;
    private int playersDone = 0;
    private final String positionChoiceLock = "";


    /**
     * Constructs the draw phase of the game, initializing references to the controller and game state.
     *
     * @param controller the {@link GameController} managing the current match
     */
    public DrawPhase(GameController controller) {
        this.controller = controller;
        game = controller.getGame();
    }



    @Override
    public void handleMessage(Message message) {
        VirtualView virtualView = game.getVirtualView(message.getSender());
        switch(message) {
            case StartFirstTimerRequest mess -> {
                // The timer also manages the sending of messages
                controller.startTimer(virtualView);
            }
            case StartTimerRequest mess -> {
                // The timer also manages the sending of messages
                controller.startTimer(virtualView);
            }
            case DrawPieceRequest mess -> {
                Piece drawnPiece = game.getPiecesDeck().drawPiece();
                virtualView.askPieceFate(drawnPiece, true);
                // Null checking takes place in TUI Class
            }
            case ShowFaceUpPiecesRequest mess -> {
                List<Piece> faceUpPieces = game.getFaceUpPieces();
                virtualView.showFaceUpPieces(faceUpPieces);
            }
            case ChooseFromFaceUpPiecesRequest mess -> {
                List<Piece> faceUpPieces = game.getFaceUpPieces();
                virtualView.faceUpPiecesNotification(faceUpPieces);
            }
            case ChooseFromStandbyPiecesRequest mess -> {
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                List<Piece> standbyPieces = shipboard.getStandbyPieces();
                virtualView.chooseFromStandbyPiecesNotification(standbyPieces);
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
            case WatchCardsRequest mess -> {
                Player player = game.getFlightBoard().getPlayerByNickname(mess.getSender());
                if (player.isFirstPiecePlaced()) {
                    int index = mess.getDeckNumber();
                    ThreeCardsDeck threeCardsDeck = game.getThreeCardsDeckByIndex(index);
                    if (threeCardsDeck.isVisible()) {
                        threeCardsDeck.setVisible(false);
                        virtualView.showGenericMessage("Three cards deck is visible");
                        virtualView.showThreeCardsDeck(threeCardsDeck, index);
                    } else {
                        virtualView.showGenericMessage(TUI.RED_BG + "Someone is already watching this deck!" + TUI.RESET);
                        virtualView.showThreeCardsDeck(null, -1);
                    }
                } else {
                    virtualView.showGenericMessage(TUI.RED_BG + "You need to place at least one piece first!" + TUI.RESET);
                    virtualView.showThreeCardsDeck(null, -1);
                }
            }
            case EndMyDrawingPhaseRequest mess -> {
                String sender = mess.getSender();
                controller.broadcastMessage(TUI.GREEN_BG + sender + " completed his ship!" + TUI.RESET);
                virtualView.endDrawingPhaseNotification();
            }
            case ChooseStartingPositionRequest mess -> {
                    int position = mess.getPosition();
                    TrackSlot[] path = game.getFlightBoard().getPath();
                    Player player = game.getFlightBoard().getPlayerByNickname(mess.getSender());
                    if (position > game.getPlayers().size()) {
                        virtualView.showGenericMessage(TUI.RED_BG + "You can't put the rocket in this position, there are fewer players!" + TUI.RESET);
                        virtualView.chooseStartingPositionNotification();
                    } else {
                        synchronized (positionChoiceLock) {
                            switch (position) {
                                case 1 -> {
                                    if (path[6].isOccupied()) {
                                        virtualView.showGenericMessage(TUI.RED_BG + "Someone already occupied this position!" + TUI.RESET);
                                        virtualView.chooseStartingPositionNotification();
                                        return;
                                    } else {
                                        playersDone++;
                                        path[6].setOccupied();
                                        player.getShipboard().getRocket().setCurrentPosition(path[6]);
                                        player.getShipboard().getRocket().setTotFlightDays(6);
                                        player.setShipCompleted(true);
                                        player.getShipboard().moveEveryPieceFromStandByToScraps();
                                    }
                                }
                                case 2 -> {
                                    if (path[3].isOccupied()) {
                                        virtualView.showGenericMessage(TUI.RED_BG + "Someone already occupied this position!" + TUI.RESET);
                                        virtualView.chooseStartingPositionNotification();
                                        return;
                                    } else {
                                        playersDone++;
                                        path[3].setOccupied();
                                        player.getShipboard().getRocket().setCurrentPosition(path[3]);
                                        player.getShipboard().getRocket().setTotFlightDays(3);
                                        player.setShipCompleted(true);
                                        player.getShipboard().moveEveryPieceFromStandByToScraps();
                                    }
                                }
                                case 3 -> {
                                    if (path[1].isOccupied()) {
                                        virtualView.showGenericMessage(TUI.RED_BG + "Someone already occupied this position!" + TUI.RESET);
                                        virtualView.chooseStartingPositionNotification();
                                        return;
                                    } else {
                                        playersDone++;
                                        path[1].setOccupied();
                                        player.getShipboard().getRocket().setCurrentPosition(path[1]);
                                        player.getShipboard().getRocket().setTotFlightDays(1);
                                        player.setShipCompleted(true);
                                        player.getShipboard().moveEveryPieceFromStandByToScraps();
                                    }
                                }
                                case 4 -> {
                                    if (path[0].isOccupied()) {
                                        virtualView.showGenericMessage(TUI.RED_BG + "Someone already occupied this position!" + TUI.RESET);
                                        virtualView.chooseStartingPositionNotification();
                                        return;
                                    } else {
                                        playersDone++;
                                        path[0].setOccupied();
                                        player.getShipboard().getRocket().setCurrentPosition(path[0]);
                                        player.setShipCompleted(true);
                                        player.getShipboard().moveEveryPieceFromStandByToScraps();
                                    }
                                }
                            }
                            if (playersDone == game.getPlayers().size()) {
                                for (VirtualView vv : controller.getVirtualViews().values()) {
                                    vv.startErrorCheckingPhaseNotification();
                                }
                                controller.switchToErrorCheckingPhase();
                            } else {
                                virtualView.validStartingPosition();
                            }
                        }
                    }

            }
            case PlacePieceRequest mess -> {
                Piece piece = mess.getPiece();
                String sender = mess.getSender();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(sender).getShipboard();
                if (shipboard.isFull()){
                    virtualView.placePieceOnShipboardNotification(piece, null, mess.isFromDraw());
                } else {
                    virtualView.placePieceOnShipboardNotification(piece, shipboard, mess.isFromDraw());
                }
            }
            case CoordinatesRequest mess -> {
                Player player = game.getFlightBoard().getPlayerByNickname(mess.getSender());
                Shipboard shipboard = player.getShipboard();
                Piece piece = mess.getPiece();
                shipboard.placePiece(mess.getRow(), mess.getCol(), piece);
                if (!mess.isFromDraw()) {
                    List<Piece> standbyPieces = shipboard.getStandbyPieces();
                    List<Piece> standbyPiecesToRemove = new ArrayList<>();
                    for (Piece p : standbyPieces) {
                        if (p.equals(piece)) {
                            standbyPiecesToRemove.add(p) ;
                        }
                    }
                    standbyPieces.removeAll(standbyPiecesToRemove);
                }
                if (!player.isFirstPiecePlaced()) {
                    player.setFirstPiecePlaced(true);
                }
                virtualView.showGenericMessage(TUI.GREEN_BG + "Piece placed!" + TUI.RESET);
                virtualView.showMessage(new CoordinatesResponse());
            }
            case PutPieceInStandbyRequest mess -> {
                Piece piece = mess.getPiece();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                List<Piece> standbyPieces = shipboard.getStandbyPieces();
                if (!mess.isFromDraw()) {
                    virtualView.showMessage(new PutPieceInStandbyResponse());
                }else if (standbyPieces.size() > 1) {
                    virtualView.showGenericMessage(TUI.RED_BG + "The two slots are full!" + TUI.RESET);
                    virtualView.fullStandbyPiecesSlots();
                } else {
                    standbyPieces.add(piece);
                    virtualView.showGenericMessage(TUI.GREEN_BG + "The piece has been put on standby!" + TUI.RESET);
                    virtualView.showMessage(new PutPieceInStandbyResponse());
                }
            }
            case DropPieceRequest mess -> {
                Piece piece = mess.getPiece();
                game.addFaceUpPiece(piece);
                virtualView.showMessage(new DropPieceResponse());
            }
            case FaceUpPieceSelectedRequest mess -> {
                Piece selectedPiece = mess.getPiece();
                List<Piece> faceUpPieces = game.getFaceUpPieces();

                for(Piece p : faceUpPieces) {
                    if(p.equals(selectedPiece)) {
                        faceUpPieces.remove(p);
                        virtualView.askPieceFate(p, true);
                        return;
                    }
                }

                virtualView.showGenericMessage(TUI.RED_BG + "Someone was faster than you and stole your piece!" + TUI.RESET);
                virtualView.drawingPhaseNotification();
            }
            case StandbyPieceRequest mess -> {
                int index = mess.getPieceNumber();
                Shipboard shipboard = game.getFlightBoard().getPlayerByNickname(mess.getSender()).getShipboard();
                List<Piece> standbyPieces = shipboard.getStandbyPieces();
                Piece piece = standbyPieces.get(index);
                virtualView.askPieceFate(piece, false);
            }
            case StopWatchingCardsRequest mess -> {
                int index = mess.getIndex();
                ThreeCardsDeck threeCardsDeck = game.getThreeCardsDeckByIndex(index);
                threeCardsDeck.setVisible(true);
                virtualView.drawingPhaseNotification();
            }

            case GuiReferenceMessageRequest mess -> {
                controller.startPeriodicMessage(mess);
            }

            case ChooseColorRequest mess -> {
                controller.chooseColorController(mess);
            }

            default -> {
                virtualView.showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
            }
        }
    }
}
