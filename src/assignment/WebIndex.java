package assignment;

import java.util.HashMap;
import java.util.HashSet;
import java.util.*;
import java.net.*;

/**
 * A web-index which efficiently stores information about pages. Serialization is done automatically
 * via the superclass "Index" and Java's Serializable interface.
 *
 * TODO: Implement this!
 */
public class WebIndex extends Index {
    /**
     * Needed for Serialization (provided by Index) - don't remove this!
     */
    private static final long serialVersionUID = 1L;
    public ArrayList<URL> allURLS;

    public HashMap<String, HashSet<Integer>> wordToID;
    public HashMap<Integer, Page> IDtoPage;
    public HashMap<Integer, String> IDToWords;
    public HashMap<Integer, HashMap<String, HashSet<Integer>>> IDToWordPositions;

    public int IDiterator;

    public WebIndex() {
        IDiterator = 0;
        allURLS = new ArrayList<>();
        wordToID = new HashMap<>();
        IDtoPage = new HashMap<>();
        IDToWords = new HashMap<>();
        IDToWordPositions = new HashMap<>();
    }

    public int getID(URL url) {
        for (Map.Entry<Integer, Page> entry : IDtoPage.entrySet()) {
            if (entry.getValue().getURL().equals(url)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    public void insertWordToID(String word, URL url) {

        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url);
            pageID = getID(url);
        }

        if (!wordToID.containsKey(word)) {
            HashSet<Integer> set = new HashSet<>();
            set.add(pageID);
            wordToID.put(word, set);
        }
        else wordToID.get(word).add(pageID);
    }

    public void insertWordsToID(String paragraph, URL url) {
        Scanner scanner = new Scanner(paragraph);
        String word = "";

        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url);
            pageID = getID(url);
        }

        while (scanner.hasNext())
        {
            word = scanner.next();
            if (!wordToID.containsKey(word)) {
                HashSet<Integer> set = new HashSet<>();
                set.add(pageID);
                wordToID.put(word, set);
            }
            else wordToID.get(word).add(pageID);
        }



    }

    public void insertIDToWords(String allWords, URL url) {
        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url);
            pageID = getID(url);
        }

        IDToWords.put(pageID, allWords);
    }

    public void insertIDToWordPositions(HashMap<String, HashSet<Integer>> wordPositions, URL url) {
        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url);
            pageID = getID(url);
        }
        IDToWordPositions.put(pageID, wordPositions );
    }

    private void insertIDToPage(URL url) {
        IDiterator++;
        int pageID = IDiterator;
        Page newPage = new Page(url);
        IDtoPage.put(pageID, newPage);
        allURLS.add(url);
    }

    public ArrayList<URL> getAllURLS() {
        return allURLS;
    }
}