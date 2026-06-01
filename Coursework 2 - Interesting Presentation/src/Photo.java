//Imports
import java.util.HashSet;

class Photo {
    int id;
    boolean isHorizontal;
    HashSet<Integer> tags;

    public Photo(int id, boolean isHorizontal, HashSet<Integer> tags){
        this.id = id;
        this.isHorizontal = isHorizontal;
        this.tags = tags;
    }

    //Getters
    public int getId(){return id;}
    public HashSet<Integer> getTags(){return tags;}

}