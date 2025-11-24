package GameDesign;

public class CellCoords {
	public Integer x, y;
	public CellCoords(Integer x, Integer y) {
		this.x = x;
		this.y = y;
	}
	
	@Override
	public String toString() {
		return x.toString() + ", " + y.toString();
	}
}
