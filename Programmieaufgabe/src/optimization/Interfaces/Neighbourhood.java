package optimization.Interfaces;

import java.util.List;

public interface Neighbourhood < S extends solution> {
	
	List <S> produce_neighbours (S current,Integer max_neighbours);

}
