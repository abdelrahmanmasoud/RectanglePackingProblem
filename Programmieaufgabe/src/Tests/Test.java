package Tests;
import optimization.Interfaces.*;  
import optimization.Algorithms.*;
import optimization.Algorithms.LocalSearch.SearchResult;
import rectangle.*;
import rectangle.problem;
import GreedyStrategies.*;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.*;


public class Test {
	static class TestConfig{
		int countInstances;
		int countRectangles;
		int ContainerSize;
		int minWidth;
		int maxWidth;
		int minHeight;
		int maxHeight;
		
		
		public TestConfig(int countInstances,int countRectangles,int ContainerSize,int minWidth,int maxWidth,int minHeight,int maxHeight) {
			this.countInstances=countInstances;
			this.countRectangles=countRectangles;
			this.ContainerSize=ContainerSize;
			this.minWidth=minWidth;
			this.maxWidth=maxWidth;
			this.minHeight=minHeight;
			this.maxHeight=maxHeight;
		}
		public String toString() {
			return String.format("Config: %d rectangles,Container: %d,width: [%d,%d],height: [%d,%d] ",countRectangles,ContainerSize,minWidth,maxWidth,minHeight,maxHeight);
		}
	}
	static class AlgoResult{
		String name;
		double goal;
		double duration;
		boolean feasible;
		
		public AlgoResult(String name,double goal,double duration,boolean feasible) {
			this.name=name;
			this.goal=goal;
			this.duration=duration;
			this.feasible=feasible;
		}
	}
	public static void executeDemonstration() {
		System.out.println("The Demonstration is running...\n");
		List<TestConfig> overallTests= Arrays.asList(new TestConfig(5,10,100,10,30,10,30),new TestConfig(5,20,100,10,40,10,40),new TestConfig(3,50,150,10,50,10,50));

		runTests(overallTests,"Demonstration_results.csv");
	}
	public static void executeFullTests() {
		System.out.println("The full tests are running...\n");
		List<TestConfig> fullTests= Arrays.asList(new TestConfig(20,50,150,10,50,10,50),new TestConfig(20,100,200,10,60,10,60),new TestConfig(15,200,250,15,70,15,70),new TestConfig(10,500,300,20,80,20,80),new TestConfig(5,1000,400,20,100,20,100));

		runTests(fullTests,"Full_tests_results.csv");
	}
	private static void runTests(List<TestConfig> test_configurations, String csvname) {
		List<String []> csvList=new ArrayList<>();
		
		csvList.add(new String[] {
				"Test Configuration","Instance","Algorithm","Neighbourhood","Objective","Time","Feasible","Container","Rectangle"});
		PrintWriter overvieWriter;
		try{
			overvieWriter=new PrintWriter(new FileWriter("Test Overview"));
		}
	catch(IOException err) {
		overvieWriter=new PrintWriter(System.out);
	}
		System.out.println("Results: "+ LocalDateTime.now());
		System.out.println("=".repeat(70));
		
		
		int testconfig_counter=0;
       for(TestConfig config:test_configurations) {
    	   testconfig_counter=testconfig_counter+1;
   		System.out.printf("===Test Configuration %d %d ===%n",testconfig_counter,test_configurations.size());
   		System.out.println(config);
   		System.out.println();
   		
   		Map<String,List<Double>> goals_Algorithm=new HashMap<>(); 
   		Map<String,List<Double>> time_Algorithm=new HashMap<>(); 
   		
   		for(int i=0;i<config.countInstances;i++) {
   			problem problem=RectangleGenerator.produce(config.countRectangles, config.minWidth, config.maxWidth, config.minHeight, config.maxHeight,config.ContainerSize);
   			
   	   		System.out.printf("   Instance %d %d: ",i+1,config.countInstances);
   	   		
   	   		List<AlgoResult> outcomes= executeAlgos(problem);
   	   		
   	   		for(AlgoResult outcome:outcomes) {
   	   		goals_Algorithm.computeIfAbsent(outcome.name, k-> new ArrayList<>()).add(outcome.goal);
   	   		time_Algorithm.computeIfAbsent(outcome.name, k-> new ArrayList<>()).add(outcome.duration);
   	   		
   	   		csvList.add(new String[] {
   	   				config.toString(),
   	   				String.valueOf(i+1),
   	   			outcome.name,
   	   				"-",
   	   				String.format("%.4f", outcome.goal),
   	   			String.format("%.4f", outcome.duration),
   	   		String.valueOf(outcome.feasible)});
   	   			
   	   		}
   	   		System.out.println("Done");
   		}

   		System.out.println("\n---Performance Statistics----");
   		overvieWriter.println("Summary");
   		for(String Algoname: goals_Algorithm.keySet()) {
   			display_statistics(Algoname, goals_Algorithm.get(Algoname), time_Algorithm.get(Algoname));
   		}
   		System.out.println();
       }
       overvieWriter.close();
       writeCsv(csvname,csvList);
       System.out.println( "\n"+"=".repeat(70));
		
		System.out.println("Results saved to: "+ csvname+ "and test_overview.txt");
	   		System.out.printf("Results saved to: %s%n%n",csvname);
	   		System.out.println("=".repeat(70));
	}


   		private static List<AlgoResult>	executeAlgos(problem problem){
   			List<AlgoResult> outcomes= new ArrayList<>();
   			outcomes.add(executeGreedy(problem,new LargestAreaFirstGreedy(problem),"Greedy Area"));
   			outcomes.add(executeGreedy(problem,new LargestPerimeterFirstGreedy(problem),"Greedy Perimeter"));
   			outcomes.add(executeLocalSearch(problem,new neighbourhoodGeometry(problem.getSize()),"Local Search Geometry"));
   			outcomes.add(executeLocalSearch(problem,new neighbourhoodPermutation(problem),"Local Search Permutation"));
   			outcomes.add(executeLocalSearch_Intersection(problem,"Local Search Intersection"));

   			return outcomes;
   		}
   		private static AlgoResult executeGreedy(problem problem,GreedyInter<rectangle, Configuration> GreedyInter,String name) {
   			GreedyAlgorithm<rectangle, Configuration> greedyAlgorithm= new GreedyAlgorithm<>();
   			LocalSearch.SearchResult<Configuration> outcome=greedyAlgorithm.solve(problem.getRectangle(), GreedyInter, problem);
   			return new AlgoResult(name,outcome.score,outcome.searchTime,problem.feasible(outcome.optimum_solution));
   		}
   		private static AlgoResult executeLocalSearch(problem problem, Neighbourhood<Configuration>neighbourhood,String name) {
   			Configuration start=awfulStart.rect_Container(problem.getRectangle(), problem.getSize());
   			LocalSearch<Configuration> localSearch= new LocalSearch<>(1000,30);
   			LocalSearch.SearchResult<Configuration> outcome=localSearch.search_better_solution(start, problem,neighbourhood);
   			return new AlgoResult(name,outcome.score,outcome.searchTime,problem.feasible(outcome.optimum_solution));

   		}
   		private static AlgoResult executeLocalSearch_Intersection(problem problem,String name) {
   			//Configuration start=awfulStart.intersectionbegin(problem.getRectangle(), problem.getSize());
   			Configuration start=awfulStart.rect_Container(problem.getRectangle(), problem.getSize());

   			NeighbourhoodIntersection neighbourhood= new NeighbourhoodIntersection(problem.getSize(),problem);
   			LocalSearch<Configuration> localSearch= new LocalSearch<>(500,30);
            
   			Configuration this_Configuration=start;
   			//double optimum_goal=Double.POSITIVE_INFINITY;
   			long beginning_time=System.nanoTime();
   			
   			while(neighbourhood.getIntersectionPercent()>0) {
   				//optimization.Interfaces.problem<Configuration> penaltyProblem=new optimization.Interfaces.problem<Configuration> () {
   					IntersectionProblem relaxedProblem = new IntersectionProblem(problem, neighbourhood, 100.0);
   	   	   			LocalSearch.SearchResult<Configuration> outcome=localSearch.search_better_solution(this_Configuration, relaxedProblem,neighbourhood);
   	    	   		this_Configuration=outcome.optimum_solution;
   	    	   		neighbourhood.reduce_tolerance();

//   					Intersectionpenalty penalty= new Intersection_penalty()
//   				@Override
//   					public double eval_objective(Configuration configuration) {
//   						//return neighbourhood.Intersection_penalty(configuration);
//   						return relaxedProblem.eval_objective(configuration);
//   					}
//   					public boolean feasible(Configuration solution) {
//   						return true;
//   					}
   				}
   	   		//optimum_goal=outcome.score;
   			
   			this_Configuration=neighbourhood.makeFeasible(this_Configuration);
   			long finish_time= System.nanoTime();
   			double total_Time= (finish_time-beginning_time)/1_000_000_000.0;
   			
   			double final_goal=problem.eval_objective(this_Configuration);
   			
   			return new AlgoResult(name,final_goal,total_Time,problem.feasible(this_Configuration));
   		}
   		

   		
//	public static void execute_tests(List<TestConfig> test_configurations) {
//		System.out.println("The test enviroment is beginning...\n");
//		for (int i=0;i<test_configurations.size();i++) {
//			TestConfig test_Config=test_configurations.get(i);
//			System.out.println("==== Test Configuration "+ (i+1)+ " ===");
//			System.out.println(test_Config);
//			
//			execute_test_config(test_Config);
//			System.out.println();
//			
//		}
//	}
//	private static void execute_test_config(TestConfig test_Config) {
//		List<Double> Largest_Area_greedy=new ArrayList<>();
//		List<Double> Largest_Prem_greedy=new ArrayList<>();
//		List<Double> Local_search=new ArrayList<>();
//
//		List<Double> Largest_Area_greedy_times=new ArrayList<>();
//		List<Double> Largest_Prem_greedy_times=new ArrayList<>();
//		List<Double> Local_search_times=new ArrayList<>();
//		
//		for (int i=0; i<test_Config.countInstances;i++) {
//			problem problem= RectangleGenerator.produce(test_Config.countRectangles, test_Config.minWidth, test_Config.maxWidth, test_Config.minHeight, test_Config.maxHeight,test_Config.ContainerSize);
//			
//			GreedyAlgorithm<rectangle, Configuration> greedyArea=new GreedyAlgorithm<>();
//			LocalSearch.SearchResult<Configuration> outcomeArea=greedyArea.solve(problem.getRectangle(), new LargestAreaFirstGreedy(problem), problem);
//			Largest_Area_greedy.add(outcomeArea.score);
//			Largest_Area_greedy_times.add(outcomeArea.searchTime);
//			
//			GreedyAlgorithm<rectangle, Configuration> greedyPrem=new GreedyAlgorithm<>();
//			LocalSearch.SearchResult<Configuration> outcomePrem=greedyPrem.solve(problem.getRectangle(), new LargestPerimeterFirstGreedy(problem), problem);
//			Largest_Prem_greedy.add(outcomePrem.score);
//			Largest_Prem_greedy_times.add(outcomePrem.searchTime);
//			
//			LocalSearch<Configuration> localSearch=new LocalSearch<>(1000,30);
//			LocalSearch.SearchResult<Configuration> outcome_Local_search=localSearch.search_better_solution(problem,  neighbourhood(test_Config.ContainerSize));
//			Local_search.add(outcome_Local_search.score);
//			Local_search_times.add(outcome_Local_search.searchTime);
//		}
//			display_statistics("Largest_Area_greedy",Largest_Area_greedy,Largest_Area_greedy_times);
//			display_statistics("Largest_Prem_greedy",Largest_Prem_greedy,Largest_Prem_greedy_times);
//			display_statistics("Local_search",Local_search,Local_search_times);	
//		}
	private static void display_statistics(String name,List<Double>goals,List<Double>times)	{
		double avg_goal=goals.stream().mapToDouble(d->d).average().orElse(0.0);
		double avg_time=times.stream().mapToDouble(d->d).average().orElse(0.0);
		double min_goal=goals.stream().mapToDouble(d->d).min().orElse(0.0);
		double max_goal=goals.stream().mapToDouble(d->d).max().orElse(0.0);
		
		System.out.printf("%s:Avg Obj=%.2f (min=%.2f ,max=%.2f), Avg Time=%.4fs\n",name,avg_goal,min_goal,max_goal,avg_time);
		

	}
	private static void writeCsv(String name,List<String[]>lists) {
		try(PrintWriter pr_Writer=new PrintWriter(new FileWriter(name))){
				for (String[] list:lists) {
					pr_Writer.println(String.join(",",list));
					
				}
		}
		catch(IOException err) {
			System.err.println("Error: "+err.getMessage());
		}
	}
	
	
	public static void main(String[] args) {
		//List<TestConfig> overallTests= Arrays.asList(new TestConfig(5,10,100,10,30,10,30),new TestConfig(5,20,100,10,40,10,40));
		//List<TestConfig> fullTests= Arrays.asList(new TestConfig(20,50,150,10,50,10,50),new TestConfig(20,100,200,10,60,10,60),new TestConfig(10,200,250,15,70,15,70));
		DateTimeFormatter data_TimeFormatter=  DateTimeFormatter.ISO_LOCAL_DATE_TIME;
		System.out.println("Test started: "+ data_TimeFormatter.format(LocalDateTime.now()));
		System.out.println("=".repeat(70)+ "\n");
		
		if(args.length>0 && args[0].equals("--full")) {
			executeFullTests();
		}
		else {
			executeDemonstration();
		}
		System.out.println("=".repeat(70));
		System.out.println("Test completed: "+ data_TimeFormatter.format(LocalDateTime.now()));

	}
	

}
