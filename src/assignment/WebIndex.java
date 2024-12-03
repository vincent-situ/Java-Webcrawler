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
    private ArrayList<URL> allURLS;

    private HashMap<String, HashSet<Integer>> wordToID;
    private HashMap<Integer, Page> IDtoPage;
    private int IDiterator;




    public WebIndex() {
        IDiterator = 0;
        allURLS = new ArrayList<>();
        wordToID = new HashMap<>();
        IDtoPage = new HashMap<>();
    }

    public int getID(URL url) {
        for (Map.Entry<Integer, Page> entry : IDtoPage.entrySet()) {
            if (entry.getValue().getURL().equals(url)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    public void insert(String word, URL url) {
        int pageID = getID(url);

        if (pageID == -1) {
            IDiterator++;
            pageID = IDiterator;
            Page newPage = new Page(url);
            IDtoPage.put(pageID, newPage);
            allURLS.add(url);
        }

        if (!wordToID.containsKey(word)) {
            HashSet<Integer> set = new HashSet<>();
            set.add(pageID);
            wordToID.put(word, set);
        }
        else wordToID.get(word).add(pageID);
    }

    public ArrayList<URL> getAllURLS() {
        return allURLS;
    }
}