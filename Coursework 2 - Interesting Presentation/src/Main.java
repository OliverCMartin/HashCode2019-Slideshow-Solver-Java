//Imports
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    public static int calculateInterest(Slide s1, Slide s2){
        HashSet<Integer> tagsA = s1.tags;
        HashSet<Integer> tagsB = s2.tags;

        int common = 0;

        HashSet<Integer> smaller = tagsA.size() < tagsB.size() ? tagsA : tagsB;
        HashSet<Integer> larger = tagsA.size() < tagsB.size() ? tagsB : tagsA;

        for (int tag : smaller) {
            if (larger.contains(tag)) {
                common++;
            }
        }

        int onlyA = tagsA.size() - common;
        int onlyB = tagsB.size() - common;

        return Math.min(common, Math.min(onlyA, onlyB));
    }

    public static int calculateTotalInterest(ArrayList<Slide> slides){
        int totalScore = 0;

        for (int i = 0; i < slides.size()-1; i++){
            Slide current = slides.get(i);
            Slide next = slides.get(i+1);

            totalScore += calculateInterest(current, next);
        }
        return totalScore;

    }

    public static ArrayList<Slide> presentationBuilder(ArrayList<Slide> slides){
        ArrayList<Slide> orderedSlides = new ArrayList<>();
        boolean[] used = new boolean[slides.size()];



        slides.sort(Comparator.comparingInt(s -> s.tags.size()));

        Slide current = slides.getFirst();
        orderedSlides.add(current);
        used[0] = true;

        int greedyWindow = 10000;

        for (int count = 1; count < slides.size(); count++) {
            int bestIndex = -1;
            int bestScore = -1;

            // Previous Solution (int i = count; i < Math.min(count + 100, slides.size()); i++)
            for (int i = count; i < Math.min(count + greedyWindow, slides.size()); i++) {

                if (used[i]) continue;

                int score = calculateInterest(current, slides.get(i));

                if (score > bestScore) {
                    bestScore = score;
                    bestIndex = i;
                }
            }

            //Previous solution REMOVE IF
            if (bestIndex == -1) {

                for (int i = 0; i < slides.size(); i++) {
                    if (!used[i]) {
                        bestIndex = i;
                        break;
                    }
                }
            }

            Slide nextSlide = slides.get(bestIndex);
            orderedSlides.add(nextSlide);
            used[bestIndex] = true;
            current = nextSlide;

            if (count % 1000 == 0) {
                double percent = (100.0 * count) / slides.size();
                System.out.printf("Percentage left: %.2f%% (%d/%d)%n", percent, count, slides.size());
            }

        }

        return orderedSlides;

    }

    public static int solver(String filename){

        HashMap<String, Integer> tagToId = new HashMap<>();
        int nextTagId = 0;

        ArrayList<Photo> horizontalPhotos = new ArrayList<>();
        ArrayList<Photo> verticalPhotos = new ArrayList<>();
        ArrayList<Slide> slides = new ArrayList<>();

        try {
            BufferedReader br = new BufferedReader(new FileReader(filename));

            int numberOfPhotos = Integer.parseInt(br.readLine());

            for (int i = 0; i < numberOfPhotos; i++){

                String line = br.readLine();
                String[] parts = line.split(" ");

                int numberOfTags = Integer.parseInt(parts[1]);
                HashSet<Integer> tagSet = new HashSet<>(numberOfTags);

                for (int j = 0; j < numberOfTags; j++) {

                    String tag = parts[2 + j];

                    if (!tagToId.containsKey(tag)){
                        tagToId.put(tag, nextTagId++);
                    }

                    tagSet.add(tagToId.get(tag));
                }

                boolean isHorizontal = parts[0].equals("H");

                Photo photo = new Photo(i, isHorizontal, tagSet);

                if (isHorizontal){
                    horizontalPhotos.add(photo);
                } else {
                    verticalPhotos.add(photo);
                }
            }

            br.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // converting horizontal photos
        for (Photo photo : horizontalPhotos) {

            ArrayList<Integer> ids = new ArrayList<>();
            ids.add(photo.getId());

            HashSet<Integer> tags = new HashSet<>(photo.getTags());

            slides.add(new Slide(ids, tags));
        }

        //vertical image paring
        verticalPhotos.sort(Comparator.comparingInt(p -> p.getTags().size()));

        int left = 0;
        int right = verticalPhotos.size() - 1;

        while (left < right){

            Photo p1 = verticalPhotos.get(left);
            Photo p2 = verticalPhotos.get(right);

            ArrayList<Integer> ids = new ArrayList<>();
            ids.add(p1.getId());
            ids.add(p2.getId());

            HashSet<Integer> combinedTags = new HashSet<>(p1.getTags());
            combinedTags.addAll(p2.getTags());

            slides.add(new Slide(ids, combinedTags));

            left++;
            right--;
        }

        ArrayList<Slide> orderedSlides = presentationBuilder(slides);
        int finalScore = calculateTotalInterest(orderedSlides);

        System.out.println(filename + " final score: " + finalScore);
        System.out.println("--------------------------------");

        return finalScore;
    }

    public static void main(String[] args) {

        String[] files = {
                "assets/b_lovely_landscapes.txt",
                "assets/c_memorable_moments.txt",
                "assets/d_pet_pictures.txt",
                "assets/e_shiny_selfies.txt"
        };

        ExecutorService executor = Executors.newFixedThreadPool(files.length);

        ArrayList<Future<Integer>> futures = new ArrayList<>();

        for (String file : files) {

            futures.add(executor.submit(() -> solver(file)));

        }

        int totalScore = 0;

        for (Future<Integer> future : futures) {
            try {
                totalScore += future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();

        System.out.println("=================================");
        System.out.println("TOTAL SCORE ACROSS ALL FILES: " + totalScore);
    }

}
