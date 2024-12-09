package assignment;

import java.util.HashMap;
import java.util.HashSet;
import java.util.*;
import java.net.*;

/**
 * A web-index which efficiently stores information about pages. Serialization is done automatically
 * via the superclass "Index" and Java's Serializable interface.
 */
public class WebIndex extends Index {
    /**
     * Needed for Serialization (provided by Index) - don't remove this!
     */
    private static final long serialVersionUID = 1L;

    // Stores all URLs that have been indexed
    public ArrayList<URL> allURLS;

    // Maps words to sets of page IDs where the words appear
    public HashMap<String, HashSet<Integer>> wordToID;

    // Maps page IDs to the corresponding Page object
    public HashMap<Integer, Page> IDtoPage;

    // Maps page IDs to all words contained on that page as a single string
    public HashMap<Integer, String> IDToWords;

    // Maps page IDs to a map of words and their positions on the page
    public HashMap<Integer, HashMap<String, HashSet<Integer>>> IDToWordPositions;

    // A counter to generate unique IDs for pages
    public int IDiterator;

    // Constructor initializes all the data structures
    public WebIndex() {
        IDiterator = 0;
        allURLS = new ArrayList<>();
        wordToID = new HashMap<>();
        IDtoPage = new HashMap<>();
        IDToWords = new HashMap<>();
        IDToWordPositions = new HashMap<>();
    }

    /**
     * Retrieves the ID associated with a given URL, or returns -1 if the URL is not found.
     */
    public int getID(URL url) {
        for (Map.Entry<Integer, Page> entry : IDtoPage.entrySet()) {
            if (entry.getValue().getURL().equals(url)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    /**
     * Associates a word with a page ID in the wordToID map. If the page is not already in the index,
     * it is first added.
     */
    public void insertWordToID(String word, URL url) {
        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url); // Add the page if it's not indexed yet
            pageID = getID(url);
        }

        if (!wordToID.containsKey(word)) {
            // If the word is new, create a new set and add the page ID
            HashSet<Integer> set = new HashSet<>();
            set.add(pageID);
            wordToID.put(word, set);
        } else {
            // Add the page ID to the existing set for the word
            wordToID.get(word).add(pageID);
        }
    }

    /**
     * Processes a paragraph of text, associating each word with the given URL in the wordToID map.
     */
    public void insertWordsToID(String paragraph, URL url) {
        Scanner scanner = new Scanner(paragraph);
        String word = "";

        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url); // Add the page if it's not indexed yet
            pageID = getID(url);
        }

        while (scanner.hasNext()) {
            word = scanner.next();
            if (!wordToID.containsKey(word)) {
                HashSet<Integer> set = new HashSet<>();
                set.add(pageID);
                wordToID.put(word, set);
            } else {
                wordToID.get(word).add(pageID);
            }
        }
    }

    /**
     * Stores all words from a page as a single string in the IDToWords map, associating them with the page ID.
     */
    public void insertIDToWords(String allWords, URL url) {
        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url); // Add the page if it's not indexed yet
            pageID = getID(url);
        }

        IDToWords.put(pageID, allWords);
    }

    /**
     * Associates a map of word positions with a page ID in the IDToWordPositions map.
     */
    public void insertIDToWordPositions(HashMap<String, HashSet<Integer>> wordPositions, URL url) {
        int pageID = getID(url);
        if (pageID == -1) {
            insertIDToPage(url); // Add the page if it's not indexed yet
            pageID = getID(url);
        }
        IDToWordPositions.put(pageID, wordPositions);
    }

    /**
     * Adds a URL to the index, assigning it a new page ID and creating a corresponding Page object.
     */
    private void insertIDToPage(URL url) {
        IDiterator++; // Increment the page ID counter
        int pageID = IDiterator;
        Page newPage = new Page(url);
        IDtoPage.put(pageID, newPage); // Map the page ID to the Page object
        allURLS.add(url); // Add the URL to the list of all URLs
    }

    /**
     * Returns the list of all URLs that have been indexed.
     */
    public ArrayList<URL> getAllURLS() {
        return allURLS;
    }
}
