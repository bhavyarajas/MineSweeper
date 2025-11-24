package GameDesign;

public enum GameDifficulty {
	
	EASY(5,5,5), MEDIUM(8,8,8), HARD(12,12,12);
	
	private int rows, cols, bombCount;
	
	private GameDifficulty(int row, int col, int bombCount) {
		this.rows = row;
		this.cols= col;
		this.bombCount = bombCount;
	} 
	
	//redundant
	public int getRows() {
		return rows;
	}
	
	//redundant
	public int getCols() {
		return cols;
	}
	
	public int getBombCount() {
		return bombCount;
	}
	
	
}
