package GameDesign;

import java.awt.Color;

public enum MineCell {
	EMPTY(Color.BLACK, 0), 
	ONE(Color.WHITE, 1), 
	TWO(Color.PINK, 2), 
	THREE(Color.MAGENTA, 3), 
	FOUR(Color.CYAN, 4),
	FIVE(Color.BLUE, 5),
	SIX(Color.GREEN, 6),
	SEVEN(Color.YELLOW,7),
	EIGHT(Color.ORANGE, 8),
	BOMB(Color.RED,9);
	
	private final Color color;
	private final int num;
	
	private MineCell(Color color, int num) {
		this.color = color;
		this.num = num;
	}
	
	public Color getColor() {
		return color;
	}
	
	 public int getNum() {
		 return num;
	 }
	 
}
