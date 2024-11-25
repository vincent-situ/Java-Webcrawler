package assignment;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;

public class PageInformation implements Serializable{
    private HashSet<URL> currentFoundURLS;
    private ArrayList<String> words;
    private ArrayList<String> allPictures;
    private int relevancyScore;

    public PageInformation(HashSet<URL> currentFoundURLS, ArrayList<String> words, ArrayList<String> allPictures) {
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

    public ArrayList<String> getWords() {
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

    public void setWords(ArrayList<String> words) {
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
