package rectangle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class awfulStart {

	public static Configuration rect_Container(List<rectangle> rect,int container_size) {
		Configuration config=new Configuration(container_size);
		
		List<rectangle>replacedList=new ArrayList<>(rect);
		Collections.shuffle(replacedList);
		
		for (rectangle rect2:replacedList) {
			Container container=new Container(container_size);
			PositionedRectangle positionedRectangle=new PositionedRectangle(rect2.duplicate(), 0, 0);
			container.addRectangle(positionedRectangle);
			config.addContainer(container);
		}
		
		return config;
	}
	public static Configuration random_rect_Container(List<rectangle> rect,int container_size) {
		Configuration config=new Configuration(container_size);
	    Random randomGeneratoRandom=new Random();
	    
	    List<rectangle>replacedList=new ArrayList<>(rect);
		Collections.shuffle(replacedList);
		
		for (rectangle rect2:replacedList) {
			boolean newCont=randomGeneratoRandom.nextDouble()<0.7;
			boolean located=false;
			
			if(!newCont) {
				for(Container container:config.getContainers()) {
					PositionedRectangle positionedRectangle= container.location_feasible_solution(rect2.duplicate());
				    if(positionedRectangle!=null) {
				    	container.addRectangle(positionedRectangle);
				    	located=true;
				    	break;
				    }
				}
			}
			if(!located) {
			Container container=new Container(container_size);
			PositionedRectangle positionedRectangle=new PositionedRectangle(rect2.duplicate(), 0, 0);
			container.addRectangle(positionedRectangle);
			config.addContainer(container);
		}
		}
		return config;
	}
	
	public static Configuration intersectionbegin(List<rectangle> rectangle,int container_size) {
//		Configuration configuration=new Configuration(container_size);
//		Container container=new Container(container_size);
//		
//		for(rectangle rect:rectangle) {
//			PositionedRectangle positionedRectangle= new PositionedRectangle(rect.duplicate(), 0, 0);
//			container.addRectangle(positionedRectangle);
//		}
//		configuration.addContainer(container);
//		return configuration;
		return rect_Container(rectangle, container_size);
	}
}
