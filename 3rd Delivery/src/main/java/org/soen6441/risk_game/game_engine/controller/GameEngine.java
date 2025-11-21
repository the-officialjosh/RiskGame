package org.soen6441.risk_game.game_engine.controller;

import org.soen6441.risk_game.game_engine.controller.state.*;
import org.soen6441.risk_game.game_engine.controller.user_input.UserInputScanner;
import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.controller.GameMapController;
import org.soen6441.risk_game.game_map.view.DisplayToUser;
import org.soen6441.risk_game.monitoring.LogEntryBuffer;
import org.soen6441.risk_game.monitoring.LogEntryBufferObserver;
import org.soen6441.risk_game.player_management.model.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

/**
 * GameEngine class which is serving as the game entry point as well as handling
 * the global game logic.
 *
 * @author Ahmed Fakhir
 * @author Safin Mahesania
 * @author Irfan Maknojia
 * @version 1.0
 */
public class GameEngine {
    private static String outputFolder = "out/";

    /**
     * Main method which is the entry point method of the game
     */
    public static void main(String[] args) {
        // Game Session
        GameSession l_gameSession = new GameSession();
        // Game Phase
        Phase phase;

        // View object
        DisplayToUser l_displayToUser = new DisplayToUser();

        // Configure Observer pattern for monitoring
        LogEntryBuffer.getInstance().addObserver(new LogEntryBufferObserver(outputFolder + "observed_actions.txt"));
        LogEntryBuffer.getInstance().setValue("Single game mode chosen.");

        l_displayToUser.welcomeMessage();

        if (!loadSaveGame(l_gameSession)) {
            // Startup Phase
            phase = new StartupPhase();
            phase.handlePhase(l_gameSession);
        }

        // Game loop
        do {
            // Issue Order Phase
            phase = new IssueOrderPhase();
            phase.handlePhase(l_gameSession);

            // Execute order phase
            phase = new ExecuteOrderPhase();
            phase.handlePhase(l_gameSession);

        } while (!isGameFinished(l_gameSession, l_displayToUser));
    }

    public static boolean isGameFinished(GameSession l_gameSession, DisplayToUser l_displayToUser){
        Iterator<Player> l_listOfPlayers = l_gameSession.getPlayers().iterator();
        while (l_listOfPlayers.hasNext()){
            Player player = l_listOfPlayers.next();
            if(player.getD_countries_owned().size() == l_gameSession.getMap().getCountries().size()){
                GameMapController l_gameMapController = new GameMapController();
                l_gameMapController.showMap(l_gameSession.getMap());
                l_displayToUser.instructionMessage("===========Game Finished=========");
                l_displayToUser.instructionMessage("Congratulations !!!"+ player.getName()+ " has conquered the whole map");
                LogEntryBuffer.getInstance().setValue("Congratulations !!!"+ player.getName()+ " has conquered the whole map");
                l_displayToUser.instructionMessage("===========Game Finished=========");
                return true;
            }
            else if(player.getD_countries_owned().isEmpty()){
                l_listOfPlayers.remove();
                l_displayToUser.instructionMessage(player.getName()+" looses all his owned countries and is out of game");
                LogEntryBuffer.getInstance().setValue(player.getName()+" looses all his owned countries and is out of game");
            }
        }
        return false;
    }
    public static void startTournamentModeGame(String p_tournamentCommand) {
        // Game Phase
        Phase l_phase;

        // Configure Observer pattern for monitoring
        LogEntryBuffer.getInstance().addObserver(new LogEntryBufferObserver(outputFolder + "observed_actions.txt"));
        LogEntryBuffer.getInstance().setValue("Tournament mode chosen.");

        // Startup Phase for Tournament games
        l_phase = new TournamentPhase(p_tournamentCommand);

        try {
            l_phase.handlePhase(new GameSession());
        } catch (Exception e) {
            System.out.print("Unexpected Error in Tournament Gameplay:\n");
            e.printStackTrace();
            System.exit(0);
        }
    }

    private static boolean loadSaveGame(GameSession p_gameSession) {
        Scanner l_scanner = UserInputScanner.getInstance().getScanner();
        boolean l_isFileLoaded = false;
        DisplayToUser l_displayToUser = new DisplayToUser();
        l_displayToUser.instructionMessage("Do you want to load game?\nY for Yes\tN for No");
        char l_opt;
        while (true) {
            l_opt = l_scanner.nextLine().charAt(0);
            if (l_opt == 'N' || l_opt == 'n' || l_opt == 'Y' || l_opt == 'y') break;
            System.out.println("Invalid option. Please select the correct option.");
        }

        if (l_opt == 'n' || l_opt == 'N') {
            System.out.println("No game loaded.");
        } else {
            l_displayToUser.instructionMessage("Use \"loadgame <filename>\" to load game.");
            l_displayToUser.instructionMessage("Use \"exit\" to continue to game without loading a game.");

            while (true) {
                String l_command = l_scanner.nextLine().trim();
                if (l_command.equalsIgnoreCase("exit")) {
                    break;
                } else {
                    String[] l_command_parts = l_command.split(" ");
                    if (l_command_parts[0].equalsIgnoreCase("loadgame")) {
                        if (l_command_parts.length != 2) {
                            l_displayToUser.instructionMessage("Invalid command. Use: loadgame <filename>");
                            continue;
                        }
                        String l_file = "out/saved-games/" + l_command_parts[1] + ".dat";
                        File l_folder = new File(l_file);

                        if (l_folder.exists()) {
                            p_gameSession.loadGame(l_command_parts[1]);
                            l_isFileLoaded = true;
                            break;
                        } else {
                            l_displayToUser.instructionMessage("File not found.\nPlease enter correct l_file name.");
                        }
                    }

                }
            }
        }
        return l_isFileLoaded;
    }
}