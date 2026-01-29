package rectangle;

import optimization.Interfaces.Neighbourhood; 
import optimization.Interfaces.solution;
import rectangle.*;

import java.util.*;




public class neighbourhoodGeometry implements Neighbourhood<Configuration> {
	private final Random random;
	private final int size;
	
	public neighbourhoodGeometry(int size) {
		this.size=size;
		this.random= new Random();
	}
	
	public List<Configuration> produce_neighbours (Configuration nowSolution, Integer maxNeighbours){
		List<Configuration> neighbohrs=new ArrayList<>();
		int limit;
		if (maxNeighbours!=null) {
			limit=maxNeighbours;
		}
		else  {
			limit=30;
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
			Container sourceContainer= containers2.get(random.nextInt(containers2.size()));
			
//			if(sourceContainer.count()==0) {
//				continue;
//			}
			List<PositionedRectangle> positionedRectangles= sourceContainer.getPositionedRectangles();
			if(positionedRectangles.isEmpty()) {
				continue;
			}
			PositionedRectangle positionedRectangle=positionedRectangles.get(random.nextInt(positionedRectangles.size()));
			rectangle rectangle=positionedRectangle.getRectangle().duplicate();
			sourceContainer.removeRectangle(positionedRectangle);
			Boolean moveBoolean=random.nextDouble()<0.6;
			if(!moveBoolean) {
				Container targetContainer=sourceContainer;
				PositionedRectangle positionedRectangle2= rand_feasible(rectangle,targetContainer);
				if(positionedRectangle2!=null) {
					targetContainer.addRectangle(positionedRectangle2);
					configuration.purge_empty_containers();
					neighbohrs.add(configuration);
				}
			}
			else {
				Container targetContainer;
				if(containers2.size()>1 && random.nextDouble()<0.8) {
					targetContainer=containers2.get(random.nextInt(containers2.size()));

				}else {
					targetContainer= new Container(size);
					configuration.addContainer(targetContainer);
				}
	            PositionedRectangle rectangle2=rand_feasible(rectangle,targetContainer);
	            if(rectangle2!=null) {
	            	targetContainer.addRectangle(rectangle2);
	            	configuration.purge_empty_containers();
	            	neighbohrs.add(configuration);
	            }

			}
		}
//			if(!containers2.isEmpty() && randomGenerator.nextDouble()<0.7) {
//				targetContainer=containers2.get(randomGenerator.nextInt(containers2.size()));
//			}
//			
//			int comingX= randomGenerator.nextInt(Math.max(1, size-positionedRectangle.getRectangle().getWidth()+1));
//			int comingY= randomGenerator.nextInt(Math.max(1, size-positionedRectangle.getRectangle().getLength()+1));
//            PositionedRectangle rectangle2=new PositionedRectangle(rectangle, comingX, comingY);
//            
//            if(WithinRange(rectangle2, size)  && intersection_tolerance(rectangle2,targetContainer)){
//            	targetContainer.addRectangle(rectangle2);
//            	configuration.purge_empty_containers();
//            	neighbohrs.add(configuration);
//            }
//			
//			
//		}
//		
//		int typesOperations=limit/3;
//		
//		neighbohrs.addAll(reposition(nowSolution,typesOperations,containers));
//		neighbohrs.addAll(containerMoves(nowSolution,typesOperations,containers));
//		neighbohrs.addAll(rotation(nowSolution,typesOperations,containers));

return neighbohrs;
	}
	private PositionedRectangle rand_feasible(rectangle rect,Container container) {
		for(int i=0;i<25;i++) {
			if(new Random().nextBoolean()) {
				rect.rotate();
			}
			
			int maxX=Math.max(1, size-rect.getWidth());
			int maxY=Math.max(1, size-rect.getLength());
			int x=new Random().nextInt(maxX+1);
			int y=new Random().nextInt(maxY+1);
			
			PositionedRectangle positionedRectangle=new PositionedRectangle(rect.duplicate(), x, y);
			if(container.within_boundaries(positionedRectangle) && !container.detects_Intersection(positionedRectangle)) {
				return positionedRectangle;
			}
		}
		return null;
	}
	private List<Configuration> reposition (Configuration nowSolution, int operlimit,List<Container>containers){
		
		List<Configuration> neighbohrs=new ArrayList<>();
        //List<Container> containers=(java.util.List<Container>)(nowSolution).getContainers();
        
        for (int i=0;i<operlimit && i<containers.size()*3;i++) {
        	Container origin= nonemptyRandomContainer(containers);
        	if(origin==null) {
        		continue;
        	}
        	//Container ArrivalContainer=containers.get(random.nextInt(containers.size()));
        	
        	PositionedRectangle target=RandomRec(origin);
        	int maximum_X=size-target.getRectangle().getWidth();
        	int maximum_Y=size-target.getRectangle().getLength();
            
        	if (maximum_X<=0 || maximum_Y<=0) {
        		continue;
        	}
        	int X_current= random.nextInt(maximum_X+1);
        	int Y_current= random.nextInt(maximum_Y+1);
        	
        	Configuration neighbour= nowSolution.duplicate();
    		List<Container> neighbourContainers=new ArrayList<>(neighbour.getContainers());
    		Container neighbourOrigion=neighbourContainers.get(containers.indexOf(origin));
    		
    		for(PositionedRectangle rectangle:neighbourOrigion.getPositionedRectangles()) {
    			if (rectangle.getRectangle().getId()== target.getRectangle().getId()){
    				rectangle.setX(X_current);
    				rectangle.setY(Y_current);
    				neighbohrs.add(neighbour);
    				break;
    			}
    		}
        	
        	
        	
        	
        }
        return neighbohrs;
	}
	
	private List<Configuration> containerMoves(Configuration nowSolution, int operlimit,List<Container>containers){
		List<Configuration> neighbohrs=new ArrayList<>();
        //List<Container> containers= (java.util.List<Container>)nowSolution.getContainers();
        
        if (containers.size()<2) {
        	return neighbohrs;
        }
        
        for (int i=0;i<operlimit;i++) {
        	Container origin= nonemptyRandomContainer(containers);
        	if(origin==null) {
        		continue;
        	}
        	
        	Container arrivalContainer=containers.get(random.nextInt(containers.size()));
        	PositionedRectangle target=RandomRec(origin);
        	
        	if(origin==arrivalContainer)
        	{
        		continue;
        	}
        	
        	
        	//if(positionedRectangle!=null) {
        		Configuration neighbour= nowSolution.duplicate();
        		List<Container> neighbourContainers=new ArrayList<>(neighbour.getContainers());
        		
        		Container neighbourOrigion=neighbourContainers.get(containers.indexOf(origin));
        		Container neighbourArrivalContainer=neighbourContainers.get(containers.indexOf(arrivalContainer));
        		
        		PositionedRectangle to_movePositionedRectangle=null;
        		for(PositionedRectangle rectangle:neighbourOrigion.getPositionedRectangles()) {
        			if (rectangle.getRectangle().getId()== target.getRectangle().getId()){
        				to_movePositionedRectangle=rectangle;
        				break;
        			}
        		}
        		if(to_movePositionedRectangle!=null) {
        		neighbourOrigion.removeRectangle(to_movePositionedRectangle);
        		PositionedRectangle positionedRectangle=arrivalContainer.location_feasible_solution(to_movePositionedRectangle.getRectangle());
        		if(positionedRectangle!=null) {
            		neighbourArrivalContainer.addRectangle(positionedRectangle);
            		neighbour.purge_empty_containers();
            		neighbohrs.add(neighbour);
        		}
        		
        		else {
        			neighbourOrigion.addRectangle(to_movePositionedRectangle);
        		}
        
        }
            }
        	return neighbohrs;
        
	}
	private List<Configuration> rotation (Configuration nowSolution, int operlimit,List<Container>containers){
		List<Configuration> neighbohrs=new ArrayList<>();
        //List<Container> containers=(java.util.List<Container>) nowSolution.getContainers();
        
        for (int i=0;i<operlimit;i++) {
        	Container origin= nonemptyRandomContainer(containers);
        	if(origin==null) {
        		continue;
        	}
        	
        	PositionedRectangle target=RandomRec(origin);
    		Configuration neighbour= nowSolution.duplicate();
    		List<Container> neighbourContainers=new ArrayList<>(neighbour.getContainers());
    		Container container=neighbourContainers.get(containers.indexOf(origin));
            for(PositionedRectangle rect:container.getPositionedRectangles()) {
            	if (rect.getRectangle().getId()==target.getRectangle().getId()) {
            		rect.getRectangle().rotate();
            		if(intersects_in_exception_with(container, rect)) {
            			neighbohrs.add(neighbour);
            		}
            		else {
            			rect.getRectangle().rotate();
            		}
            		break;
            	}
            }
            	
            }
        	return neighbohrs;
	}
	private Container nonemptyRandomContainer(List<Container> containers) {
		List<Container> nonEmptyContainers= new ArrayList<>();
		for(Container container:containers) {
			if (container.count()>0) {
				nonEmptyContainers.add(container);
			}
		}
		return nonEmptyContainers.isEmpty() ? null: nonEmptyContainers.get(random.nextInt(nonEmptyContainers.size()));
		
	}
	private PositionedRectangle RandomRec(Container container) {
		List<PositionedRectangle> positionedRectangle= container.getPositionedRectangles();
		return positionedRectangle.get(random.nextInt(positionedRectangle.size()));
	}
private boolean intersects_in_exception_with(Container container,PositionedRectangle positionedRectangle) {
	if(!container.within_boundaries(positionedRectangle)) {
		return false;
	}
	for(PositionedRectangle other: container.getPositionedRectangles()) {
		if(other.getRectangle().getId() !=positionedRectangle.getRectangle().getId() && other.intersects(positionedRectangle)) {
			return false;
		}
	}
	return true;
}

}
