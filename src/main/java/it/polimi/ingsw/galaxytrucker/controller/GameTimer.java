package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;

import java.util.Timer;
import java.util.TimerTask;



/**
 * Manages the countdown timers used during the drawing phase of the game.
 * It controls the number of hourglass flips allowed, broadcasts timed notifications
 * to all players, and enforces drawing phase completion rules.
 *
 * Once the final timer ends, players who have not completed their shipboard
 * are notified and forced to stop drawing.
 *
 * @author teobotti
 */
public class GameTimer {
    private final int countdown_seconds = 90; // Countdown: 90 seconds
    private Timer timer;
    private boolean countdownStarted = false;
    private int times = 0;
    private final GameController controller;
    private final String timerLock = "";




    /**
     * Constructs a new {@code GameTimer} associated with the given game controller.
     *
     * @param controller the main {@link GameController} managing the game logic
     */
    public GameTimer(GameController controller) {
        this.controller = controller;
    }



    /**
     * Starts the countdown timer for the drawing phase. Supports up to 3 activations,
     * each representing an hourglass flip. If the timer is started a third time,
     * it triggers the final countdown phase.
     *
     * Sends real-time notifications (halfway, almost up, finished) to all players.
     * If a player attempts to start the final countdown without having completed their
     * ship, the action is denied.
     *
     * @param virtualView the {@link VirtualView} of the player attempting to start the timer
     */
    public void startCountdown(VirtualView virtualView) {
        synchronized (timerLock) {

            if (times == 2 && !countdownStarted) {
                String name = controller.getNicknameFromVirtualView(virtualView);
                Player player = controller.getGame().getFlightBoard().getPlayerByNickname(name);
                if (!player.isShipCompleted()) {
                    virtualView.showGenericMessage(TUI.RED_BG + "Before starting the last timer you need to finish your shipboard!" + TUI.RESET);
                    virtualView.startTimerResponse();
                    return;
                }
            }

            if (times == 3 && !countdownStarted) {
                virtualView.showGenericMessage(TUI.RED_BG + "The last timer already ended, now you need to wait. Now you have to wait for all players to choose their starting position!" + TUI.RESET);
                virtualView.startTimerResponse();
                return;
            }

            if (!countdownStarted) {
                times++;

                if (times < 3) {

                    if (times == 1) {
                        controller.broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
                        for (VirtualView vv : controller.getVirtualViews().values()) {
                            vv.startDrawingPhaseNotification();
                        }
                    } else {
                        controller.broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the second time!" + TUI.RESET);
                        virtualView.startTimerResponse();
                    }

                    timer = new Timer();
                    countdownStarted = true;

                    TimerTask timerTask = new TimerTask() {

                        private int remainingSeconds = countdown_seconds;


                        @Override
                        public void run() {
                            if (remainingSeconds == 45) {

                                controller.broadcastMessage(TUI.YELLOW_BG + "The timer is halfway through!" + TUI.RESET);
                                remainingSeconds--;

                            } else if (remainingSeconds == 10) {

                                controller.broadcastMessage(TUI.YELLOW_BG + "The timer is almost up!" + TUI.RESET);
                                remainingSeconds--;

                            } else if (remainingSeconds > 0) {
                                remainingSeconds--;

                            } else {

                                controller.broadcastMessage(TUI.YELLOW_BG + "Time's up, the timer ended!!!" + TUI.RESET);
                                countdownStarted = false;
                                timer.cancel();
                                timer = null;

                            }
                        }

                    };

                    timer.scheduleAtFixedRate(timerTask, 0, 1000);
                } else {
                    startLastCountdown(virtualView);
                }
            } else {
                virtualView.showGenericMessage(TUI.RED_BG + "The hourglass has been turned by another player already!" + TUI.RESET);
                virtualView.startTimerResponse();
            }
        }
    }



    /**
     * Starts the final countdown timer for the draw phase.
     * Notifies all players about key moments (halfway, almost done, end),
     * and ends the drawing phase for players who haven't completed their ship.
     *
     * @param virtualView the virtual view of the player who triggered the countdown
     */
    public void startLastCountdown(VirtualView virtualView) {


        controller.broadcastMessage(TUI.YELLOW_BG + "The hourglass has been turned for the last time!!" + TUI.RESET);
        virtualView.startTimerResponse();

        timer = new Timer();
        countdownStarted = true;

        TimerTask timerTask = new TimerTask() {

            private int remainingSeconds = countdown_seconds;

            @Override
            public void run() {
                if (remainingSeconds == 45) {

                    controller.broadcastMessage(TUI.YELLOW_BG + "The timer is halfway through!" + TUI.RESET);
                    remainingSeconds--;

                } else if (remainingSeconds == 10) {

                    controller.broadcastMessage(TUI.YELLOW_BG + "The timer is almost up!" + TUI.RESET);
                    remainingSeconds--;

                } else if (remainingSeconds > 0) {
                    remainingSeconds--;

                } else {

                    controller.broadcastMessage(TUI.YELLOW_BG + "Time's up, last timer ended!!!" + TUI.RESET);


                    for (VirtualView virtualView : controller.getVirtualViews().values()) {
                        String name = controller.getNicknameFromVirtualView(virtualView);
                        Player player = controller.getGame().getFlightBoard().getPlayerByNickname(name);
                        virtualView.lastTimerEndedNotification();
                        if(!player.isShipCompleted()) {
                            virtualView.endDrawingPhaseNotification();
                        }
                    }

                    countdownStarted = false;
                    timer.cancel();
                    timer = null;

                }
            }

        };

        timer.scheduleAtFixedRate(timerTask, 0, 1000);
    }



    /**
     * Stops the countdown timer if it is currently active.
     * Safely cancels the timer and resets the countdown state.
     */
    public void stopCountdown() {
        if (countdownStarted && timer != null) {
            timer.cancel();
            timer = null;
            countdownStarted = false;

        }
    }

}