package model;

// This class creates AIPlayer Object
// There are two types of AIPlayer, one is to find the first possible move, 
// the other one is to find the best move in terms of score, number of times of rotation and flip
public class AIPlayer extends Player {

    // AI difficulty
    private boolean best;

    // Best move information
    private Piece bestPiece;
    private Piece bestOrientation;
    private int bestRow;
    private int bestCol;
    private int bestTime;
    private int bestScore;

    // Constructor
    public AIPlayer(String name, PlayerColour colour, boolean best) {
        super(name, colour);
        this.best = best;
    }
    
    // Create a copy of a piece for testing
    private Piece copyPiece(Piece original) {

        Piece copy = new Piece(original.getName(), original.getColor(), original.getOrientation(), original.isPlaced());

        // Loop through every block in the original piece
        for (Block block : original.getBlocks()) {
        	// create new block with the same coordinates
            copy.newBlock(block.getRow(), block.getCol());
        }

        return copy;
    }

    // Select the search algorithm based on difficulty
    public boolean findMove(Board board) {

    	// reset the best move information
    	bestPiece = null;
        bestOrientation = null;

        bestRow = -1;
        bestCol = -1;

        // any transformations need less than 10 times 
        bestTime = 10;
        bestScore = -1;
        
    	// Find Best Move AI
        if (best) {
            searchPieces(board, 0, true);
        }
        // Find First Move AI
        else {
            searchPieces(board, 0, false);
        }
        
        return bestPiece != null;
    }

    // Recursively searches all unused pieces
    private boolean searchPieces(Board board, int index, boolean findBest) {

        // Base case : all pieces have been checked
        if (index >= getPieces().size()) {
            return false;
        }

        Piece piece = getPieces().get(index);

        // Only search for unused pieces
        if (!piece.isPlaced()) {
            if (searchOrientations(board, piece, findBest)) {
                return true;
            }
        }

        // Search the next piece
        return searchPieces(board, index + 1, findBest);
    }

    // Test the possible rotations and flips
    private boolean searchOrientations(Board board, Piece original, boolean findBest) {

    	// Two possible flips
        for (int flip = 0; flip < 2; flip++) {

        	// Four possible rotations
            for (int rotation = 0; rotation < 4; rotation++) {

                int transformation = rotation + flip;

                // Three rotations with a flip is the same as one flip and one rotation
                if (flip == 1 && rotation == 3) {
                    transformation = 2;
                }

                // Check rotation and flip times left
                // if it requires more time than left, skip this orientation
                if (transformation > getRotationflipLeft()) {
                    continue;
                }

                Piece piece = copyPiece(original);

                // Use fewer rotations and flips in this case
                if (flip == 1 && rotation == 3) {

                    piece.flip();
                    piece.rotate();

                } else {

                    for (int i = 0; i < rotation; i++) {
                    	piece.rotate();
                    }

                    if (flip == 1) {
                    	piece.flip();
                    }
                }

                // Search for positions on the board using this orientation
                if (searchPositions(board, original, piece, transformation, findBest)) {
                    return true;
                }
            }
        }

        return false;
    }

    // Search all possible board positions and find the first one and best one
    private boolean searchPositions(Board board, Piece original, Piece piece, int transformation, boolean findBest) {

    	// for every cell on the board
        for (int row = 0; row < Board.size; row++) {
            for (int col = 0; col < Board.size; col++) {

            	// check if the piece can be placed
                if (board.isValidMove(piece, row, col, this)) {

                    int score = piece.size();

                 // Check if the score is higher, or an equal score with a lower number of transformation needed
                    if (score > bestScore || (score == bestScore && transformation < bestTime)) {

                        // Store the move information
                        bestPiece = original;
                        bestOrientation = piece;

                        bestRow = row;
                        bestCol = col;

                        bestTime = transformation;
                        bestScore = score;

                        // Easy AI stops at the first possible move
                        if (!findBest) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    // Copy the chosen block coordinates onto the original piece
    public void setBestMove() {

    	// loop through each block in the piece and assign the new row and col to the original one
        for (int i = 0; i < bestPiece.size(); i++) {

            Block original = bestPiece.getBlocks().get(i);
            Block newBlock = bestOrientation.getBlocks().get(i);

            original.setRow(newBlock.getRow());
            original.setCol(newBlock.getCol());
        }
    }

    // Getters and Setters
    public Piece getBestPiece() {
        return bestPiece;
    }

    public int getBestTime() {
		return bestTime;
	}

	public void setBestTime(int bestTime) {
		this.bestTime = bestTime;
	}

	public void setBest(boolean best) {
		this.best = best;
	}

	public void setBestPiece(Piece bestPiece) {
		this.bestPiece = bestPiece;
	}

	public void setBestOrientation(Piece bestOrientation) {
		this.bestOrientation = bestOrientation;
	}

	public void setBestRow(int bestRow) {
		this.bestRow = bestRow;
	}

	public void setBestCol(int bestCol) {
		this.bestCol = bestCol;
	}

	public void setBestScore(int bestScore) {
		this.bestScore = bestScore;
	}

	public Piece getBestOrientation() {
        return bestOrientation;
    }

    public int getBestRow() {
        return bestRow;
    }

    public int getBestCol() {
        return bestCol;
    }

    public int getBestScore() {
        return bestScore;
    }
    
    public boolean getBest() {
    	return best;
    }
    
}