package rectangle;


public class rectangle {
    private final int id;
    private final int width;
    private final int length;
    private boolean rotated;
    
    public rectangle(int id,int width,int length) {
    	this.id=id;
    	this.width=width;
    	this.length=length;
    	this.rotated=false;
    }
    
    public int getId() {
    	return id;
    }
    public int getWidth() {
    	if (rotated==true)
    	{
    		return length;
    	}
    	else {
			return width;
		}
    }
    public int getLength() {
    	if (rotated==true)
    	{
    		return width;
    	}
    	else {
			return length;
		}
    }
    public int getArea() {
    	return width*length;
    }
    public boolean rotated() {
    	return rotated;
    }
    
    public void rotate() {
    	this.rotated=!this.rotated;
    }
    
    public void setRotated(boolean rotated) {
    	this.rotated=rotated;
    }
    public rectangle duplicate() {
    	rectangle duplicate= new rectangle(id, width, length);
    	duplicate.rotated=this.rotated;
    	return duplicate;
    }
    
    public String toString() {
    	return String.format("R%d[%dx%d%s]", id,getWidth(),getLength(), rotated ? ",rot":"");
    }
    public boolean equals(Object rect) {
    	if(this==rect) return true;
    	if(! (rect instanceof rectangle)) return false;
    	rectangle rect2=(rectangle) rect;
    	return this.id==rect2.id;
    	
    }
    public int inthash() {
    	return Integer.hashCode(id);
    }
}
