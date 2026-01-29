package rectangle;


public class PositionedRectangle {
	private final rectangle rectangle;
	private int x;
	private int y;
	
	public PositionedRectangle(rectangle rectangle,int x,int y)
	{
		this.rectangle=rectangle;
		this.x=x;
		this.y=y;
	}
	
	public rectangle getRectangle() {
		return this.rectangle;
	}
	public int getX() {
		return x;
	}
	public int getY() {
		return y;
	}
	public void setX(int x) {
		this.x=x;
	}
	public void setY(int y) {
		this.y=y;
	}
	
	public int getRightBoundary() {
		return x + rectangle.getWidth();
	}
	public int getUpperBoundary() {
		return y + rectangle.getLength();
	}
	
	public boolean intersects(PositionedRectangle other) {
		if (this.getRightBoundary() <= other.getX() || other.getRightBoundary()<=this.getX())
		{
			return false;
		}
	   if (this.getUpperBoundary() <= other.getY() || other.getUpperBoundary()<=this.getY())
		{
			return false;
		}
		
		return true;
	}
	
	public double compute_ratio_of_intersection (PositionedRectangle other) {
		if (!intersects(other)) {
			return 0.0;
		}
		
		int intresecting_width= Math.min(this.getRightBoundary(), other.getRightBoundary())- Math.max(this.getX(), other.getX());
		int intresecting_length= Math.min(this.getUpperBoundary(), other.getUpperBoundary())- Math.max(this.getY(), other.getY());
		
		double area_intersecting=intresecting_length * intresecting_width;
		
		double rectangular_area=Math.max(rectangle.getArea(),other.getRectangle().getArea());
		
		return area_intersecting/rectangular_area;

	}
	
	public PositionedRectangle duplicate() {
		return new PositionedRectangle(rectangle.duplicate(), x, y);
	}
	public String toString() {
		return rectangle + "at position (" +x + ", "+y+")";
	}
}
