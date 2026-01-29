package rectangle;
import java.util.*;
public class RectangleGenerator {
 
	public static problem produce(
			int countRectangles,
			int minWidth,
			int maxWidth,
			int minHeight,
			int maxHeight,
			int ContainerSize) {
		
		Random randomGenerator =new Random();
		List<rectangle> rectangles_collection= new ArrayList<>();
		
		for (int i=0;i<countRectangles;i++) {
			int rec_width=minWidth + randomGenerator.nextInt(maxWidth-minWidth+1);
			int rec_height=minHeight + randomGenerator.nextInt(maxHeight-minHeight+1);
			rectangles_collection.add(new rectangle(i,rec_width,rec_height));
		}
		return new problem(rectangles_collection,ContainerSize);
	}
	public static problem seed_produce(int countRectangles,int minWidth,int maxWidth,int minHeight,int maxHeight,int ContainerSize,long seed){
			Random randomGenerator =new Random(seed);
			List<rectangle> rectangles_collection= new ArrayList<>();
			for (int i=0;i<countRectangles;i++) {
				int rec_width=minWidth + randomGenerator.nextInt(maxWidth-minWidth+1);
				int rec_height=minHeight + randomGenerator.nextInt(maxHeight-minHeight+1);
				rectangles_collection.add(new rectangle(i,rec_width,rec_height));
			}
			return new problem(rectangles_collection,ContainerSize);

		}
	}

