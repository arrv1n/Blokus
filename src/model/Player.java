package model;

import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

// This class creates Player Object and stores a player's name, colour, pieces, score, and remaining times of rotation and flip
public class Player {

	// instance variables
    private String name;
    private PlayerColour colour;
    private ArrayList<Piece> pieces;
    private int score;
    private int rotationflipLeft;
    private boolean isFirstMove;

    // constructor method
    public Player(String name, PlayerColour colour) {
        this.name = name;
        this.colour = colour;
        this.pieces = new ArrayList<Piece>();
        this.score = 0;
        this.rotationflipLeft = 10;
        this.isFirstMove = true;
        loadPieces();
    }

    // getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PlayerColour getColour() {
        return colour;
    }

    public void setColour(PlayerColour colour) {
        this.colour = colour;
    }

    public ArrayList<Piece> getPieces() {
        return pieces;
    }

    public void setPieces(ArrayList<Piece> pieces) {
        this.pieces = pieces;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void addScore(int points) {
        score += points;
    }

    public int getRotationflipLeft() {
        return rotationflipLeft;
    }

    public void setRotationflipLeft(int number) {
    	if (number <= 0) this.rotationflipLeft = 0;
    	this.rotationflipLeft = number;
    }

    // Deducts the number of rotation and flip times for players
    public boolean useTransformations(int number) {
        if (number < 0 || number > rotationflipLeft) {
            return false;
        }

        rotationflipLeft -= number;
        return true;
    }

    // Returns whether current turn is the first movement for the player
    public boolean isFirstMove() {
        return isFirstMove;
    }

    // Sets whether the player needs to make first movement
    public void setFirstMove(boolean firstMove) {
        isFirstMove = firstMove;
    }

    // Reads the piece files and store all pieces in an arraylist
    private void loadPieces() {
    	
    	Scanner inputFile;

        try {
        	
        	inputFile = new Scanner(new File("text/PieceFile.txt"));

            while (inputFile.hasNextLine()) {

                String fileName = inputFile.nextLine();
                
                Scanner pieceFile;

                try {
                	
                	pieceFile = new Scanner(new File("files/" + fileName));

                    String name = pieceFile.nextLine();

                    int rows = pieceFile.nextInt();
                    pieceFile.nextLine(); 

                    Piece piece = new Piece(name, colour.toString(), "0", false);

                    for (int row = 0; row < rows; row++) {

                        String line = pieceFile.nextLine();
                        for (int col = 0; col < line.length(); col++) {
                            if (line.charAt(col) == 'x') {
                                piece.newBlock(row, col);
                            }
                        }
                    }

                    pieces.add(piece);
                    
                } catch (FileNotFoundException event) {
                	System.out.println("File not found");
                }
            }
            inputFile.close();

        } catch (FileNotFoundException event) {
        	System.out.println("File not found");
        }
    }
}
