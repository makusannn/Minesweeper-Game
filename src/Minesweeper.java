import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class Minesweeper {

    private class MineTiles extends JButton {
        int row; //member variable for row number
        int col; //member variable for column number

        //Constructor, defining MineTiles
        public MineTiles(int row, int col){
            //passing in the row and column numbers and assign them to the member variables
            this.row = row;
            this.col = col; 
        }
    }
    
    int tileSize = 70; //Each tile is going to be 70x70 pixels
    int numRows = 10;
    int numCols = numRows; //Setting it equal to numRows to create a square board
    int boardWidth = numCols * tileSize; //It will multiply the numCols (8) and the tileSize (70) which is 560 pixels
    int boardHeight = numRows * tileSize; //It will multiply the numRows (8) and the tileSize (70) which is 560 pixels

    JFrame frame = new JFrame("Minesweeper"); //Creating the game window
    JLabel textLabel = new JLabel(); //label for text MINESWEEPER
    JPanel textPanel = new JPanel(); //panel for text MINSWEEPER
    JPanel boardPanel = new JPanel(); //panel for board
    
    //Placing random mines
    int mineCount = 10; //number of mines that will be placed randomly

    //using 2D array to store each mine tiles so we know where each tile is
    MineTiles[][] board = new MineTiles[numRows][numCols];

    //using ArrayList to create mine tiles
    ArrayList<MineTiles> mineList;

    //Creating Random object for the mines
    Random random = new Random(); 

    int tilesClicked = 0; //goal is to click all tiles except for the ones containing mines
    boolean gameOver = false; 

    //Constructor
    Minesweeper() {
        //Game Window
        frame.setSize(boardWidth, boardHeight + 50); //specifying the size using parameters
        frame.setLocationRelativeTo(null); //this will open the window at the center of our screen
        frame.setResizable(false); //so the window frame cannot be resized by the user by dragging its edges or corners.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //when you press on the X button on the window, it will terminate the program 
        frame.setLayout(new BorderLayout());

        //for text MINSWEEPER
        textLabel.setFont(new Font("Arial Unicode MS", Font.BOLD, 25)); //setting the font text as Arial, bold and in size of 25
        textLabel.setHorizontalAlignment(JLabel.CENTER); //centering the text
        textLabel.setText("Minesweeper: " + Integer.toString(mineCount) + "💣"); //labeling the text
        textLabel.setOpaque(true); //makes the background of the label visible

        textPanel.setLayout(new BorderLayout()); //is set up to arrange the text MINESWEEPER in NORTH region or above
        textPanel.add(textLabel); //adding the attributes of JLabel to JPanel
        frame.add(textPanel, BorderLayout.NORTH); //adding JPanel to JFrame, placing the text above/NORTH

        boardPanel.setLayout(new GridLayout(numRows, numCols)); //creating grid using parameters numRows as the number of colums and numCols as the number of columns, it will be an 8x8 grid
         
        frame.add(boardPanel);

        //filling the grid with mine tiles using nested for loops
        for(int row = 0; row < numRows; row++) {
            for(int col = 0; col < numCols; col++) {
                MineTiles tile = new MineTiles(row, col);
                board[row][col] = tile;

                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 25 )); //specifying Unicode MS so we can display emojis
                //tile.setText("💣");
                tile.addMouseListener(new MouseAdapter(){
                    //overriding mouse pressed
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if(gameOver) {
                            return;
                        }
                        MineTiles tile = (MineTiles)e.getSource(); //we need to distinguish whether it's a left click (opening the tiles) or right click (placing a flag)

                        //left click (button1)
                        if (e.getButton() == MouseEvent.BUTTON1) {
                            if(tile.getText() == "") {//this means we haven't opened it, by default all tiles dont have any text on it
                                if(mineList.contains(tile)) { //if the tile is empty, we want to check to see if its in the mine list
                                    revealMines(); //if it's in mine list, it's essentially game over
                                }
                                else {
                                    checkMine(tile.row, tile.col); //check for mines
                                }
                            }
                        }
                        //right click (button3)
                        else if(e.getButton() == MouseEvent.BUTTON3) {
                            if(tile.getText() == "" && tile.isEnabled()) { //we wont be able to place a flag on a clicked tile
                                tile.setText("🚩");
                            }
                            else if(tile.getText() == "🚩") { //to not click the tile with a flag
                                tile.setText("");
                            }
                        }
                    }
                });
                boardPanel.add(tile); //adding tile to the board panel
            }
        }

        frame.setVisible(true); //makes the window frame appear or be visible on the screen
        
        //calling set mines function
        setMines();
    }

    void setMines() {
        //creating arraylist for the mine list
        mineList = new ArrayList<MineTiles>();

        //placing random mines
        int mineLeft = mineCount;
        while(mineLeft > 0) {
            int row = random.nextInt(numRows); //rows 0-7 index
            int col = random.nextInt(numCols); //columns 0-7 index
            
            MineTiles tile = board[row][col]; //get the tile at row and column numbers

            if(!mineList.contains(tile)) { //checking if mineList already has this tile
                mineList.add(tile);
                mineLeft -= 1;
            }

        } 
    }

    //if the player clicked on a tile that's in the mine list, this method is for revealing the mines
    void revealMines() {
        //iterate through the arraylist containing all the tiles with mines
        for(int i = 0; i < mineList.size(); i++) {
            MineTiles tile = mineList.get(i);
            tile.setText("💣");
        }

        //losing condition
        gameOver = true;
        textLabel.setText("Game Over!😭");
        showResetDialog("Game Over!😭");
    }

    //this method is to take in the row and column numbers and to check for how many mines are nearby 
    void checkMine(int row, int col) {
        //checking if the rows and columns are within bounds
        if(row < 0 || row >= numRows || col < 0 || col >= numCols) {
            return;
        }
        
        MineTiles tile = board[row][col];
        //disabling the clicked buttons so that we cannot click it again
        if(!tile.isEnabled()) { //if a tile has been clicked on
            return;
        }
        tile.setEnabled(false); //this will disable the button
        tilesClicked += 1; //for winning case

        int minesFound = 0; //checking the surrounding tiles

         //top 3 tiles
         minesFound += countMine(row - 1, col - 1); //top left
         minesFound += countMine(row - 1, col);     //top 
         minesFound += countMine(row - 1, col + 1); //top right

         //left and right tiles
         minesFound += countMine(row, col - 1);     //left
         minesFound += countMine(row, col + 1);     //right

         //bottom 3 tiles
         minesFound += countMine(row + 1, col - 1); //bottom left
         minesFound += countMine(row + 1, col);     //bottom 
         minesFound += countMine(row + 1, col + 1); //bottom right

         if(minesFound > 0){
            tile.setText(Integer.toString(minesFound)); //identifying the number of mines surrounding the tile
         }
         else {
            tile.setText(""); //placing an empty text to a tile that has no mine surrounding it

            //checking empty tiles
            //top 3 tiles
            checkMine(row - 1, col - 1); //top left
            checkMine(row - 1, col);     //top 
            checkMine(row - 1, col + 1); //top right

            //left and right tiles
            checkMine(row, col - 1);     //left
            checkMine(row, col + 1);     //right

            //bottom 3 tiles
            checkMine(row + 1, col - 1); //bottom left
            checkMine(row + 1, col);     //bottom 
            checkMine(row + 1, col + 1); //bottom right
         }
         
         if(tilesClicked == numRows * numCols - mineList.size()) { //for winning case
            gameOver = true;
            textLabel.setText("Mines Cleared!🙌");
            showResetDialog("Mines Cleared!🙌");
         }
    }

    int countMine(int row, int col){
        //checking whether or not the row and column are within bounds
        if(row < 0 || row >= numRows || col < 0 || col >= numCols) {
            return 0;
        }
        if(mineList.contains(board[row][col])) {
            return 1;
        }
        return 0;
    }

    //this method is to reset the game state
    void resetGame() {
        gameOver = false; //setting the gameOver flag to false, meaning the game is not over.
        tilesClicked = 0; //Reset the count of tiles clicked to 0
        textLabel.setText("Minesweeper: " + Integer.toString(mineCount) + "💣"); // Update the text label to show the initial mine count
        
        // Reset all tiles
        for (int row = 0; row < numRows; row++) { //nester for loop through each row
            for (int col = 0; col < numCols; col++) { //loop through each column
                MineTiles tile = board[row][col]; //getting the tile at the current row and column
                tile.setEnabled(true); //enabling the tile allowing it to be clicked again
                tile.setText(""); //clearing any text on the tile
            }
        }
        
        // Reset mines
        setMines(); //calling on the setMines method to place mines on the board again
    }

    // method to show reset dialog
    void showResetDialog(String message) {
        int result = JOptionPane.showOptionDialog(
            frame,
            message + "\nDo you want to play again?",
            "Game Over",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            null,
            null
        );
        
        if (result == JOptionPane.YES_OPTION) { //if the user selects YES
            resetGame(); //this will reset the game
        } else {
            frame.dispose(); //this will terminate the game
        }
    }
}
