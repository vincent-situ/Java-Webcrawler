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


    public WebIndex() {
        //pagesFound = new ArrayList<>();
    }

    public void setWordToID(HashMap<String, HashSet<Integer>> wordToID) {
        this.wordToID = wordToID;
    }

    public void setIDtoPage(HashMap<Integer, Page> IDtoPage) {
        this.IDtoPage = IDtoPage;
    }




    // TODO: Implement all of this! You may choose your own data structures an internal APIs.
    // You should not need to worry about serialization (just make any other data structures you use
    // here also serializable - the Java standard library data structures already are, for example).
}