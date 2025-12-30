package org.soen6441.risk_game.game_map.adapter;

import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.model.GameMap;

/**
 * Adapter class for Conquest map format.
 * Implements the MapFileHandler interface to unify with other formats.
 */
public class ConquestMapFileAdapter implements MapFileHandler {

    private final ConquestMapReader conquestMapReader;
    private final ConquestMapWriter conquestMapWriter;

    /**
     * Constructor initializing reader and writer.
     */
    public ConquestMapFileAdapter() {
        this.conquestMapReader = new ConquestMapReader();
        this.conquestMapWriter = new ConquestMapWriter();
    }

    /**
     * Loads a conquest map.
     *
     * @param p_gameSession The game session
     * @param p_fileName    The map file name
     */
    @Override
    public void loadMap(GameSession p_gameSession, String p_fileName) {
        conquestMapReader.readMap(p_gameSession, p_fileName);
    }

    /**
     * Saves a conquest map.
     *
     * @param p_gameMap  The game map
     * @param p_fileName The map file name
     */
    @Override
    public void saveMap(GameMap p_gameMap, String p_fileName) {
        conquestMapWriter.writeMap(p_gameMap, p_fileName);
    }
}