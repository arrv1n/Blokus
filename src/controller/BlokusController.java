package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.Scanner;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

import model.*;
import view.BlokusFrame;
import view.BoardPanel;
import view.InstructionsFrame;
import view.PiecePanel;
import view.TitleFrame;

// This class connects the models and frames while processing keyboard input and sound play
public class BlokusController implements ActionListener, MouseListener, KeyListener, MouseMotionListener {

	// fields
    private Game game;

    private TitleFrame titleFrame;
    private InstructionsFrame instructionsFrame;
    private BlokusFrame blokusFrame;

    private Piece chosenPiece;
    private JLabel hoveredTile;

    private Clip clip;
    private boolean soundOn;
    
    private int pass;
    
    // Constructor that starts the game by displaying title screen
    public BlokusController() {
    	
        titleFrame = new TitleFrame(this);
        titleFrame.setVisible(true);
        playSound();

    }

    // Handles buttons and menu items when user trigger different actions
    @Override
    public void actionPerformed(ActionEvent event) {

        JButton[] buttons = titleFrame.getButtons();

        // if player clicks new game button
        if (event.getSource() == buttons[0]) {
            startNewGame();

        // if player clicks resume button
        } else if (event.getSource() == buttons[1]) {
        	loadGame();
        	
        // if player clicks Instructions button	or Instructions menuItem
        } else if (event.getSource() == buttons[2] || InstructionEvent(event.getSource())) {
            showInstructions();
            
        // if player clicks home menuItem
        } else if (HomeEvent(event.getSource())) {
            showTitleScreen();
            
        // if player clicks sound button
        } else if (Sound(event.getSource())) {
            updateSound();
            
        // if player clicks save game menuItem
        } else if (event.getSource() == blokusFrame.getSaveGameMenuItem()) {
        	SaveGame.saveGame(game);
        }

    }
    
    // Calls loadGame method in SaveGame and loads a saved game
    public void loadGame() {
    	Game loadGame = SaveGame.loadGame();
    	
    	// if no game has been saved, display a message
        if (loadGame == null) {
            JOptionPane.showMessageDialog(titleFrame, "No saved game found.");
            return;
        }

        game = loadGame;
        openGameFrame();
    }
    
    // Checks whether the use clicks Home menuItem
    private boolean HomeEvent(Object source) {
        return source == titleFrame.getHomeMenuItem() || (instructionsFrame != null && source == instructionsFrame.getHomeMenuItem()) || (blokusFrame != null && source == blokusFrame.getHomeMenuItem());
    }

    // Checks whether the use clicks Instructions menuItem
    private boolean InstructionEvent(Object source) {
        return source == titleFrame.getInstructionsMenuItem() || (instructionsFrame != null && source == instructionsFrame.getInstructionsMenuItem()) || (blokusFrame != null && source == blokusFrame.getInstructionsMenuItem());
    }

    // Checks whether the use clicks sound button
    private boolean Sound(Object source) {
        return source == titleFrame.getSoundButton() || (instructionsFrame != null && source == instructionsFrame.getSoundButton()) || (blokusFrame != null && source == blokusFrame.getSoundButton());
    }

    // Create four players and start a new game after asking player to choose game mode
    public void startNewGame() {
    	
    	// close the old blokusFrame (in the case when player starts a new game after completing one)
    	if (blokusFrame != null) {
            blokusFrame.dispose();
        }
    	
        ArrayList<Player> players = new ArrayList<Player>();
        
        String[] options = {"4 Human", "1 Human vs 3 CPU"};
        
        // asks the player to choose between Human vs Human and Human vs CPU
        // https://docs.oracle.com/javase/8/docs/api/javax/swing/JOptionPane.html
        int result = JOptionPane.showOptionDialog(titleFrame, "Choose your game mode", "New Game", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        try {
            players.add(new Player("Player 1", PlayerColour.BLUE));
            // if player choose Human mode, create 4 players
            if (result == 0) {
	            players.add(new Player("Player 2", PlayerColour.RED));
	            players.add(new Player("Player 3", PlayerColour.YELLOW));
	            players.add(new Player("Player 4", PlayerColour.GREEN));
	        // if player choose CPU mode, create 1 player and 3 CPUs
            } else {
	            players.add(new AIPlayer("CPU 1", PlayerColour.RED, true));
	            players.add(new AIPlayer("CPU 2", PlayerColour.YELLOW, true));
	            players.add(new AIPlayer("CPU 3", PlayerColour.GREEN, false));
	        }
            
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(titleFrame, "Error: " + error.getMessage());
            return;
        }

        // create new game with 4 players created above
        game = new Game(players);
        chosenPiece = null;
        hoveredTile = null;
        
        // open blokusFrame
        openGameFrame();
    }

    // Close the titleFrame and Opens the blokusFrame
    private void openGameFrame() {

    	// set the pass count to 0 at the beginning of each game
    	pass = 0;
    	
    	// cloase titleFrame
    	titleFrame.setVisible(false);
    	
    	// display blokusFrame
        blokusFrame = new BlokusFrame(this);
        blokusFrame.updateSoundIcon(soundOn);
        blokusFrame.setVisible(true);
        
        blokusFrame.addKeyListener(this);
        blokusFrame.addMouseMotionListener(this);

        // https://stackoverflow.com/questions/16530775/keylistener-not-working-for-jpanel
        blokusFrame.requestFocusInWindow();
     
        tileListener();
        
        Player player = game.getCurrentPlayer();
        blokusFrame.updateBoard(game);
        blokusFrame.updatePieces(game);
        blokusFrame.updatePlayer(game);
        blokusFrame.updateTurn(player);
        blokusFrame.updateTransformations(player.getRotationflipLeft());
        
    }
    

    // Connect board tiles and piece labels to controller
    private void tileListener() {
        BoardPanel boardPanel = blokusFrame.getBoardPanel();
        PiecePanel piecePanel = blokusFrame.getPiecePanel();

        for (JLabel[] tiles : boardPanel.getBoardLabels()) {
            for (JLabel tile : tiles) {
                tile.addMouseListener(this);
            }
        }

        for (JLabel piece : piecePanel.getPlayerPieces()) {
            piece.addMouseListener(this);
        }
    }

    // Handles clicks on pieces and board tiles to select and place piece
    @Override
    public void mouseClicked(MouseEvent event) {
        if (game == null || game.isGameOver() || blokusFrame == null) {
            return;
        }

        if (!(event.getSource() instanceof JLabel)) {
            return;
        }

        JLabel label = (JLabel) event.getSource();
        PiecePanel piecePanel = blokusFrame.getPiecePanel();
        int index = piecePanel.getPlayerPieces().indexOf(label);

        // Display the animation of selecting piece from piecePanel and move to the board
        if (index >= 0) {
            Piece piece = game.getCurrentPlayer().getPieces().get(index);
            chosenPiece = piece;
            updateGhostPiece();
            blokusFrame.updateCursorImage(chosenPiece);

        } else if (label.getParent() == blokusFrame.getBoardPanel()) {
            int tileSize = 20;
            int row = label.getY() / tileSize;
            int col = label.getX() / tileSize;

            // Place the selected piece and move to the next turn
	        if (game.placePiece(chosenPiece, row, col)) {
	        	pass = 0;
	            nextTurn();
	        }
        }
    }

    // Show the ghost piece on the board
    @Override
    public void mouseEntered(MouseEvent event) {
        if (blokusFrame == null || !(event.getSource() instanceof JLabel)) {
            return;
        }
        
        blokusFrame.hideCursorImage();

        JLabel label = (JLabel) event.getSource();

        if (label.getParent() == blokusFrame.getBoardPanel()) {
            hoveredTile = label;
            updateGhostPiece();
        }
    }

    @Override
    public void mouseExited(MouseEvent event) {
        if (blokusFrame != null && event.getSource() == hoveredTile) {
            hoveredTile = null;
            blokusFrame.updateBoard(game);
        }
    }

    @Override
    public void mousePressed(MouseEvent event) {
    }

    @Override
    public void mouseReleased(MouseEvent event) {
    }

    private void updateGhostPiece() {
        if (game == null || blokusFrame == null) {
            return;
        }

        // Restore the real board before drawing a new preview.
        blokusFrame.updateBoard(game);

        if (chosenPiece == null || hoveredTile == null || game.isGameOver()) {
            return;
        }

        BoardPanel boardPanel = blokusFrame.getBoardPanel();
        Player player = game.getCurrentPlayer();

        int x = hoveredTile.getX();
        int y = hoveredTile.getY();
        int row = y / 20;
        int col = x / 20;

        boardPanel.showGhostPiece(chosenPiece, x, y);
    }

    // Register keyboard inputs, R for rotate, F for flip, P for pass
    // https://docs.oracle.com/javase/8/docs/api/java/awt/event/KeyEvent.html
    @Override
    public void keyPressed(KeyEvent event) {
    	
        switch (event.getKeyCode()) {

            case KeyEvent.VK_R:
                rotatePiece();
                break;

            case KeyEvent.VK_F:
                flipPiece();
                break;
                
            case KeyEvent.VK_P:
            	pass++;
                nextTurn();
                break;

        }
    }

    @Override
    public void keyReleased(KeyEvent event) {

    }

    @Override
    public void keyTyped(KeyEvent event) {

    }

    // rotate the piece by calling method in piece class, update preview and decrement rotationFlipLeft
    public void rotatePiece() {
        if (game == null || game.isGameOver() || chosenPiece == null) {
            return;
        }

        Player player = game.getCurrentPlayer();

        if (player.useTransformations(1)) {
            chosenPiece.rotate();
            blokusFrame.updateTransformations(player.getRotationflipLeft());
            updateGhostPiece();
            blokusFrame.updateCursorImage(chosenPiece);
        }
    }

    // flip the piece by calling method in piece class, update preview and decrement rotationFlipLeft
    public void flipPiece() {
        if (game == null || game.isGameOver() || chosenPiece == null) {
            return;
        }

        Player player = game.getCurrentPlayer();

        if (player.useTransformations(1)) {
            chosenPiece.flip();
            blokusFrame.updateTransformations(player.getRotationflipLeft());
            updateGhostPiece();
            blokusFrame.updateCursorImage(chosenPiece);
        }
    }

    // Pass to the next turn
    public void nextTurn() {

        chosenPiece = null;
        hoveredTile = null;

        game.nextPlayer();
        
        // Keep checking if next player is AIPlayer
        while (game.getCurrentPlayer() instanceof AIPlayer) {
            AIPlayer cpu = (AIPlayer) game.getCurrentPlayer();

            if (cpu.findMove(game.getBoard())) {
                Piece piece = cpu.getBestPiece();
                int row = cpu.getBestRow();
                int col = cpu.getBestCol();

                cpu.setBestMove();
                game.placePiece(piece, row, col);
                cpu.useTransformations(cpu.getBestTime());
                pass = 0;
                
            } else {
            	pass++;
            }

            game.nextPlayer();
        }
        
        // Update all components in the blokusFrame
        blokusFrame.updateBoard(game);
        blokusFrame.updatePieces(game);
        blokusFrame.updatePlayer(game);
        blokusFrame.updateTurn(game.getCurrentPlayer());
        blokusFrame.updateTransformations(game.getCurrentPlayer().getRotationflipLeft());
        
        checkGameOver();
        
        if (game == null || game.isGameOver()) {
            return;
        }
        
        // If a player has no more possible moves, but it's their turn, display a message
        if (!game.hasPossibleMove(game.getCurrentPlayer())) {
            JOptionPane.showMessageDialog(blokusFrame, "No possible moves available. Press P to pass.");
        }
        
    }


    // End the game when none of the players can place piece or pass count reaches 4
    public void checkGameOver() {
        if (game == null || game.isGameOver()) {
            return;
        }

        if (!game.hasAnyPossibleMove() || pass >= 4) {
            game.endGame();
            blokusFrame.updateBoard(game);
            playGameOverSound();
            int choice = blokusFrame.showResults(game);

            if (choice == 0) {
                startNewGame();
            } else {
                showTitleScreen();
            }
        }
    }
    
    // Loads the game over music and play, at the same time stop the game background music if it's playing
    public void playGameOverSound() {
    	if (soundOn) {
    		clip.stop();
    		updateSoundIcon();
    	}
    	
    	Clip gameOverClip;
    	
    	try {
        	File gameOverSound = new File("music/Game Over.wav");
        	AudioInputStream audio = AudioSystem.getAudioInputStream(gameOverSound);
        	gameOverClip = AudioSystem.getClip();
        	gameOverClip.open(audio);
        	gameOverClip.start();
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, "Error playing sound: " + error.getMessage());
        }
    }

    //  Close the blokusFrame and display the title screen
    public void showTitleScreen() {
        if (blokusFrame != null) {
            blokusFrame.dispose();
            blokusFrame = null;
        }
        // close the instructionFrame too if it's open
        if (instructionsFrame != null) {
            instructionsFrame.setVisible(false);
        }

        game = null;
        chosenPiece = null;
        hoveredTile = null;
        titleFrame.setVisible(true);
    }

    // show the instruction frame and close titleFrame and blokusFrame
    public void showInstructions() {
        if (instructionsFrame == null) {
            instructionsFrame = new InstructionsFrame(this);
        }

        titleFrame.setVisible(false);
        if (blokusFrame != null) {
            blokusFrame.setVisible(false);
        }

        instructionsFrame.updateSoundIcon(soundOn);
        instructionsFrame.setVisible(true);
    }

    // Loads and play the game background music
    private void playSound() {
        try {
        	File soundFile = new File("music/Game.wav");
        	AudioInputStream audio = AudioSystem.getAudioInputStream(soundFile);
            clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            soundOn = true;
        } catch (Exception error) {
            JOptionPane.showMessageDialog(null, "Error playing sound: " + error.getMessage());
        }
    }

    // stop the music when it's playing or play the music when it's not playing
    public void updateSound() {

        soundOn = !soundOn;

        if (soundOn) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.stop();
        }
        
        updateSoundIcon();
        
    }
    
    // update the sound icon in each frame based on whether the music is playing
    public void updateSoundIcon() {
    	titleFrame.updateSoundIcon(soundOn);
        if (instructionsFrame != null) {
            instructionsFrame.updateSoundIcon(soundOn);
        }
        if (blokusFrame != null) {
            blokusFrame.updateSoundIcon(soundOn);
        }
    }
    
    @Override
	public void mouseDragged(MouseEvent event) {
		// TODO Auto-generated method stub
		
	}
    
    // Moves the piece preview with the cursor
	@Override
	public void mouseMoved(MouseEvent event) {
		if (chosenPiece != null) {
			int index = game.getCurrentPlayer().getPieces().indexOf(chosenPiece);
			blokusFrame.updateCursorPosition(event.getX(), event.getY());
		}
		else {
			blokusFrame.hideCursorImage();
		}
		
	}

}
