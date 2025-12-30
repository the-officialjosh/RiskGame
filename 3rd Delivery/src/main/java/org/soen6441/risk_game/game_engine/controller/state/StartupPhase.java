package org.soen6441.risk_game.game_engine.controller.state;

import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.controller.GameMapController;
import org.soen6441.risk_game.game_map.view.DisplayToUser;
import org.soen6441.risk_game.player_management.controller.PlayerController;

/**
 * Class for Startup phase of the game.
 * Handles map management, player loading, and country assignment.
 */
public class StartupPhase implements Phase {

    private final GameMapController d_gameMapController;
    private final PlayerController d_playerController;
    private final DisplayToUser d_displayToUser;

    /**
     * Constructor for StartupPhase.
     */
    public StartupPhase() {
        this.d_gameMapController = new GameMapController();
        this.d_playerController = new PlayerController();
        this.d_displayToUser = new DisplayToUser();
    }

    /**
     * Handles the startup phase of the game.
     *
     * @param gameSession The game session.
     */
    @Override
    public void handlePhase(GameSession gameSession) {
        // Display startup phase beginning message
        d_displayToUser.d_startupPhaseBeginningMessage();

        // Map management step
        d_gameMapController.handleMapManagementStep(gameSession);

        // Load players step
        d_playerController.loadPlayers(gameSession);

        // Assign countries step
        d_gameMapController.assignCountries(gameSession);

        // Display startup phase end message
        d_displayToUser.d_startupPhaseEndMessage();
    }
}