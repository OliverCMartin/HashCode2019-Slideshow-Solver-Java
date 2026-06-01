//Imports
import java.util.ArrayList;
import java.util.HashSet;

public class Slide {
    ArrayList<Integer> photoIds;
    HashSet<Integer> tags;

    public Slide(ArrayList<Integer> photoIds, HashSet<Integer> tags) {
        this.photoIds = photoIds;
        this.tags = tags;
    }

}
