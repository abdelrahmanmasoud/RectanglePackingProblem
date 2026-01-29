package rectangle;
import optimization.Interfaces.Neighbourhood;  
import rectangle.*;

import java.util.*;
import java.util.Spliterators.AbstractDoubleSpliterator;
public class NeighbourhoodIntersection implements Neighbourhood<Configuration> {
	 private final Random randomGenerator;
	  private final int size;
	  private double intersection_percent;
	  private final double reduction_factor;
	  private final problem problem;
  public NeighbourhoodIntersection(int size,problem problem) {
	  this.randomGenerator=new Random();
	  this.size=size;
	  this.intersection_percent=1.0;
	  this.reduction_factor=10;
	  this.problem=problem;
	  
  }
  public void reduce_tolerance() {
	  intersection_percent=Math.max(0, intersection_percent - reduction_factor);
  }
  
  public double getIntersectionPercent() {
	  return intersection_percent;
  }
  
  public double Intersection_penalty(Configuration config) {
	  double Containercount=config.getContainer_count();
	  double totIntersection= totIntersection(config);
	  
	  double penalty=Math.pow((100.0-intersection_percent)/ 10.0,2.0);
	  double additionalpen= Containercount *(100.0-intersection_percent)/100;
	  return Containercount+ penalty*totIntersection*100 +additionalpen;
  }
  private double totIntersection(Configuration config) {
	  double totIntersection=0.0;
	  
	  for(Container container:config.getContainers()) {
		  totIntersection=totIntersection+containerIntersection(container);
	  }
	  return totIntersection;
  }
  private double containerIntersection(Container container) {
	  List<PositionedRectangle> positionedRectangles= container.getPositionedRectangles();
	  double maxIntersection=0.0;
	  
	  for(int i=0;i<positionedRectangles.size();i++) {
		  for(int j=i+1;j<positionedRectangles.size();j++) {
			  double intersect=positionedRectangles.get(i).compute_ratio_of_intersection(positionedRectangles.get(j));
			  maxIntersection=Math.max(maxIntersection, intersect);
		  }
	  }
	  return maxIntersection;
  }
  public List<Configuration> produce_neighbours (Configuration nowSolution, Integer maxNeighbours){
	  List<Configuration> neighbohrs=new ArrayList<>();
		int limit;
		if (maxNeighbours!=null) {
			limit=maxNeighbours;
		}
		else  {
			limit=20;
		}
		List<Container> containers=(java.util.List<Container>) nowSolution.getContainers();
		if(containers.isEmpty()) {
			return neighbohrs;
		}
		
		for(int i=0;i<limit;i++) {
			Configuration configuration=nowSolution.duplicate();
			List<Container> containers2=(java.util.List<Container>) configuration.getContainers();
			if(containers2.isEmpty()) {
continue;			}
			Container sourceContainer= containers2.get(randomGenerator.nextInt(containers2.size()));
			
//			if(sourceContainer.count()==0) {
//				continue;
//			}
			List<PositionedRectangle> positionedRectangles= sourceContainer.getPositionedRectangles();
			if(positionedRectangles.isEmpty()) {
				continue;
			}
			PositionedRectangle positionedRectangle=positionedRectangles.get(randomGenerator.nextInt(positionedRectangles.size()));
			rectangle rectangle=positionedRectangle.getRectangle().duplicate();
			sourceContainer.removeRectangle(positionedRectangle);
			Container targetContainer;
			if(!containers2.isEmpty() && randomGenerator.nextDouble()<0.7) {
				targetContainer=containers2.get(randomGenerator.nextInt(containers2.size()));
			}
			else {
				targetContainer= new Container(size);
				configuration.addContainer(targetContainer);
			}
			int comingX= randomGenerator.nextInt(Math.max(1, size-positionedRectangle.getRectangle().getWidth()+1));
			int comingY= randomGenerator.nextInt(Math.max(1, size-positionedRectangle.getRectangle().getLength()+1));
            PositionedRectangle rectangle2=new PositionedRectangle(rectangle, comingX, comingY);
            
            if(WithinRange(rectangle2, size)  && intersection_tolerance(rectangle2,targetContainer)){
            	targetContainer.addRectangle(rectangle2);
            	configuration.purge_empty_containers();
            	neighbohrs.add(configuration);
            }
			
			
		}

return neighbohrs;
  }
  
  private boolean WithinRange(PositionedRectangle positionedRectangle,int size) {
	  return positionedRectangle.getX()>=0 &&
			  positionedRectangle.getY()>=0 &&
					  positionedRectangle.getRightBoundary() <=size &&
							  positionedRectangle.getUpperBoundary() <=size;
  }
  
  private boolean intersection_tolerance(PositionedRectangle positionedRectangle,Container container) {
	  for(PositionedRectangle positionedRectangle2:container.getPositionedRectangles()) {
			double percent=positionedRectangle.compute_ratio_of_intersection(positionedRectangle2);
			if(percent>intersection_percent) {
				return false;
			}

	  }
	  return true;
  }
  public Configuration makeFeasible(Configuration config) {
	  
//	  if(problem.feasible(config)) {
//		  return config;
//	  }
	  List<rectangle> rec_List=new ArrayList<>();
	  for(Container container:config.getContainers()) {
		  for(PositionedRectangle positionedRectangle:container.getPositionedRectangles()) {
			  rec_List.add(positionedRectangle.getRectangle().duplicate());
		  }
		  
	  }
	  
		Configuration configuration= new Configuration(size);
		//rec_List.sort((r1,r2)-> Integer.compare(r2.getArea(), r1.getArea()));
		for(rectangle rect:rec_List) {
			boolean arranged=false;
			//List<Container> container_List=new ArrayList<>(configuration.getContainers());
			//container_List.sort((r1,r2)-> Double.compare(r2.spaceUtilization(), r1.spaceUtilization()));
			for(Container container :configuration.getContainers()) {
				PositionedRectangle location=container.location_feasible_solution(rect.duplicate());
				if(location !=null) {
					container.addRectangle(location);
					arranged=true;
					break;
				}
			}
			
			if(!arranged) {
				Container container2=new Container(size);
				PositionedRectangle locationPositionedRectangle= new PositionedRectangle(rect.duplicate(), 0, 0);
				container2.addRectangle(locationPositionedRectangle);
				configuration.addContainer(container2);
				
			}
	} 
		configuration.purge_empty_containers();
		return configuration;
	}
}
