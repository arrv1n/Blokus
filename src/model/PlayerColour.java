package model;
import java.awt.Color;

// This class creates the four players' colours as enum and stores the RGB colour and starting corner for each player
public enum PlayerColour {

	// four player colours with starting corner (x, y) coordinate
    BLUE(new Color(50,119,218), 0, 0),
    RED(new Color(220,50,45), 0, 19),
    GREEN(new Color(90,165,75), 19, 0),
    YELLOW(new Color(239,189,44), 19, 19);

	// instance variables
    private Color colour;
    private int startRow;
    private int startCol;

    // constructor method
    PlayerColour(Color colour, int startRow, int startCol) {
        this.colour = colour;
        this.startRow = startRow;
        this.startCol = startCol;
    }

    // getters
    public Color getPaintColor() {
        return colour;
    }

    public int getStartRow() {
        return startRow;
    }

    public int getStartCol() {
        return startCol;
    }
}