package assignment;

import java.util.*;
import java.net.*;
import java.util.regex.Pattern;

import org.attoparser.simple.*;

// 100 MB memory
/**
 * A markup handler which is called by the Attoparser markup parser as it parses the input;
 * responsible for building the actual web index.
 */
public class CrawlingMarkupHandler extends AbstractSimpleMarkupHandler {
    // Global variables for all websites
    private WebIndex index;
    private HashSet<URL> newURLs;
    private ArrayList<URL> allURLS;

    // Instance variables for an individual website
    private Stack<String> stack;
    private URL url;
    private HashSet<URL> currentFoundURLS;
    private HashMap<String, Double> words;
    private ArrayList<String> allPictures;

    private ArrayList<String> allWords;
    private HashMap<String, HashSet<Integer>> wordPositions;


    public CrawlingMarkupHandler() {
        words = new HashMap<>();
        stack = new Stack<>();
        index = new WebIndex();
        allURLS = new ArrayList<>();
        allPictures = new ArrayList<>();
        currentFoundURLS = new HashSet<>();
        wordPositions = new HashMap<>();
        allWords = new ArrayList<>();
        newURLs = new HashSet<>();
    }

    /**
     * This method returns the complete index that has been crawled thus far when called.
     */
    public Index getIndex() {
        return index;
    }

    public void setURL(URL url) {
        this.url = url;
    }

    /**
     * This method returns any new URLs found to the Crawler; upon being called, the set of new URLs
     * should be cleared.
     */
    public List<URL> newURLs() {
        LinkedList<URL> urls = new LinkedList<>();
        for (URL u : newURLs) {
            urls.add(u);
        }
        newURLs.clear();
        return urls;
    }

    /**
     * These are some of the methods from AbstractSimpleMarkupHandler.
     * All of its method implementations are NoOps, so we've added some things
     * to do; please remove all the extra printing before you turn in your code.
     *
     * Note: each of these methods defines a line and col param, but you probably
     * don't need those values. You can look at the documentation for the
     * superclass to see all of the handler methods.
     */

    /**
     * Called when the parser first starts reading a document.
     *
     * @param startTimeNanos the current time (in nanoseconds) when parsing starts
     * @param line           the line of the document where parsing starts
     * @param col            the column of the document where parsing starts
     */
    public void handleDocumentStart(long startTimeNanos, int line, int col) {
        words.clear();
        stack.clear();
        allPictures.clear();
        currentFoundURLS.clear();
    }

    /**
     * Called when the parser finishes reading a document.
     *
     * @param endTimeNanos   the current time (in nanoseconds) when parsing ends
     * @param totalTimeNanos the difference between current times at the start
     *                       and end of parsing
     * @param line           the line of the document where parsing ends
     * @param col            the column of the document where the parsing ends
     */
    public void handleDocumentEnd(long endTimeNanos, long totalTimeNanos, int line, int col) {
//        url = WebCrawler.getLastUrl(); // ** just added so url can be added

        findWordPos();

        index.insertIDToWords(allWords, url);
        index.insertIDToWordPositions(wordPositions, url);

        currentFoundURLS.clear();
        words.clear();
        allPictures.clear();
    }

    /**
     * Called at the start of any tag.
     *
     * @param elementName the element name (such as "div")
     * @param attributes  the element attributes map, or null if it has no attributes
     * @param line        the line in the document where this elements appears
     * @param col         the column in the document where this element appears
     */
    public void handleOpenElement(String elementName, Map<String, String> attributes, int line, int col) {

        if (!allURLS.contains(url)) {
            allURLS.add(url);
        }

        stack.push(elementName);

        if (attributes == null) {
            System.err.println("null attributes");
            return;
        }
        System.out.println("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        System.out.println(attributes);
        for (String key : attributes.keySet()) { //** adds new urls found
            String value = attributes.get(key);

            if (key.equals("href") || key.equals("HREF")) {
                try {
                    newURLs.add(new URL(value));
                    currentFoundURLS.add(new URL(value));
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                }
            }

            // ** can add more if else to check other attributes if necessary later
        }

        // ** Checking for images
        if (elementName.equals("img")) {
            allPictures.add(attributes.get("src"));

            // ** Alternate words to the image if not loaded on website properly. I think this can be treated as extra words
            if (attributes.get("alt") != null) {
                String[] altWords = attributes.get("alt").split(" ");
                for (String singleWord : altWords) {
                    if (words.containsKey(singleWord)) {
                        words.put(singleWord, words.get(singleWord) + 1.0);
                    } else {
                        words.put(singleWord, 1.0);
                    }
                }
            }


        }
    }

    /**
     * Called at the end of any tag.
     *
     * @param elementName the element name (such as "div").
     * @param line        the line in the document where this elements appears.
     * @param col         the column in the document where this element appears.
     */
    public void handleCloseElement(String elementName, int line, int col) {

        if (!stack.isEmpty() && stack.peek().equals(elementName)) {
            stack.pop();
        } else {
            System.err.println("unmatched closing tag"); //** this should never happen because the spec says single tags still call open and close 
        }
    }

    /**
     * Called whenever characters are found inside a tag. Note that the parser is not
     * required to return all characters in the tag in a single chunk. Whitespace is
     * also returned as characters.
     *
     * @param ch     buffer containint characters; do not modify this buffer
     * @param start  location of 1st character in ch
     * @param length number of characters in ch
     */
    public void handleText(char ch[], int start, int length, int line, int col) {
        StringBuilder sb = new StringBuilder();

        for (int i = start; i < start + length; i++) {
            if(sb.toString().equals("&nbsp") && ch[i] == ';'){
                sb = new StringBuilder();
                continue;
            }
            if (Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + ch[i])) {
                if (i == start + length - 1) {
                    if(sb.length() == 0) continue;
                    index.insertWordToID(sb.toString().toLowerCase(), url);
                    allWords.add(sb.toString().toLowerCase());
                    sb = new StringBuilder();
                }
                else {
                    if (Character.isWhitespace(ch[i + 1])) {
                        if(sb.length() == 0) continue;
                        index.insertWordToID(sb.toString().toLowerCase(), url);
                        allWords.add(sb.toString().toLowerCase());
                        sb = new StringBuilder();
                    }
                    else {
                        sb.append(ch[i]);
                    }
                }
            }
            else if (Character.isWhitespace(ch[i])) {
                if(sb.length() == 0) continue;
                index.insertWordToID(sb.toString().toLowerCase(), url);
                allWords.add(sb.toString().toLowerCase());
                sb = new StringBuilder();
            } else {
                sb.append(ch[i]);
            }
        }
        if(sb.length() != 0){
            allWords.add(sb.toString().toLowerCase());
            index.insertWordToID(sb.toString().toLowerCase(), url);
        }
    }

    private void findWordPos() {
        for (int i = 0; i < allWords.size(); i++) {
            String word = allWords.get(i);

            if (!wordPositions.containsKey(word)) {
                HashSet<Integer> toAdd = new HashSet<>();
                toAdd.add(i);
                wordPositions.put(word, toAdd);
            }
            else {
                wordPositions.get(word).add(i);
            }
        }
    }
}