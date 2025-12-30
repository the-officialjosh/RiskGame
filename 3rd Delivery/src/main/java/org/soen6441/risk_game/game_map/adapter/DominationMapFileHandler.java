package org.soen6441.risk_game.game_map.adapter;

import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.model.Continent;
import org.soen6441.risk_game.game_map.model.Country;
import org.soen6441.risk_game.game_map.model.GameMap;
import org.soen6441.risk_game.game_map.view.DisplayToUser;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles loading and saving maps in Domination format.
 */
public class DominationMapFileHandler implements MapFileHandler {

    private final String p_mapFolderPath = "maps/";
    private final DisplayToUser p_displayToUser = new DisplayToUser();

    @Override
    public void loadMap(GameSession p_gameSession, String p_fileName) {
        GameMap gameMap = new GameMap(p_fileName, new ArrayList<>());
        Continent.continentIdCounter = 1;

        try (BufferedReader reader = new BufferedReader(new FileReader(p_mapFolderPath + p_fileName))) {
            String line;
            boolean readingContinents = false;
            boolean readingCountries = false;
            boolean readingBorders = false;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith(";")) {
                    if (readingBorders) break;
                    continue;
                }

                switch (line) {
                    case "[continents]" -> {
                        readingContinents = true;
                        readingCountries = false;
                        readingBorders = false;
                        continue;
                    }
                    case "[countries]" -> {
                        readingContinents = false;
                        readingCountries = true;
                        readingBorders = false;
                        continue;
                    }
                    case "[borders]" -> {
                        readingContinents = false;
                        readingCountries = false;
                        readingBorders = true;
                        continue;
                    }
                }

                if (readingContinents) {
                    String[] parts = line.split(" ");
                    String p_continentName = parts[0];
                    int p_continentValue = Integer.parseInt(parts[1]);
                    Continent continent = new Continent(p_continentName, new ArrayList<>(), p_continentValue);
                    gameMap.getContinents().add(continent);
                }

                if (readingCountries) {
                    String[] parts = line.split(" ");
                    int countryId = Integer.parseInt(parts[0]);
                    String countryName = parts[1];
                    int continentId = Integer.parseInt(parts[2]);
                    Country country = new Country(countryId, countryName, new ArrayList<>(), 0);
                    for (Continent continent : gameMap.getContinents()) {
                        if (continent.getD_continentId() == continentId) {
                            continent.getCountries().add(country);
                            break;
                        }
                    }
                    // Add the country to the global country list
                    gameMap.getCountries().add(country);
                }

                if (readingBorders) {
                    String[] parts = line.split(" ");
                    int countryId = Integer.parseInt(parts[0]);
                    for (Continent continent : gameMap.getContinents()) {
                        for (Country country : continent.getCountries()) {
                            if (country.getCountryId() == countryId) {
                                List<Country> adjacentCountries = new ArrayList<>();
                                for (int i = 1; i < parts.length; i++) {
                                    int adjacentId = Integer.parseInt(parts[i]);
                                    gameMap.getCountries().stream()
                                            .filter(c -> c.getCountryId() == adjacentId)
                                            .findFirst()
                                            .ifPresent(adjacentCountries::add);
                                }
                                country.setAdjacentCountries(adjacentCountries);
                            }
                        }
                    }
                }
            }

            p_gameSession.setMap(gameMap);
            p_displayToUser.d_instructionMessage("The Map \"" + p_fileName + "\" has been loaded successfully (Domination format).");

        } catch (IOException e) {
            p_gameSession.setMap(gameMap);
            p_displayToUser.d_instructionMessage("The Map \"" + p_fileName + "\" was not found. Loaded an empty map instead.");
        }
    }

    @Override
    public void saveMap(GameMap p_gameMap, String p_fileName) {
        p_gameMap.setD_name(p_fileName);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(p_mapFolderPath + p_gameMap.getD_name()))) {
            writer.write("[continents]");
            writer.newLine();
            for (Continent continent : p_gameMap.getContinents()) {
                writer.write(continent.getName() + " " + continent.getControlValue());
                writer.newLine();
            }

            writer.write("[countries]");
            writer.newLine();
            for (Continent continent : p_gameMap.getContinents()) {
                for (Country country : continent.getCountries()) {
                    writer.write(country.getCountryId() + " " + country.getName() + " " + continent.getD_continentId());
                    writer.newLine();
                }
            }

            writer.write("[borders]");
            writer.newLine();
            for (Country country : p_gameMap.getCountries()) {
                writer.write(String.valueOf(country.getCountryId()));
                for (Country neighbor : country.getAdjacentCountries()) {
                    writer.write(" " + neighbor.getCountryId());
                }
                writer.newLine();
            }

            p_displayToUser.d_instructionMessage("The Map \"" + p_gameMap.getD_name() + "\" was saved successfully (Domination format).");

        } catch (IOException e) {
            throw new RuntimeException("Error saving map: " + e.getMessage());
        }
    }
}