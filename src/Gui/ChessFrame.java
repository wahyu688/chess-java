package Gui;

import Logic.BoardLogic;
import Util.DataManager;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ChessFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;
    
    private BoardPanel boardPanel;
    private MainMenuPanel menuPanel;
    private LoadGamePanel loadGamePanel;
    private GameModePanel gameModePanel;
    private DifficultyPanel difficultyPanel;
    private JMenuBar gameMenuBar;

    private String tempGameName;
    private boolean tempIsSinglePlayer;
    private int tempDifficulty;

    public ChessFrame() {
        setTitle("Chess Game (Java OOP)");
        
        // Mencegah close langsung, panggil logic kita
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); 
        
        setSize(800, 850);
        setLocationRelativeTo(null);

        // Listener tombol X
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                handleExitOrMenu("EXIT");
            }
        });

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Init Panel
        boardPanel = new BoardPanel(this);
        menuPanel = new MainMenuPanel(this);
        loadGamePanel = new LoadGamePanel(this);
        gameModePanel = new GameModePanel(this);
        difficultyPanel = new DifficultyPanel(this);

        mainContainer.add(menuPanel, "MENU");
        mainContainer.add(gameModePanel, "MODE");
        mainContainer.add(difficultyPanel, "DIFF");
        mainContainer.add(boardPanel, "GAME");
        mainContainer.add(loadGamePanel, "LOAD");

        add(mainContainer, BorderLayout.CENTER);

        gameMenuBar = createMenuBar();
        setJMenuBar(gameMenuBar);
        gameMenuBar.setVisible(false);

        cardLayout.show(mainContainer, "MENU");
        setVisible(true);
    }

    // --- NAVIGATION ---
    public void setTempGameName(String name) { this.tempGameName = name; }
    public void showGameModeScreen() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "MODE"); }
    public void showDifficultyScreen() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "DIFF"); }
    public void showLoadScreen() { loadGamePanel.refreshGameList(); gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "LOAD"); }
    public void showMainMenu() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "MENU"); }
    private void switchToGameScreen() { gameMenuBar.setVisible(true); cardLayout.show(mainContainer, "GAME"); }

    // --- GAME START ---
    public void prepareGameConfig(boolean isSinglePlayer, int difficulty) {
        this.tempIsSinglePlayer = isSinglePlayer;
        this.tempDifficulty = difficulty;
        finalizeGameStart(0); // Langsung Default Theme
    }

    public void finalizeGameStart(int boardTheme) {
        BoardLogic logic = boardPanel.getBoardLogic();
        logic.resetBoard();
        logic.setGameName(tempGameName);
        logic.setSinglePlayer(tempIsSinglePlayer);
        logic.setBotDifficulty(tempDifficulty); 
        
        boardPanel.setTheme(boardTheme);
        boardPanel.refreshBoard();
        switchToGameScreen();
    }

    public void loadGameFromPath(File file) {
        BoardLogic loadedBoard = DataManager.loadGame(file);
        if (loadedBoard != null) {
            BoardLogic currentLogic = boardPanel.getBoardLogic();
            currentLogic.setPieces(loadedBoard.getPieces());
            currentLogic.setCurrentTurn(loadedBoard.getCurrentTurn());
            currentLogic.setGameName(loadedBoard.getGameName());
            currentLogic.setSinglePlayer(loadedBoard.isSinglePlayer());
            currentLogic.setBotDifficulty(loadedBoard.getBotDifficulty());
            
            boardPanel.setTheme(0);
            boardPanel.refreshBoard();
            switchToGameScreen();
        } else {
            ThemeDialog.showMessage(this, "ERROR", "Failed to load game file.");
        }
    }

    // --- MENU BAR ---
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save Game");
        saveItem.addActionListener(e -> {
            performSaveAction();
            ThemeDialog.showMessage(this, "GAME SAVED", "Progress successfully saved!");
        });
        
        JMenuItem backToMenuItem = new JMenuItem("Back to Main Menu");
        backToMenuItem.addActionListener(e -> handleExitOrMenu("MENU"));

        JMenuItem exitItem = new JMenuItem("Exit to Desktop");
        exitItem.addActionListener(e -> handleExitOrMenu("EXIT"));

        gameMenu.add(saveItem);
        gameMenu.addSeparator();
        gameMenu.add(backToMenuItem);
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        return menuBar;
    }

    // --- LOGIC SAVE / EXIT / MENU ---
    private void handleExitOrMenu(String destination) {
        String title = destination.equals("MENU") ? "BACK TO MENU" : "EXIT GAME";
        
        String message = "<html><center>"
                       + "<b style='font-size:14px'>Save Game?</b>"
                       + "</center></html>";

        // 0=Cancel, 1=No, 2=Yes
        int choice = ThemeDialog.showSaveConfirm(this, title, message);

        if (choice == 0) return; // Cancel

        if (choice == 2) { // Yes
            performSaveAction();
        }

        // Jika No atau setelah Save (Yes)
        if (destination.equals("MENU")) {
            showMainMenu();
        } else {
            System.exit(0);
        }
    }

    private void performSaveAction() {
        BoardLogic logic = boardPanel.getBoardLogic();
        String name = logic.getGameName();
        // Generate nama unik jika kosong
        if (name == null || name.trim().isEmpty() || name.equals("Untitled")) {
            name = "Game_" + System.currentTimeMillis();
            logic.setGameName(name);
        }
        
        DataManager.saveGame(logic, name);
    }
}