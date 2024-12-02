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
    //private ArrayList<PageInformation> pagesFound;



    private HashMap<String, PriorityQueue<PageInformation>> allWordsCrawled;
    private ArrayList<URL> allURLS;


    public WebIndex() {
        //pagesFound = new ArrayList<>();
    }

    public void setAllWordsCrawled(HashMap<String, PriorityQueue<PageInformation>> allWords)
    {
        allWordsCrawled = allWords;
    }

    public void setAllURLS(ArrayList<URL> allURLS) {
        this.allURLS = allURLS;
    }

    public ArrayList<URL> getAllURLS () {
        return allURLS;
    }

//    public ArrayList<PageInformation> getPages() {
//
//
//
//        //return pagesFound;
//    }




    // TODO: Implement all of this! You may choose your own data structures an internal APIs.
    // You should not need to worry about serialization (just make any other data structures you use
    // here also serializable - the Java standard library data structures already are, for example).
}