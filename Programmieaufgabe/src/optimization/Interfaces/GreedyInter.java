package optimization.Interfaces;

import java.util.List;

public interface GreedyInter <E,S extends solution> {
	List <E> sorted_elements(List<E> elements);
	
	S greedy_solution(List<E> sorted_elements);

}
