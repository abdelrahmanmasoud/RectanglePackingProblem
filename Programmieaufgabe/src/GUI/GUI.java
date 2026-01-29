package GUI;
import optimization.Interfaces.*;  
import optimization.Algorithms.*;
import rectangle.*;
import rectangle.Container;
import rectangle.problem;
import GreedyStrategies.*;
import javax.swing.*;
//import javax.swing.plaf.basic.BasicArrowButton;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class GUI extends JFrame{
 private DrawingPanel packing;
 private ControlPanel controlPanel;
 private problem problem;
 private Configuration configuration;
 private List<LocalSearch.SearchStep<Configuration>> historyList;
 private int progressIndex;
 private Timer timer;
 //private int container_size=100;
 
 public GUI() {
	 setTitle("Placing Rectangles in a  Container Optimization problem");
	 setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	 setLayout(new BorderLayout());
	 
	 packing=new DrawingPanel();
	 controlPanel= new ControlPanel();
	 historyList=new ArrayList<>();
	 progressIndex=0;
	 
	 add(packing,BorderLayout.CENTER);
	 add(controlPanel,BorderLayout.EAST);
	 
	 setSize(1200,800);
	 setLocationRelativeTo(null);
	 
	 
 }
 class DrawingPanel extends JPanel{
	 private final int padding=30;
	 private final int gap_spacing=40;
	 //private final Random colorGeneratoRandom= new Random(42);
	 private final Map<Integer, Color> colors;
	 
	 public DrawingPanel() {
		 colors=new HashMap<>();
		 setBackground(new Color(245,245,245));
	 }
	 
	 protected void paintComponent(Graphics g) {
		 super.paintComponent(g);
		 Graphics2D g2d= (Graphics2D)g ;
		 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
		 
		 if(configuration==null) {
			 g2d.drawString("Generate a rectangule set",getWidth()/2 - 80,getHeight()/2);
			 return;
		 }
		 render_config(g2d);
	 }
	 
 
 private void render_config(Graphics2D g2d) {
	 java.util.Collection<Container>containers=configuration.getContainers();
	 int size=problem.getSize();
	 
	 int avalWidth=getWidth() -2 *padding;
	 int avalHeight=getHeight() -2 *padding;
	 
	 int ContainersperRow=(int)Math.ceil(Math.sqrt(containers.size()));
	 int maxBoxSize=Math.min(avalWidth-(ContainersperRow-1)*gap_spacing/ContainersperRow, avalHeight-(ContainersperRow-1)*gap_spacing/ContainersperRow);
	 
	 double scale= (double) maxBoxSize/size;
	 
	 int x=padding;
	 int y=padding;
	 int count=0;
	 
	 for(Container container:containers) {
		 displayContainer(g2d,container,x,y,scale);
		 count=count+1;
		 x=x+maxBoxSize+gap_spacing;
		 
		 if(count% ContainersperRow==0) {
			 x=padding;
			 y=y+maxBoxSize+gap_spacing;
		 }
	 }
     displayStatistics(g2d);
}
 private void displayContainer(Graphics2D g2d,Container container,int offsetX,int offsetY,double scale) {
	 int size=(int)(container.getSIze() *scale);
	 
	 g2d.setColor(Color.BLACK);
	 g2d.setStroke(new BasicStroke(2));
	 g2d.drawRect(offsetX,offsetY,size,size);
	 
	 //Random random=new Random(42);
	 
	 for(PositionedRectangle positionedRectangle:container.getPositionedRectangles()) {
		 rectangle rectangle=positionedRectangle.getRectangle();
		 int recx=offsetX +(int) (positionedRectangle.getX() *scale);
		 int recy=offsetY +(int) (positionedRectangle.getY() *scale);
		 int recW= (int) (positionedRectangle.getRectangle().getWidth() *scale);
		 int recL= (int) (positionedRectangle.getRectangle().getLength() *scale);

      Color color=positionedRectangleColor(rectangle.getId());
      g2d.setColor(color);
      g2d.fillRect(recx,recy,recW,recL);
      
      g2d.setColor(Color.BLACK);
 	 g2d.setStroke(new BasicStroke(1));
 	 g2d.drawRect(recx,recy,recW,recL);
      
     g2d.setColor(Color.WHITE);
     String idString= "R"+positionedRectangle.getRectangle().getId();
     FontMetrics fm=g2d.getFontMetrics();
     int textX= recx+(recW-fm.stringWidth(idString))/2;
     int textY= recy+(recL-fm.getAscent())/2;
     g2d.drawString(idString,textX,textY);
     
	 }
	 g2d.setColor(Color.BLACK);
	 String utilString=String.format("%.1f%%", container.spaceUtilization()*100);
	 g2d.drawString(utilString,offsetX+5,offsetY+15+size);
 }
 private Color positionedRectangleColor(int rectId) {
	 return colors.computeIfAbsent(rectId, k->{
		 Random random= new Random(rectId*31+17);
		 
		 float hue=random.nextBoolean()? 0.15f+random.nextFloat()*0.1f:0.155f+random.nextFloat()*0.15f;
		 return Color.getHSBColor(hue, 0.7f, 0.9f);
	 });
 }
 public void displayStatistics(Graphics2D g2d) {
	 int y=getHeight()-120;
	 g2d.setColor(new Color(255,255,255,230));
	 g2d.fillRect(0, y-10, getWidth(), 130);

	 g2d.setColor(Color.BLACK);
	 g2d.setStroke(new BasicStroke(2));
	 g2d.drawLine(0, y-10, getWidth(), y-10);
	 g2d.setFont(new Font("Arial",Font.BOLD,15));
	 int containerCount=configuration.getContainer_count();
	 g2d.drawString("Containers used: "+containerCount,20,y+10);
	 int totRecs=configuration.totalRecs();
	 g2d.drawString("Rectangles used: "+totRecs,20,y+35);
	 
	 double avg_utilization=AvgUtilization();
	 g2d.drawString(String.format("Average utilization :%.1f%%",avg_utilization*100),20,y+60);

	 if(historyList.size()>0 && progressIndex<historyList.size()) {
		 LocalSearch.SearchStep<Configuration> steptaken= historyList.get(progressIndex);
		 
		 g2d.drawString(String.format("iteration: %d /  %d", progressIndex+1,historyList.size()), 300, y+10);
		 g2d.drawString(String.format("Objective: %.4f", steptaken.score), 300, y+35);
		 
		 if(steptaken.better_solution) {
			 g2d.setColor(new Color(0,150,0));
			 g2d.fillOval(280, y+5, 12, 12);
		 }

	 }
	 
	 
	 
 }
 private double AvgUtilization() {
	 java.util.Collection<Container> containers=configuration.getContainers();
	 if(containers.isEmpty()) return 0.0;
	 
	 
	 double totUtilization=0.0;
	 for(Container container:containers) {
		 totUtilization=totUtilization+ container.spaceUtilization();
		 
	 }
	 return totUtilization/containers.size();
 }
// private double containerUtilization(Container container) {
//	 int totalArea=0;
//	 for(PositionedRectangle positionedRectangle:container.getPositionedRectangles()) {
//		 rectangle rectangle=positionedRectangle.getRectangle();
//		  totalArea=totalArea+ rectangle.getArea();
//	 }
//	 int ContainerArea= container_size*container_size;
//	 
//	 return ContainerArea>0? (double) totalArea/ContainerArea:0.0;
// }
 }
 
 class ControlPanel extends JPanel{
	 private JTextField countRectangles;
	 private JTextField minWidth;
	 private JTextField maxWidth;
	 private JTextField minHeight;
	 private JTextField maxHeight;
	 private JTextField ContainerSize;
     private JComboBox<String> algorithmCont;
     private JComboBox<String> neighbourhoodCont;
     private JComboBox<String> greedyCont;
     private JButton createRectangle;
     private JButton runRectangle;
     private JButton stepRectangle;
     private JButton resetRectangle;
     private JButton playRectangle;
     private JSlider speed;
     private JCheckBox awfulStartBox;
     
     
     public ControlPanel(){
    	 setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    	 setPreferredSize(new Dimension(250,0));
    	 setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    	 
    	 add(createParameter());
    	 add(Box.createVerticalStrut(15));
    	 add(createAlgorithm());
    	 add(Box.createVerticalStrut(15));
    	 add(create_Controlbutton());
    	 add(Box.createVerticalStrut(15));
         add(createAnimation());
    	 
    	 
     }
private JPanel createParameter() {
	JPanel panel =new JPanel();
	panel.setLayout(new GridLayout(6,2,8,8));
	panel.setBorder(BorderFactory.createTitledBorder("Configuration params"));
	panel.add(new JLabel("Rectangle count: "));
	countRectangles= new JTextField("20");
	panel.add(countRectangles);
	
	panel.add(new JLabel("Minimum width: "));
	minWidth= new JTextField("10");
	panel.add(minWidth);
	
	panel.add(new JLabel("Maximum width: "));
	maxWidth= new JTextField("50");
	panel.add(maxWidth);
	
	panel.add(new JLabel("Minimum Height: "));
	minHeight= new JTextField("10");
	panel.add(minHeight);
	
	panel.add(new JLabel("Maximum Height: "));
	maxHeight= new JTextField("50");
	panel.add(maxHeight);
	
	panel.add(new JLabel("Container size: "));
	ContainerSize= new JTextField("100");
	panel.add(ContainerSize);
	
	return panel;
	
}

private JPanel createAlgorithm() {
	JPanel panel =new JPanel();
	panel.setLayout(new GridLayout(5,2,5,5));
	panel.setBorder(BorderFactory.createTitledBorder("Algorithm"));
	
	panel.add(new JLabel("Algorithm: "));
	algorithmCont=new JComboBox<>(new String[] { "Local Search", "Greedy"});
	algorithmCont.addActionListener(e-> update());
	panel.add(algorithmCont);
	
	panel.add(new JLabel("Neighbourhood: "));
	neighbourhoodCont= new JComboBox<>(new String[]{ "Geometry", "Intersection", "Permutation"});
	panel.add(neighbourhoodCont);
	
	panel.add(new JLabel("Greedy: "));
	greedyCont= new JComboBox<>(new String[]{ "Largest Area First", "Largest Perimeter Fiest", });
	greedyCont.setEnabled(false);
	panel.add(greedyCont);
	
	panel.add(new JLabel("Bad start: "));
	awfulStartBox= new JCheckBox("Use Bad start",true);
	awfulStartBox.setToolTipText("Bad start solution");
	panel.add(awfulStartBox);
	
	return panel;
	
	}

private void update() {
	boolean localSearch= algorithmCont.getSelectedIndex()==0;
	neighbourhoodCont.setEnabled(localSearch);
	awfulStartBox.setEnabled(localSearch);
	greedyCont.setEnabled(!localSearch);
	
}


 private JPanel create_Controlbutton() {
	 JPanel panel =new JPanel();
	 panel.setLayout(new GridLayout(3,2,8,8));
	 
	 createRectangle=new JButton("Generate Rectangle");
	 createRectangle.addActionListener(e-> produce_rectangles());
	 panel.add(createRectangle);
	 
	 runRectangle=new JButton("Generate Algorithm");
	 runRectangle.addActionListener(e-> run_algo());
	 runRectangle.setEnabled(false);
	 panel.add(runRectangle);

	 stepRectangle=new JButton("Next");
	 stepRectangle.addActionListener(e-> next());
	 stepRectangle.setEnabled(false);
	 panel.add(stepRectangle);
	 
	 playRectangle=new JButton("Play");
	 playRectangle.addActionListener(e-> play());
	 playRectangle.setEnabled(false);
	 panel.add(playRectangle);
	 
	 resetRectangle=new JButton("Reset");
	 resetRectangle.addActionListener(e-> reset());
	 resetRectangle.setEnabled(false);
	 panel.add(resetRectangle);
	 return panel;
 }
 
 private JPanel createAnimation() {
	    JPanel panel =new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBorder(BorderFactory.createTitledBorder("Animation"));
		
		JLabel speedJLabel=new JLabel("speed: ");
		speed=new JSlider(1,10,5);
		speed.setMajorTickSpacing(3);
		speed.setPaintTicks(true);
		speed.setPaintLabels(true);
		
		panel.add(speedJLabel);
		panel.add(speed);
		return panel;
 }
 
 private void produce_rectangles() {
	 try {
		 int rectangleCountF=Integer.parseInt(countRectangles.getText());
		 int minWidthF=Integer.parseInt(minWidth.getText());
		 int maxWidthF=Integer.parseInt(maxWidth.getText());
		 int minHeightF=Integer.parseInt(minHeight.getText());
		 int maxHeightF=Integer.parseInt(maxHeight.getText());
		 int ContainerSizeF=Integer.parseInt(ContainerSize.getText());

         if(rectangleCountF<=0 || minWidthF<=0 || maxWidthF<=0 || minHeightF<=0 || maxHeightF<=0 || ContainerSizeF<=0 ) {
        	 throw new IllegalArgumentException("should be more than 0");
         }
		 problem=RectangleGenerator.produce(rectangleCountF,minWidthF,maxWidthF,minHeightF,maxHeightF,ContainerSizeF);
		 configuration=problem.greedy_start_solution();
		 historyList.clear();
		 progressIndex=0;
		 
		 runRectangle.setEnabled(true);
		 playRectangle.setEnabled(false);
		 stepRectangle.setEnabled(false);
		 resetRectangle.setEnabled(false);
		 packing.repaint();
		 
		 JOptionPane.showMessageDialog(GUI.this, String.format("Produced %d rectangles%nInitialSolution: %d boxes", countRectangles,configuration.totalRecs()),"Instance produced",JOptionPane.INFORMATION_MESSAGE);
		 
	 }
	 catch(NumberFormatException ex) {
		 JOptionPane.showMessageDialog(this,"Enter numerical parameters only","Input Error",JOptionPane.ERROR_MESSAGE);
		 
	 }
	 catch (IllegalArgumentException ex) {
		 JOptionPane.showMessageDialog(this,ex.getMessage(),"invalid Parameters",JOptionPane.ERROR_MESSAGE);

	 }

	 
 }
 
 private void run_algo() {
	 if (problem==null) {
		 return;
	 }
	 historyList.clear();
	 progressIndex=0;
	 
	 String selected_algo= (String) algorithmCont.getSelectedItem();
	 
	 if(selected_algo.startsWith("Greedy")) {
		 
		 runGreedy(selected_algo);
	 }
	 else {
		 runLocalSearch();
	 }
	 packing.repaint();
 }
 
 private void runGreedy(String algorithm) {
	 String strategy_itemString=(String)greedyCont.getSelectedItem();
	 GreedyInter<rectangle,Configuration> strategy;
	 
	 if(algorithm.contains("Area")) {
		 strategy=new LargestAreaFirstGreedy(problem);
	 }
	 else {
		 strategy=new LargestPerimeterFirstGreedy(problem);
	 }
	 GreedyAlgorithm<rectangle,Configuration> greedyAlgorithm=new GreedyAlgorithm<>();
	 LocalSearch.SearchResult<Configuration> outcome=  greedyAlgorithm.solve(problem.getRectangle(),strategy,problem);
	 
	 configuration=outcome.optimum_solution;
	 
	 JOptionPane.showMessageDialog(this,String.format("Greedy finished:%boxes %.0f%nTime: %.4fs%nFeasible: %s" ,outcome.score,outcome.searchTime,problem.feasible(configuration)), "Greedy Result",JOptionPane.INFORMATION_MESSAGE);
}
 private void runLocalSearch() {
	 String neighbourhoodContItems=(String)neighbourhoodCont.getSelectedItem();
	 Neighbourhood<Configuration>neighbourhood;
	 
	 switch(neighbourhoodContItems) {
	 case "Geometry":
		 neighbourhood=new neighbourhoodGeometry(problem.getSize());
		 break;
		 
	 case "Permutation": 
		 neighbourhood=new neighbourhoodPermutation(problem);
		 break;
	
		 default:  runIntersection_LS();
		 return;
		}
	 Configuration startConfiguration=awfulStartBox.isSelected()?awfulStart.rect_Container(problem.getRectangle(), problem.getSize()):problem.greedy_start_solution();
	 LocalSearch<Configuration> localSearch= new LocalSearch<>(100, 30);
	 localSearch.setStep(step->historyList.add(step));
	 LocalSearch.SearchResult<Configuration>output=localSearch.search_better_solution(startConfiguration,problem, neighbourhood);
	 if(!historyList.isEmpty()) {
		 progressIndex=0;
		 configuration=historyList.get(0).solution;
		 playRectangle.setEnabled(true);
		 stepRectangle.setEnabled(true);
		 resetRectangle.setEnabled(true);
	 }
	 packing.repaint();

	 //configuration=output.optimum_solution;
	 JOptionPane.showMessageDialog(this,String.format("Local Search finished:%nStart %.0f boxes%nEnd   %.0f boxes%n" +"Improvement: %.1f%%%nTime %.4fs%nFeasible: %s",problem.eval_objective(startConfiguration),output.score,problem.eval_objective(startConfiguration)-output.score/problem.eval_objective(startConfiguration)*100,output.searchTime,problem.feasible(output.optimum_solution)), "Local Search Result",JOptionPane.INFORMATION_MESSAGE);
 
	 }
 private void runIntersection_LS() {
	 Configuration startConfiguration=awfulStartBox.isSelected()?awfulStart.rect_Container(problem.getRectangle(), problem.getSize()):problem.greedy_start_solution();
NeighbourhoodIntersection neighbourhoodIntersection=new NeighbourhoodIntersection(problem.getSize(),problem);
IntersectionProblem relaxedIntersectionProblem= new IntersectionProblem(problem, neighbourhoodIntersection, 100);
LocalSearch<Configuration> localSearch= new LocalSearch<>(50, 30);
Configuration thisConfiguration=startConfiguration;
long time=System.nanoTime();

while(neighbourhoodIntersection.getIntersectionPercent()>0) {
	 LocalSearch.SearchResult<Configuration>output=localSearch.search_better_solution(startConfiguration,relaxedIntersectionProblem, neighbourhoodIntersection);
	 thisConfiguration=output.optimum_solution;
	 neighbourhoodIntersection.reduce_tolerance();
}

thisConfiguration=neighbourhoodIntersection.makeFeasible(thisConfiguration);
long Finishtime=System.nanoTime();
double tot_time=(Finishtime-time)/1_000_000_000.00;

configuration=thisConfiguration;
packing.repaint();

JOptionPane.showMessageDialog(this,String.format("Intersection Local Search finished:%nStart: %.0f boxes%nEnd:   %.0f boxes%n" +"Improvement: %.1f%%%nTime %.4fs%nFeasible: %s",problem.eval_objective(startConfiguration),problem.eval_objective(thisConfiguration),problem.eval_objective(startConfiguration)-problem.eval_objective(thisConfiguration)/problem.eval_objective(startConfiguration)*100,tot_time,problem.feasible(thisConfiguration)), "Intersection Local Search Result",JOptionPane.INFORMATION_MESSAGE);


 }
 
 
 private void next() {
	 if(progressIndex<historyList.size()-1) {
		 progressIndex=progressIndex+1;
		 configuration=historyList.get(progressIndex).solution;
		 packing.repaint();
		 
		 if(progressIndex>=historyList.size()-1) {
			 stepRectangle.setEnabled(false);

		 }
	 }
	 
 }
 private void reset() {
	 if(!historyList.isEmpty()) {
		 progressIndex=0;
		 configuration=historyList.get(0).solution;
		 stepRectangle.setEnabled(true);
		 packing.repaint();
	 }
 }
 
 private void play() {
	 if(timer!=null && timer.isRunning()) {
		 timer.stop();
		 playRectangle.setText("play Animation");
		 return;
	 }
	 playRectangle.setText("pause");
	 int delay=1100 - speed.getValue()*100;
	 timer=new Timer(delay,e ->{
		 if(progressIndex <historyList.size()-1) {
			 next();
		 }else {
			 ((Timer)e.getSource()).stop();
	 playRectangle.setText("play Animation");
	 
		 }
	 });
	 timer.start();

 }
 }
 public static void main(String[] args) {
	 SwingUtilities.invokeLater(()->{
		 GUI gui= new GUI();
		 gui.setVisible(true);
	 });
 }
}
 


 