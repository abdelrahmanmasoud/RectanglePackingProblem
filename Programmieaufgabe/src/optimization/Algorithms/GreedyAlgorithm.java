package optimization.Algorithms;
import optimization.Algorithms.LocalSearch.SearchResult;
import optimization.Interfaces.*;
import java.util.List;

public class GreedyAlgorithm <E,S extends solution>{
	private boolean progress;
	
public GreedyAlgorithm() {
	this.progress=false;
}

public void progress(boolean progress) {
	this.progress=progress;
}

public LocalSearch.SearchResult<S> solve(
		List <E> elements,
		GreedyInter<E, S> algorithm,
		problem <S> problem){
	long beginning_time=System.nanoTime();
	
	List<E> arranged_Elements= algorithm.sorted_elements(elements);
	
	if (progress) {
		System.out.println("Elements are arranged by the algorithm");
	}
	
	S greedy_solution= algorithm.greedy_solution(arranged_Elements);
	double goal= problem.eval_objective(greedy_solution);
	
	long finish_time= System.nanoTime();
	double total_Time= (finish_time-beginning_time)/1_000_000_000.0;
	
	if(progress) {
		System.out.printf("Greedy solution: objective=%.4f,time=%.4fs%n", goal,total_Time);
	}
	
	return new SearchResult<>(greedy_solution,goal,1,total_Time);
}
}
