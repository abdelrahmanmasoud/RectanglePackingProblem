package rectangle;

import java.util.ArrayList;
import java.util.List;

public class Container {
	
	private final int size;
	private final List<PositionedRectangle> positionedRectangle;
	
	public Container(int size) {
		this.size=size;
		this.positionedRectangle=new ArrayList<>();
	}
	
	public int getSIze(){
		return size;
	}
	public List<PositionedRectangle> getPositionedRectangles(){
		return new ArrayList<>(positionedRectangle);
	}
	
	public void addRectangle(PositionedRectangle rectangle) {
		positionedRectangle.add(rectangle);
	}
	public void removeRectangle(PositionedRectangle rectangle) {
		positionedRectangle.remove(rectangle);
	}
	
	public void clear_Container() {
		positionedRectangle.clear();
	}
	public int count() {
		return positionedRectangle.size();
	}
	
	public boolean within_boundaries(PositionedRectangle positionedRectangle) {
		return positionedRectangle.getX()>=0 &&
		positionedRectangle.getY()>=0 &&
		positionedRectangle.getRightBoundary() <=size&&
	    positionedRectangle.getUpperBoundary() <=size;
		
	}
	
	public boolean detects_Intersection(PositionedRectangle newRect) {
		for (PositionedRectangle existing:positionedRectangle) {
			if (existing.intersects(newRect)){
				return true;
			}
		}
		return false;
	}
	
	public PositionedRectangle location_feasible_solution(rectangle rect) {
	
	for(int rotation=0;rotation<2;rotation++) {
		if (rotation==1) {
			rect.rotate();
		}
		
		int step= Math.max(1, size/20);
		
		for (int vertical_place=0;vertical_place<size- rect.getLength();vertical_place+=step) {
			for (int horizontal_place=0;horizontal_place<size- rect.getWidth();horizontal_place+=step) {
				PositionedRectangle placement= new PositionedRectangle(rect.duplicate(),horizontal_place,vertical_place);
				if (within_boundaries(placement) && !detects_Intersection(placement)){
					return placement;
				}
			}
		}
		if(rotation==0) {
			rect.rotate();
		}
	}
   return null;
}

public Container duplicate() {
	Container duplicateContainer=new Container(size);
	for (PositionedRectangle rect:positionedRectangle) {
		duplicateContainer.addRectangle(rect.duplicate());
	}
	return duplicateContainer;
}
public int occupiedArea() {
	int totaloccupied=0;
	for (PositionedRectangle rect:positionedRectangle) {
		totaloccupied=totaloccupied+rect.getRectangle().getArea();
	}
	return totaloccupied;
}
public double spaceUtilization() {
	int area= size *size;
	return area>0? (double) occupiedArea()/area:0.0;}

public String toString() {
	double utlPercent=spaceUtilization()*100;
	return "Box:Dimensions "+size+"x"+size+", Contains "+ positionedRectangle.size()+ "rectangles, " + String.format("Utilization:%.1f%%",utlPercent);
	
}
}
