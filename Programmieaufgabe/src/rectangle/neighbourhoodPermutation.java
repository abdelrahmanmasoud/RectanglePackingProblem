package rectangle;
import optimization.Interfaces.Neighbourhood;  
import rectangle.*;

import java.util.*;

public class neighbourhoodPermutation implements Neighbourhood<Configuration> {
  private final Random randomGenerator;
  private final problem packingProb;
  
  public neighbourhoodPermutation(problem packingProb) {
	  this.randomGenerator=new Random();
	  this.packingProb=packingProb;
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
		List<rectangle> this_order= derive_permutation(nowSolution);
		
		for (int i=0;i<limit;i++) {
			List<rectangle> updated_sequence=new ArrayList<>(this_order) ;
        
			sequence_transformation(updated_sequence);
		Configuration neighbourhood_conf= build_from_seq(updated_sequence);
		neighbohrs.add(neighbourhood_conf);
		}
		
		
		
return neighbohrs;
  }
  
  private List<rectangle>derive_permutation(Configuration nowSolution){
		List<rectangle> rectangle=new ArrayList<>() ;
		for(Container container:(java.util.List<Container>)nowSolution.getContainers()) {
			for (PositionedRectangle positionedRectangle:container.getPositionedRectangles()) {
				rectangle.add(positionedRectangle.getRectangle());
			}
		}
		
		return rectangle;

	  
  }
  
  private void sequence_transformation(List<rectangle> seq) {
	  if(seq.size()<2)
	  {
		  return;
	  }
	  int selector=randomGenerator.nextInt(3);
	  
	  switch(selector) {
	  case 0:
		  exchangePair(seq);
		  break;
	  
	  case 1:
		  rotateSequence(seq);
		  break;
		  
	  case 2:
		  reverseSequence(seq);
	      break;
		  
  }
  }
  public void exchangePair(List<rectangle> seq) {
	  if(seq.size()<2)
	  {
		  return;
	  }
	  int first_selector=randomGenerator.nextInt(seq.size());
	  int second_selector=randomGenerator.nextInt(seq.size());
	  
	  while (second_selector==first_selector && seq.size()>1) {
		 second_selector=randomGenerator.nextInt(seq.size());

	  }
      Collections.swap(seq, first_selector, second_selector);
  }
  public void  rotateSequence(List<rectangle> seq) {
  if(seq.size()<3)
  {
	  return;
  }
  int start=randomGenerator.nextInt(seq.size()-1);
  int size=2+ randomGenerator.nextInt(Math.min(4, seq.size()-start-1));
  int end= start+size-1;
  
  rectangle final_element=seq.get(end);
  
  for(int i=end;i>start;i--) {
	  seq.set(i, seq.get(i-1));
  }
  seq.set(start,final_element);
}private void reverseSequence(List<rectangle> seq) {
	  if(seq.size()<3)
	  {
		  return;
	  }
	  int start=randomGenerator.nextInt(seq.size()-1);
	  int end=start+1+ randomGenerator.nextInt( seq.size()-start-1);
	  
	  while(start<end) {
	      Collections.swap(seq, start, end);
          start=start+1;
          end=end-1;
	  }
}

private Configuration build_from_seq(List<rectangle> arrangement) {
	Configuration configuration= new Configuration(packingProb.getSize());
	
	for(rectangle rect:arrangement) {
		boolean arranged=false;
		
		for(Container container :configuration.getContainers()) {
			PositionedRectangle location=container.location_feasible_solution(rect.duplicate());
			if(location !=null) {
				container.addRectangle(location);
				arranged=true;
				break;
			}
		}
		
		if(!arranged) {
			Container container2=new Container(packingProb.getSize());
			PositionedRectangle locationPositionedRectangle= new PositionedRectangle(rect.duplicate(), 0, 0);
			container2.addRectangle(locationPositionedRectangle);
			configuration.addContainer(container2);
			
		}
}
	return configuration;
}

}
