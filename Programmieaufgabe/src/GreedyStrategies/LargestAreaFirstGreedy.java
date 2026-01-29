package GreedyStrategies;

import optimization.Interfaces.GreedyInter;
import optimization.Algorithms.*;
import rectangle.Configuration;
import rectangle.*;
import java.util.*;

public class LargestAreaFirstGreedy implements GreedyInter<rectangle, Configuration> {
     public final problem problem;
     
     public LargestAreaFirstGreedy(problem problem) {
    	 this.problem=problem;
     }
     public List<rectangle> sorted_elements(List<rectangle> elements){
    	 List<rectangle> arrangedList=new ArrayList<>(elements);
    	 arrangedList.sort((r1,r2) -> Integer.compare(r2.getArea(),r1.getArea()));
    	 return arrangedList;
     }
     public Configuration greedy_solution(List<rectangle> arranged_elements) {
    	 Configuration configuration= new Configuration(problem.getSize());
    	 
    	 for(rectangle rect:arranged_elements) {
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
    			 Container container2=new Container(problem.getSize());
    			 PositionedRectangle positionedRectangle2=new PositionedRectangle(rect.duplicate(),0,0);
    			 container2.addRectangle(positionedRectangle2);
    			 configuration.addContainer(container2);
    		 }
    	 }
    	 return configuration;
     }
     
     
}
