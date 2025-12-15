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
    private BoardSelectionPanel boardSelectionPanel;
    private JMenuBar gameMenuBar;

    private String tempGameName;
    private boolean tempIsSinglePlayer;
    private int tempDifficulty;

    public ChessFrame() {
        setTitle("Chess Game (Java OOP)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 850);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // UPDATE: BoardPanel sekarang menerima "this" (ChessFrame)
        boardPanel = new BoardPanel(this);
        
        menuPanel = new MainMenuPanel(this);
        loadGamePanel = new LoadGamePanel(this);
        gameModePanel = new GameModePanel(this);
        difficultyPanel = new DifficultyPanel(this);
        boardSelectionPanel = new BoardSelectionPanel(this);

        mainContainer.add(menuPanel, "MENU");
        mainContainer.add(gameModePanel, "MODE");
        mainContainer.add(difficultyPanel, "DIFF");
        mainContainer.add(boardSelectionPanel, "BOARD_SELECT");
        mainContainer.add(boardPanel, "GAME");
        mainContainer.add(loadGamePanel, "LOAD");

        add(mainContainer, BorderLayout.CENTER);

        gameMenuBar = createMenuBar();
        setJMenuBar(gameMenuBar);
        gameMenuBar.setVisible(false);

        cardLayout.show(mainContainer, "MENU");
        setVisible(true);
    }

    // ... (Navigation Methods TETAP SAMA seperti sebelumnya) ...
    public void setTempGameName(String name) { this.tempGameName = name; }
    public void showGameModeScreen() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "MODE"); }
    public void showDifficultyScreen() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "DIFF"); }
    public void showLoadScreen() { loadGamePanel.refreshGameList(); gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "LOAD"); }
    public void showMainMenu() { gameMenuBar.setVisible(false); cardLayout.show(mainContainer, "MENU"); }
    private void switchToGameScreen() { gameMenuBar.setVisible(true); cardLayout.show(mainContainer, "GAME"); }

    // --- GAME LOGIC (UPDATE BoardPanel calls) ---
    public void prepareGameConfig(boolean isSinglePlayer, int difficulty) {
        this.tempIsSinglePlayer = isSinglePlayer;
        this.tempDifficulty = difficulty;
        gameMenuBar.setVisible(false);
        cardLayout.show(mainContainer, "BOARD_SELECT");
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
            // PAKE THEME DIALOG
            ThemeDialog.showMessage(this, "ERROR", "Failed to load game file.");
        }
    }

    // --- MENU BAR (UPDATE: Pake ThemeDialog) ---
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save Game");
        saveItem.addActionListener(e -> {
            BoardLogic logic = boardPanel.getBoardLogic();
            String name = logic.getGameName();
            if(name == null || name.isEmpty()) name = "Untitled";
            DataManager.saveGame(logic, name);
            
            // PAKE THEME DIALOG
            ThemeDialog.showMessage(this, "GAME SAVED", "Progress successfully saved!");
            showMainMenu();
        });
        
        JMenuItem backToMenuItem = new JMenuItem("Back to Main Menu");
        backToMenuItem.addActionListener(e -> {
            // PAKE THEME DIALOG
            boolean confirm = ThemeDialog.showConfirm(this, "WARNING", "Unsaved progress will be lost.<br>Return to menu?");
            if (confirm) showMainMenu();
        });

        JMenuItem exitItem = new JMenuItem("Exit to Desktop");
        exitItem.addActionListener(e -> {
            // PAKE THEME DIALOG
            boolean confirm = ThemeDialog.showConfirm(this, "EXIT GAME", "Are you sure you want to quit?");
            if (confirm) System.exit(0);
        });

        gameMenu.add(saveItem);
        gameMenu.addSeparator();
        gameMenu.add(backToMenuItem);
        gameMenu.add(exitItem);

        menuBar.add(gameMenu);
        return menuBar;
    }
}