package rectangle;
import optimization.Interfaces.*; 
import optimization.Algorithms.*;


import java.util.*;

public class problem implements optimization.Interfaces.problem<Configuration>{
	private final int size;
	private final List<rectangle> rectangles;

	public problem(List<rectangle> rectangles,int size) {
		this.size=size;
		this.rectangles=new ArrayList<>(rectangles);
	}
	public List<rectangle> getRectangle(){
		return new ArrayList<>(rectangles);
	}
	public int getSize() {
		return size;
	}
	
//	public Configuration starting_by_bad_solution() {
//		Configuration config=new Configuration(size);
//		List<rectangle> randomed=new ArrayList<>(rectangles);
//		Collections.shuffle(randomed);
//		
//		for (rectangle rect:randomed) {
//			Container container=new Container(size);
//			PositionedRectangle rectangle=new PositionedRectangle(rect.duplicate(), 0, 0);
//			container.addRectangle(rectangle);
//			config.addContainer(container);
//		}
//		return config;
//	}
	
	public double eval_objective(Configuration configuration) {
//		double count=configuration.getContainer_count();
//		double penalty=0.0;
//		
//		for(Container container:configuration.getContainers()) {
//			double util=container.spaceUtilization();
//			if(util<0.4 && container.count()>0) {
//				penalty=penalty +(0.3-util);
//			}
//		}
//		return count+penalty;
		return configuration.getContainer_count();
	}
	public boolean feasible(Configuration solution) {
		if (solution.totalRecs()!= rectangles.size()) {
			return false;
		}
		
		for (Container container:solution.getContainers()) {
			List<PositionedRectangle> rectangles= container.getPositionedRectangles();
			
			for (int i=0;i<rectangles.size();i++) {
				PositionedRectangle positionedRectangle =rectangles.get(i);
				
				if(!container.within_boundaries(positionedRectangle)) {
					return false;
				}
				for (int j=i+1;j<rectangles.size();j++) {
					PositionedRectangle positionedRectangle2 =rectangles.get(j);
					
					if(positionedRectangle.intersects(positionedRectangle2)) {
						return false;
					}
			}
		}
		}
		return true;
		
	}
	public Configuration greedy_start_solution() {
   	 Configuration configuration= new Configuration(size);
		 List<rectangle> arranged=new ArrayList<>(rectangles);
		 arranged.sort((r1,r2)-> Integer.compare(r2.getArea(), r1.getArea()));

   	 for(rectangle rect:arranged) {
   		 boolean located=false;
   		 List<Container> arrangedContainers=new ArrayList<>(configuration.getContainers())  ;
   		 arrangedContainers.sort((b2,b1) -> Double.compare(b2.spaceUtilization(), b1.spaceUtilization()));
   		 
   		 for(Container container:configuration.getContainers()) {
   		 PositionedRectangle positionedRectangle=container.location_feasible_solution(rect.duplicate());
   		 if (positionedRectangle!=null) {
   			 container.addRectangle(positionedRectangle);
   			 located=true;
   			 break;
   		 }
   	 }
   		 if(!located) {
   			 Container container2=new Container(size);
   			 PositionedRectangle positionedRectangle2=new PositionedRectangle(rect.duplicate(),0,0);
   			 container2.addRectangle(positionedRectangle2);
   			 configuration.addContainer(container2);
   		 }
   	 }
   	 return configuration;
    }
}
