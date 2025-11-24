package GUI;

import java.awt.*;
import javax.swing.JComponent;
import java.awt.event.*;
import java.util.*;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import GameDesign.CellCoords;
import GameDesign.GameDifficulty;
import GameDesign.MineSweeperModel;

public class GameGUI extends JComponent{
	private static JFrame currentFrame;
	
	private static final long serialVersionUID = 1L;
	private MineSweeperModel gameModel;
        @SuppressWarnings("FieldMayBeFinal")
	private static int CELL_DIMENSION = 30;
        @SuppressWarnings("FieldMayBeFinal")
	private static boolean RAISED_CELL = true;
	
	public GameGUI(MineSweeperModel gm){
		gameModel = gm;
		
		//set preferred size
		setPreferredSize(new Dimension(gameModel.getCols()*CELL_DIMENSION,
				gameModel.getRows()*CELL_DIMENSION));
		
		
		addMouseListener(new MouseAdapter() {
                        @Override
			public void mouseClicked(MouseEvent evt) {
				Point point = evt.getPoint();
				
				//determining which cell is clicked
				int row = (int) (point.y / CELL_DIMENSION);
				int col = (int) (point.x / CELL_DIMENSION);
				//System.out.println(row + ", " + col);
				gameModel.startCell = new CellCoords(row,col);
				gameModel.setField(row, col);
				repaint();
				//System.out.println("noofcovers: " + gameModel.noOfCovers);
				gameModel.status = gameModel.checkStatus();
				//System.out.println("status: " + gameModel.status);
				if (gameModel.status == -1) {
					JOptionPane.showMessageDialog(currentFrame, "You Lost! :(");

				} else if (gameModel.status == 1) {
					JOptionPane.showMessageDialog(currentFrame, "You Won! :)");
				}

				if (gameModel.status != 0) {
					// Instead of exiting, offer to play again
					promptPlayAgain();
				}
			}
		});
	}
	

        @Override
	public void paintComponent(Graphics g) {
		Graphics graphics = (Graphics2D) g;
		graphics.setFont(new Font("TimesRoman", Font.PLAIN, CELL_DIMENSION - 4));
		
		//setting background
		graphics.fillRect(0, 0, getWidth(), getHeight()); 
	
		//drawing the field
		for (int row = 0; row < gameModel.getRows(); row++) {
			for (int col = 0; col < gameModel.getCols(); col++) {
				//sets bg color to black
				graphics.setColor(Color.BLACK);
				graphics.fill3DRect(row*CELL_DIMENSION, col*CELL_DIMENSION,
						CELL_DIMENSION, CELL_DIMENSION, RAISED_CELL);
				//draws the white grid
				graphics.setColor(Color.WHITE);
				graphics.drawRect(row*CELL_DIMENSION, col*CELL_DIMENSION,
						CELL_DIMENSION, CELL_DIMENSION);
				//draw the warnings if setField is called
				if (gameModel.gameStart) {
					graphics.setColor(gameModel.mineField[col][row].getColor());
					graphics.drawString(Integer.toString(gameModel.mineField[col][row].getNum()),
							row*CELL_DIMENSION+10, col*CELL_DIMENSION+25);
					//System.out.print(gameModel.mineField[row][col].getNum());
				}
			}
			//System.out.println();
		}
		//System.out.println();
		
		//drawing the covers on top
		if (!gameModel.gameStart) {
			for (int row = 0; row < gameModel.getRows(); row++) {
				for (int col = 0; col < gameModel.getCols(); col++) {
					//sets top cover color to gray
					graphics.setColor(Color.GRAY);
					graphics.fill3DRect(col*CELL_DIMENSION, row*CELL_DIMENSION,
							CELL_DIMENSION, CELL_DIMENSION, RAISED_CELL);
					graphics.setColor(Color.WHITE);
					//draws the white grid
					graphics.drawRect(col*CELL_DIMENSION, row*CELL_DIMENSION,
							CELL_DIMENSION, CELL_DIMENSION);
				}
			}
		} else {
			gameModel.noOfCovers = 0;
			ArrayList<Integer> list = gameModel.removeCells(gameModel.startCell.x, gameModel.startCell.y);
			//gameModel.noOfCovers += list.size();
			for (int row = 0; row < gameModel.getRows(); row++) {
				for (int col = 0; col < gameModel.getCols(); col++) {
					if (!list.contains(gameModel.getFieldPos(row, col))) {
						gameModel.noOfCovers++;
						//sets top cover color to gray
						graphics.setColor(Color.GRAY);
						graphics.fill3DRect(col*CELL_DIMENSION, row*CELL_DIMENSION,
								CELL_DIMENSION, CELL_DIMENSION, RAISED_CELL);
						graphics.setColor(Color.WHITE);
						//draws the white grid
						graphics.drawRect(col*CELL_DIMENSION, row*CELL_DIMENSION,
								CELL_DIMENSION, CELL_DIMENSION);
					}
				}
			}
		}
		
	}

	    /** Show the level picker and start a new game. */
    private static void startNewGame() {
        String[] levelOptions = { "EASY", "MEDIUM", "HARD" };

        Object choice = JOptionPane.showInputDialog(
                currentFrame,
                "Pick a level!",
                "Select difficulty",
                JOptionPane.PLAIN_MESSAGE,
                null,
                levelOptions,
                levelOptions[0]
        );

        // User hit Cancel or closed the dialog
        if (choice == null) {
            if (currentFrame != null) {
                currentFrame.dispose();
            }
            return;
        }

        GameDifficulty difficulty = GameDifficulty.valueOf(choice.toString());

        // Close old frame (if any) and start a fresh one
        if (currentFrame != null) {
            currentFrame.dispose();
        }
        createAndDisplayGUI(new MineSweeperModel(difficulty));
    }

    /** After game over, ask if the player wants to play again. */
    private static void promptPlayAgain() {
        int result = JOptionPane.showConfirmDialog(
                currentFrame,
                "Play again?",
                "Game over",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            startNewGame();
        } else {
            // No or dialog closed → just close the window
            if (currentFrame != null) {
                currentFrame.dispose();
            }
        }
    }
	
	public static void createAndDisplayGUI(MineSweeperModel gameModel) {
		GameGUI game = new GameGUI(gameModel);

		JFrame frame = new JFrame("MineSweeper: level " + game.gameModel.level);
		currentFrame = frame;  // <-- add this line

		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(game);
		frame.pack();

		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		int x = (screenSize.width - frame.getWidth()) / 2;
		int y = (screenSize.height - frame.getHeight()) / 2;
		frame.setLocation(x, y);

		frame.setVisible(true);
	}
	
	// public static void main(String[] args) {
	// 	System.out.println("GameGUI main() started");
	// 	@SuppressWarnings("Convert2Lambda")
	// 	Runnable createShowGUI = new Runnable() {
	// 		@Override
	// 		public void run() {
	// 			String[] levelOptions = {"EASY", "MEDIUM", "HARD"};
	// 			String level = JOptionPane.showInputDialog(null, "Pick a level!", null, 
	// 					JOptionPane.PLAIN_MESSAGE, null, levelOptions, levelOptions[0]).toString();
	// 			GameGUI.createAndDisplayGUI(new MineSweeperModel(GameDifficulty.valueOf(level)));
	// 		}
	// 	};
	// 	SwingUtilities.invokeLater(createShowGUI);
	// }
	public static void main(String[] args) {
		System.out.println("GameGUI main() started");
		SwingUtilities.invokeLater(GameGUI::startNewGame);
	}


}
