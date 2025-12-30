package org.soen6441.risk_game.game_map.view;

import java.io.Serializable;

/**
 * Handles user display messages for the game.
 *
 * @author Ahmed Fakhir
 * @author Joshua Onyema
 * @author Kawshik Kumar Ghosh
 * @version 1.0
 */
public class DisplayToUser implements Serializable {

    /**
     * Displays a welcome message to the user.
     */
    public void d_welcomeMessage() {
        d_instructionMessage("\n---- Welcome to the CODING_HOLICS SOEN6441 Risk Game ----\n");

    }

    /**
     * Displays the startup phase beginning message.
     */
    public void d_startupPhaseBeginningMessage() {
        d_instructionMessage("----------------- STARTUP PHASE BEGINS -----------------\n");

    }

    /**
     * Displays the startup phase end message.
     */
    public void d_startupPhaseEndMessage() {
        d_instructionMessage("----------------- STARTUP PHASE ENDED -----------------\n");

    }


    /**
     * Displays an instruction message.
     *
     * @param p_message The message to be displayed.
     */
    public void d_instructionMessage(String p_message) {
        System.out.println(p_message);
    }


}