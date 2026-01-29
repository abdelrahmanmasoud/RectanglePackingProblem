package rectangle;
import optimization.Interfaces.*; 

import java.util.concurrent.CopyOnWriteArrayList;
import java.security.AllPermission;
import java.util.*;

public class Configuration implements solution{
  public final List<Container> containers;
  public final int size;
  
  public Configuration(int size) {
	  this.containers=new LinkedList<>();
	  this.size=size;
  }
  
  public Collection<Container> getContainers(){
	  return new LinkedList<>(containers);
  }
  
  public int size() {
	  return size;
  }
  public void addContainer(Container container) {
	  containers.add(container);
  }
  public void removeContainer(Container container) {
	  containers.remove(container);
  }
  public void purge_empty_containers() {
	  for (int i=0;i<containers.size();i++){
		  if (containers.get(i).count()==0) {
			  containers.remove(i);
		  }
	  }
  }
  
  public int getContainer_count() {
	  return containers.size();
  }
  
  public int totalRecs() {
	  int count=0;
	  for (Container cont:containers) {
		  count=count+cont.count();
	  }
	  return count;
  }
  public Configuration duplicate() {
	  Configuration duplicate=new Configuration(size);
	  for (Container container :containers) {
		  duplicate.addContainer(container.duplicate());
	  }
	  return duplicate;
	  
	  
  }
  public List<PositionedRectangle> getAllPositionedRectangles() {
	  List<PositionedRectangle> all=new ArrayList<>();;
	  for (Container container :containers) {
		  all.addAll(container.getPositionedRectangles());
	  }
	  return all;
	  
	  
  }
  public String toString() {
	  return "Configuration= "+getContainer_count()+"Containers, "+totalRecs()+" rectangles";
  }
}
