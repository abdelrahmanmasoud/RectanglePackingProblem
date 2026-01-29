package rectangle;
import optimization.Interfaces.*;
import java.util.List;


public class IntersectionProblem implements optimization.Interfaces.problem<Configuration> {
	private final optimization.Interfaces.problem<Configuration> problem;
	private final NeighbourhoodIntersection neighbourhoodIntersection;
	private final double penalty_val;
	public IntersectionProblem(optimization.Interfaces.problem<Configuration> problem,NeighbourhoodIntersection neighbourhoodIntersection,double penalty_val) {
		this.penalty_val=penalty_val;
		this.problem=problem;
		this.neighbourhoodIntersection=neighbourhoodIntersection;
	}
	
	public double eval_objective(Configuration configuration) {
         double prob=problem.eval_objective(configuration);
         double penalty= total_intersection_penalty(configuration);
		return prob+penalty_val*penalty;
	}
	public boolean feasible(Configuration configuration) {
		return true;
	}
	private double total_intersection_penalty(Configuration configuration) {
		double sum=0.0;
		
		for(Container container:configuration.getContainers()) {
			List <PositionedRectangle> positionedRectangles=container.getPositionedRectangles();
			
			int size=positionedRectangles.size();
			
			for(int i=0;i<size;i++) {
				PositionedRectangle rectangle=positionedRectangles.get(i);
				for(int j=i+1;j<size;j++) {
					PositionedRectangle rectangle2=positionedRectangles.get(j);
					double intersect=rectangle.compute_ratio_of_intersection(rectangle2);
					double percent=neighbourhoodIntersection.getIntersectionPercent();
					if(intersect>percent) {
						sum=sum+(intersect-percent);
					}
				}
			}
		}
		return sum;
	}
}
