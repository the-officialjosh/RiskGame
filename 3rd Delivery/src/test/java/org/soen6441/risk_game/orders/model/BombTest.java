package org.soen6441.risk_game.orders.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.controller.GameMapController;
import org.soen6441.risk_game.game_map.model.Country;
import org.soen6441.risk_game.player_management.model.HumanPlayer;
import org.soen6441.risk_game.player_management.model.Player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.soen6441.risk_game.game_map.adapter.MapFileHandler;
import org.soen6441.risk_game.game_map.adapter.ConquestMapFileAdapter;
import org.soen6441.risk_game.game_map.adapter.DominationMapFileHandler;
import org.soen6441.risk_game.game_map.adapter.MapFormatDetector;

/**
 * The type Bomb test.
 */
public class BombTest {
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
     * Test bomb.
     */
    @Test
    public void testBomb() {
        String l_mapFormat = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_mapFormat.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");
        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 0, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 0, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameSession.getPlayers().get(1).setD_playerStrategy(new HumanPlayer(l_gameSession.getPlayers().get(1), l_gameSession));
        l_gameMapController.assignCountries(l_gameSession);
        l_gameMapController.assignReinforcements(l_gameSession);

        Country l_p1Country = l_gameSession.getPlayers().get(0).getD_countries_owned().getFirst();
        Deploy l_order1 = new Deploy(l_gameSession.getPlayers().get(0), 4, l_p1Country.getCountryId());
        l_order1.setD_gameSession(l_gameSession);
        Country l_p2Country = l_gameSession.getPlayers().get(1).getD_countries_owned().getFirst();
        Deploy l_order2 = new Deploy(l_gameSession.getPlayers().get(1), 4, l_p2Country.getCountryId());
        l_order2.setD_gameSession(l_gameSession);

        l_order1.execute();
        l_order2.execute();

        l_gameSession.getPlayers().get(0).setD_cards_owned(0);
        HumanPlayer l_humanPlayer = new HumanPlayer(l_gameSession.getPlayers().get(0), l_gameSession);
        if (l_p1Country.getAdjacentCountries().contains(l_p2Country)) {
            l_humanPlayer.processBombCommand(String.valueOf(l_p1Country.getCountryId()), String.valueOf(l_p2Country.getCountryId()));
            l_gameSession.getPlayers().get(0).next_order();
            assertEquals(2, l_gameSession.getMap().getCountriesById(l_p2Country.getCountryId()).getExistingArmies());
        } else {
            l_humanPlayer.processBombCommand(String.valueOf(l_p1Country.getCountryId()), String.valueOf(l_p2Country.getCountryId()));
            assertEquals(4, l_gameSession.getMap().getCountriesById(l_p2Country.getCountryId()).getExistingArmies());
        }
    }
}
