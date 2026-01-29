package optimization.Interfaces;

public interface problem < S extends solution> {
	
	//S starting_by_bad_solution();
	
	double eval_objective(S solution);
	
	boolean feasible (S solution);
	
	default boolean improve (S s1,S s2) {
		return eval_objective(s1) < eval_objective(s2);
	}

}
