package GameDesign;

import java.util.*;

public class MineSweeperModel {

	public MineCell[][] mineField;
	public GameDifficulty level;
	public int[] bombs;
	public boolean gameStart = false; //false means game hasnt started
	public ArrayList<Integer> cellsToRemoveList = new ArrayList<Integer>();
	public CellCoords startCell;
	public boolean setFieldFlag = false; //false means field has not been set yet
	public int status;
	public int noOfCovers;
	
	//creates empty minefield
 	public MineSweeperModel(GameDifficulty level) {
		this.level = level;
		this.mineField = new MineCell[level.getRows()][level.getCols()];
		for (int row = 0; row < level.getRows(); row++) {
			for (int col = 0; col < level.getCols(); col++) {
				mineField[row][col] = MineCell.EMPTY;
			}
		}
	}
	
	//redundant
	public int getRows() {
		return level.getRows();
	}
	
	//redundant
	public int getCols() {
		return level.getCols();
	}
	
	//returns mineField
	public MineCell[][] getField() {
		return mineField;
	}

	//for each cell in mineField, return a numeric value from 1 to n (total number of cells)
	public int getFieldPos(int row, int col) {
		return row *level.getCols() + col + 1;
	}
	
	/*
	 * returns field positions around inputted cell parameter
	 * I am trying to ensure that immediate surroundings of starting cell does not have bombs.
	 * If it does, it implies the starting cell to have a number, and we dont want that.
	 */
	public ArrayList<Integer> noBombsList(int row, int col) {
		ArrayList<Integer> bombNotHereList = new ArrayList<>();
		for (int r = row - 1; r <= row + 1; r++) {
			for (int c = col - 1; c <= col + 1; c++) {
				if (r >= 0 && r < level.getRows() && c >= 0 && c < level.getCols()) {
					bombNotHereList.add(getFieldPos(r,c));
				}
			}
		}
		return bombNotHereList;
	}
	
	//returns an array of values from 1 to n (minefield size)
	//each value is the placement of a bomb on the field
	//parameter cell of (row,col) should definitely not have a bomb
	public int[] getBombPlacement(int row, int col) {
		ArrayList<Integer> bombNotHereList = noBombsList(row, col);
		bombs = new int[level.getBombCount()];
		
		//create random set of values; these values are potential field positions for where we want bombs to be
		ArrayList<Integer> list = new ArrayList<Integer>(); //stores all possible field positions that can hold a bomb
        for (int i=1; i<=level.getCols()*level.getRows(); i++) {
        	if (!bombNotHereList.contains(i)) {
        		list.add(i);
        	}
        }
        Collections.shuffle(list);
        
        //add values to bombs array
        for (int i = 0; i < level.getBombCount(); i++) {
        	bombs[i] = list.get(i);
        }
        
        Arrays.sort(bombs);
		return bombs;
	}
	
	//row, col, is the index of the first square clicked by user
	//that is the index set to avoid  
	public void setField(int rowIndex, int colIndex) {
		if (!setFieldFlag) {
			//first, get the bombs
			this.bombs = getBombPlacement(rowIndex, colIndex);
			//then set the bombs
			int ctr; //traverses through rows of mineField
			for (int bombsInd = 0; bombsInd < bombs.length; bombsInd++) {
				ctr = 0;
				//get to the row we want
				while (bombs[bombsInd] > ctr*level.getCols()) {
					ctr++;
				}
				//finding the col we want, then make a bomb
				for (int i = 0; i < level.getCols(); i++) {
					if (i == bombs[bombsInd] - (level.getCols()*(ctr-1)) - 1) {
						mineField[ctr-1][i] = MineCell.BOMB;
					}
				}
			}
			
			//now we need to set the numbers around it
			for (int row = 0; row < level.getRows(); row++) {
				for (int col = 0; col < level.getCols();col++) {
					if (mineField[row][col] != MineCell.BOMB) {
						setWarnings(row,col);
					}
				}
			}
			gameStart = true;
			setFieldFlag = true;
		}
	}
	
	//sets number warnings in 1 cell radius of a singular cell
	//inefficent. Make it loop through whole field
	public void setWarnings(int rowIndex, int colIndex) {
		int bombCtr = 0;
		for (int row = rowIndex - 1; row <= rowIndex + 1; row++) {
			for (int col = colIndex - 1; col <= colIndex + 1; col++) {
				if (row >= 0 && row < level.getRows() && col >= 0 && col < level.getCols()) {
					if (mineField[row][col] == MineCell.BOMB) {
						bombCtr++;
					}
				}
			}
		}
		for (MineCell cell: MineCell.values()) {
			if (bombCtr == cell.ordinal()) {
				mineField[rowIndex][colIndex] = cell;
				break;
			}
		}
	}
	
	public ArrayList<Integer> removeCells(int row, int col) {
		ArrayList<Integer> toVisitList = new ArrayList<Integer>();
		HashSet<Integer> visitedList = new HashSet<Integer>();
		visitedList.add(getFieldPos(row,col));
		
		removeHelper(row,col,toVisitList,visitedList);
		
		for (Integer i: visitedList) {
			cellsToRemoveList.add(i);
		}
		cellsToRemoveList.sort(null);
		
		return cellsToRemoveList;
	}
	
	public void removeHelper(int row, int col, ArrayList<Integer> toVisitList, HashSet<Integer> visitedList) {
		boolean checkZero = false;
		for (int r = row - 1; r <= row + 1; r++) {
			for (int c = col - 1; c <= col + 1; c++) {
				if (r >= 0 && r < level.getRows() && c >= 0 && c < level.getCols() && 
 						mineField[r][c].getNum() != 9 && !((r==row)&&(c==col)) 
 						&& !visitedList.contains(getFieldPos(r,c))) {
					toVisitList.add(getFieldPos(r,c));
					if (mineField[r][c].getNum() == 0) {
						checkZero = true;
					}
				}
			}
		}
		
		while (checkZero && !toVisitList.isEmpty()) {
			int fieldPos = toVisitList.remove(0);
			visitedList.add(fieldPos);
			//if getNum at fieldPos == 0, call recursive
			CellCoords cell = getCellCoords(fieldPos);
			if (mineField[cell.x][cell.y].getNum() == 0) {
				removeHelper(getCellCoords(fieldPos).x, 
						getCellCoords(fieldPos).y, toVisitList, visitedList);
			}
		}
	}
	
	public CellCoords getCellCoords(int fieldPos) {
		int row = 0;
		//get to the row we want
		while (fieldPos > row*level.getCols()) {
			row++;
		}
		//finding the col we want, then make a bomb
		int col = fieldPos - (level.getCols()*(row-1)) - 1;
		return new CellCoords(--row,col);
	}
	
	//return -1 if bomb explodes, 0 if nothing happened, and 1 if user wins game
	public int checkStatus() {
		if (mineField[startCell.x][startCell.y].getNum() == 9) {
			return -1;
		} else {
			if (noOfCovers == level.getBombCount()+1) {
					return 1;
			} else return 0;
		}
	}
	//convert int list of fieldPos to CellCoords // not needed
	public ArrayList<CellCoords> convertToCellCoords(ArrayList<Integer> list) {
		ArrayList<CellCoords> newList = new ArrayList<CellCoords>();
		for (Integer i: list) {
			newList.add(getCellCoords(i));
		}
		return newList;
	}
	
	public static void main(String[] args) {
		
	}
}
