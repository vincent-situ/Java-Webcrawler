package assignment;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class PageInformation implements Serializable{
    private HashSet<URL> currentFoundURLS;
    private HashMap<String,Double> words;
    private ArrayList<String> allPictures;
    private int relevancyScore;

    int stringCount;

    public PageInformation(HashSet<URL> currentFoundURLS, HashMap<String,Double> words, ArrayList<String> allPictures) {
        this.currentFoundURLS = currentFoundURLS;
        this.words = words;
        this.allPictures = allPictures;

         relevancyScore = 0;

         relevancyScore += currentFoundURLS.size();
         relevancyScore += words.size(); // check for relevant words later
         relevancyScore += allPictures.size(); // check relevant pictures later
    }

    public HashSet<URL> getCurrentFoundURLS() {
        return currentFoundURLS;
    }

    public HashMap<String,Double> getWords() {
        return words;
    }

    public ArrayList<String> getAllPictures() {
        return allPictures;
    }

    public int getRelevancy()
    {
        return relevancyScore;
    }


    

    public void setCurrentFoundURLS(HashSet<URL> currentFoundURLS) {
        this.currentFoundURLS = currentFoundURLS;
    }

    public void setWords(HashMap<String,Double> words) {
        this.words = words;
    }

    public void setAllPictures(ArrayList<String> allPictures) {
        this.allPictures = allPictures;
    }

    public void setRelevancyScore(int relevancyScore)
    {
        this.relevancyScore = relevancyScore;
    }
}
