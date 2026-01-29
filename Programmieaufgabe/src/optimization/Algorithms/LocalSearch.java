package optimization.Algorithms;

import optimization.Interfaces.*;

import java.util.List;
import java.util.function.Consumer;

public class LocalSearch <S extends solution>{
	private int maximum_iterations;
	private int maximum_neighbours;
	private boolean progress;
	private Consumer<SearchStep<S>> stepConsumer;
	
	public LocalSearch(int maximum_iterations,int maximum_neighbours) {
		this.maximum_iterations= maximum_iterations;
		this.maximum_neighbours=maximum_neighbours;
		this.progress=false;
		this.stepConsumer=null;
	}
	
	public void progress(boolean progress) {
		this.progress=progress;
	}
	public void setStep(Consumer<SearchStep<S>> step) {
		this.stepConsumer=step;
	}
	
	public SearchResult<S> search_better_solution(S startSolution,problem<S> problem,Neighbourhood<S> neighbourhood){
		
		long beginning_time= System.nanoTime();
		S this_solution=(S)startSolution.duplicate();
		double this_score=problem.eval_objective(this_solution);
		
		S optimum_solution=(S)this_solution.duplicate();
		double optimum_score=this_score;
		double first_score=this_score;
		
		int uptill_iterations=0;
		boolean found_better_solution=true;
		int stepsIgnored=0;
		
		if(progress) {
			System.out.printf("Local Search starting");
			System.out.printf("Initial objective: %.2f%n",first_score);
			System.out.printf("Maximum iterations: %d%n",maximum_iterations);
			System.out.printf("Maximum neighbours for an iteration: %d%n",maximum_neighbours);

			
		}
		
		//System.out.printf(" Local Search: initial objective= %.2f%n", this_score);
		while(uptill_iterations<maximum_iterations && found_better_solution) {
			found_better_solution=false;
			
			List <S>candidates=neighbourhood.produce_neighbours(this_solution, maximum_neighbours);
		   
			if(progress & uptill_iterations<5) {
				System.out.printf("Iteration %d: Produced %d neighbours %n", uptill_iterations,candidates.size());
			}
		S optimalNeighbourS=null;
		double optimalNeighbourGoal=Double.POSITIVE_INFINITY;
		int counter=0;
		
		for(S neighbour:candidates) {
			if(problem.feasible(neighbour)) {
				counter=counter+1;
				double goal=problem.eval_objective(neighbour);
				if(goal<optimalNeighbourGoal) {
					optimalNeighbourS=neighbour;
					optimalNeighbourGoal=goal;
				}
			}
			
		}
		if(progress & uptill_iterations<5) {
			System.out.printf(" -> %d/%d neighbors are feasible%n",counter,candidates.size()); 
			if(optimalNeighbourS!=null) {
				System.out.printf(" -> Optimal neighbor: %.2f (current: %.2f)%n",optimalNeighbourGoal,this_score); 

			}
		}
		if(optimalNeighbourS!= null && optimalNeighbourGoal< this_score) {
			this_solution=optimalNeighbourS;
			this_score=optimalNeighbourGoal;
			found_better_solution=true;
			
			if(this_score<optimum_score) {
			optimum_solution=(S)this_solution.duplicate();
			 optimum_score=this_score;
			 stepsIgnored=0;
			 
			 if (progress) {
				    Double progressDouble=(first_score-optimum_score/first_score)*100;
					System.out.printf(" Iteration %d New Optimum=%.2f (%.1f%% improvement)%n",uptill_iterations,optimum_score,progressDouble);
			 }
			
		}
		else {
			stepsIgnored=stepsIgnored+1;
		}
		if( stepConsumer!=null && stepsIgnored<5) {
			SearchStep<S> step=new SearchStep<>(uptill_iterations,(S) this_solution.duplicate(),this_score,candidates.size(),true);
			stepConsumer.accept(step);
					
			try {
				Thread.sleep(100);
			}
			catch(InterruptedException e){
				Thread.currentThread().interrupt();
			}
		}
		}else {
			if(progress & uptill_iterations%20 ==0 && uptill_iterations>0 ) {
				System.out.printf(" Iteration %d No imporvement= (current: %.2f,optimum: %.2f)%n",uptill_iterations,this_score,optimum_score);

			}
		}
		uptill_iterations=uptill_iterations+1;
	}
		long finish_time= System.nanoTime();
		double total_Time= (finish_time-beginning_time)/1_000_000_000.0;
		
		if(progress) {
			System.out.printf("%n=== Local Search is Done ====%n");
			System.out.printf("Total iterations: %d%n",uptill_iterations);
			System.out.printf("First Objective: %d%n",first_score);
			System.out.printf("Last Objective: %.2f%n",optimum_score);
		    Double progressDouble=(first_score-optimum_score/first_score)*100;
			System.out.printf("Progress: %.2f%%%n",progress);
			System.out.printf("Feasible: %s%n",problem.feasible(optimum_solution));
             
			if(optimum_score>=first_score) {
				System.out.printf("No progress achieved=%n");

			}
			
			System.out.printf("============================================%n%n");


		}
		
		return new SearchResult<>(optimum_solution,optimum_score,uptill_iterations,total_Time);
	
	}
   public static class SearchResult<S extends solution>{
	   public final S optimum_solution;
	   public final double score;
	   public final int iterations;
	   public final double searchTime;
   
   
   public SearchResult(S optimum_solution,double score,int iterations,double searchTime) {
	   this.optimum_solution=optimum_solution;
	   this.score=score;
	   this.iterations=iterations;
	   this.searchTime=searchTime;
	   
   }
   
   public String toString() {
	   return String.format("Search completed in %.3f seconds (%d iterations) %n" +
			   "Optimum solution: %.4f ",searchTime,iterations,score);
   }
   }
   public static class SearchStep <S extends solution>{
	   public final int iteration;
	   public final S solution;
	   public final double score;
	   public final int candidatesExplored;
	   public final boolean better_solution;
	   
	   public SearchStep(int iteration,S solution,double score,int candidatesExplored,boolean better_solution) {
		   this.iteration=iteration;
		   this.solution=solution;
		   this.score=score;
		   this.candidatesExplored=candidatesExplored;
		   this.better_solution=better_solution;
				   
	   }
	   
   }
	}

