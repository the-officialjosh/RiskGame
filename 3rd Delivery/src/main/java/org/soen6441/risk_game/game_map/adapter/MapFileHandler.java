package org.soen6441.risk_game.game_map.adapter;

import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.model.GameMap;

/**
 * Interface for map file handlers.
 * Supports loading and saving maps in different formats.
 *
 * @author Joshua Onyema
 * @version 1.0
 */
public interface MapFileHandler {

    /**
     * Load a map file into the game session.
     *
     * @param p_gameSession the game session
     * @param p_fileName    the map file name
     */
    void loadMap(GameSession p_gameSession, String p_fileName);

    /**
     * Save the current game map to a file.
     *
     * @param p_gameMap  the game map
     * @param p_fileName the map file name
     */
    void saveMap(GameMap p_gameMap, String p_fileName);
}