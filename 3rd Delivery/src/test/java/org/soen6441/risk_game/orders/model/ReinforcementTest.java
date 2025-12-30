package org.soen6441.risk_game.orders.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.controller.GameMapController;
import org.soen6441.risk_game.game_map.model.Country;
import org.soen6441.risk_game.player_management.model.HumanPlayer;
import org.soen6441.risk_game.player_management.model.Player;
import org.soen6441.risk_game.game_map.adapter.MapFormatDetector;
import org.soen6441.risk_game.game_map.adapter.MapFileHandler;
import org.soen6441.risk_game.game_map.adapter.ConquestMapFileAdapter;
import org.soen6441.risk_game.game_map.adapter.DominationMapFileHandler;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Reinforcement test.
 */
public class ReinforcementTest {
    private GameMapController l_gameMapController;
    private GameSession l_gameSession;

    /**
     * Sets up.
     */
    @BeforeEach
    public void setUp() {
        l_gameMapController = new GameMapController();
        l_gameSession = new GameSession();
    }

    /**
     * Test reinforcment.
     */
    @Test
    public void testReinforcment() {
        MapFileHandler l_mapFileHandler;
        String l_mapFormat = MapFormatDetector.detectFormat("europe.map");
        if ("conquest".equalsIgnoreCase(l_mapFormat)) {
            l_mapFileHandler = new ConquestMapFileAdapter();
        } else {
            l_mapFileHandler = new DominationMapFileHandler();
        }
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");
        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 0, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 0, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);
        l_gameMapController.assignReinforcements(l_gameSession);

        Country l_p1Country = l_gameSession.getPlayers().get(0).getD_countries_owned().getFirst();
        String l_command = "Deploy " + String.valueOf(l_p1Country.getCountryId()) + " 3";
        String[] l_commandParts = l_command.split(" ");
        HumanPlayer l_humanPlayer = new HumanPlayer(l_gameSession.getPlayers().getFirst(), l_gameSession);
        l_humanPlayer.processDeployCommand(l_commandParts);
        l_gameSession.getPlayers().getFirst().next_order();
        l_gameSession.getPlayers().getFirst().setD_cards_owned(1);
        l_humanPlayer.processReinforcementCommand();
        l_gameSession.getPlayers().getFirst().next_order();

        assertEquals(6, l_gameSession.getPlayers().getFirst().getNumberOfReinforcementsArmies());
    }
}
