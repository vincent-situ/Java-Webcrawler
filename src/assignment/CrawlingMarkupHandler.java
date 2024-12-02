package assignment;

import java.util.*;
import java.net.*;
import java.util.regex.Pattern;

import org.attoparser.simple.*;

/**
 * A markup handler which is called by the Attoparser markup parser as it parses the input;
 * responsible for building the actual web index.
 */
public class CrawlingMarkupHandler extends AbstractSimpleMarkupHandler {
    // Global variables for all websites
    private WebIndex index;
    private HashSet<URL> newURLs;
    private HashMap<String, PriorityQueue<PageInformation>> allWordsCrawled;
    private ArrayList<URL> allURLS;

    // Instance variables for an individual website
    private Stack<String> stack;
    private URL url;
    private HashSet<URL> currentFoundURLS;
    private HashMap<String, Double> words;
    private ArrayList<String> allPictures;
    private HashMap<String, Set<Integer>> wordPositions;
    private StringBuilder wholeText;

    private void makeWordCountFair() {
        for (Map.Entry<String, Double> entry : words.entrySet()) {
            int wordCount = (int)((double)entry.getValue());

            if (wordCount == 1) {
                words.put(entry.getKey(),  entry.getValue() / 3);
            } else if (wordCount == 2){
                words.put(entry.getKey(),  entry.getValue() / 16);
            } else if (wordCount == 3){
                words.put(entry.getKey(),  entry.getValue() / 21);
            } else if (wordCount == 4){
                words.put(entry.getKey(),  entry.getValue() / 16);
            } else if (wordCount == 5){
                words.put(entry.getKey(),  entry.getValue() / 11);
            } else if (wordCount == 6){
                words.put(entry.getKey(),  entry.getValue() / 8);
            } else if (wordCount == 7){
                words.put(entry.getKey(),  entry.getValue() / 6);
            } else if (wordCount == 8){
                words.put(entry.getKey(),  entry.getValue() / 4);
            } else if (wordCount == 9){
                words.put(entry.getKey(),  entry.getValue() / 2);
            } else if (wordCount == 10){
                words.put(entry.getKey(),  entry.getValue() / 2);
            } else {
                words.put(entry.getKey(),  entry.getValue() * entry.getKey().length() / 11 );
            }
        }
    }

    private List<String> topThreeWords(HashMap<String, Double> allWords) {

        makeWordCountFair();

        PriorityQueue<Map.Entry<String, Double>> heap = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue)
        );

        for (Map.Entry<String, Double> entry : allWords.entrySet()) {
            heap.offer(entry);
            if (heap.size() > 3) {
                heap.poll();
            }
        }

        List<String> result = new ArrayList<>();
        while (!heap.isEmpty()) {
            result.add(heap.poll().getKey());
        }
        Collections.reverse(result);

        return result;
    }

    public CrawlingMarkupHandler() {
        words = new HashMap<>();
        stack = new Stack<>();
        index = new WebIndex();
        allWordsCrawled = new HashMap<String, PriorityQueue<PageInformation>>();
        allURLS = new ArrayList<>();
    }

    /**
     * This method returns the complete index that has been crawled thus far when called.
     */
    public Index getIndex() {
        return index;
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
        wholeText = new StringBuilder();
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
        System.out.println("End of document");
        for (String word : words.keySet()) {
            word = word.toLowerCase();
        }

        List<String> topThree = topThreeWords(words);

        url = WebCrawler.getLastUrl(); // ** just added so url can be added
        // ** need to make a WebIndex with all the gathered information,
        // ** store all the urls, words, pictures, etc into that into that, then clear all the data gathered in this class in this DocumentEnd method
        PageInformation documentInformation = new PageInformation(currentFoundURLS, words, allPictures);

        for (String a : topThree)
        {
            PriorityQueue<PageInformation> addToHash = new PriorityQueue<>();
            if (allWordsCrawled.containsKey(a)) {
                addToHash = allWordsCrawled.get(a);
                addToHash.add(documentInformation);
            } else {
                addToHash.add(documentInformation);
                allWordsCrawled.put(a, addToHash);
            }
        }

        index.setAllWordsCrawled(allWordsCrawled);
        index.setAllURLS(allURLS);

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
        System.out.println("Start element: " + elementName);

        if (!allURLS.contains(url)) {
            allURLS.add(url);
        }

        stack.push(elementName);

        for (String key : attributes.keySet()) { //** adds new urls found
            String value = attributes.get(key);

            if (key.equals("href")) {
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
        System.out.println("End element:   " + elementName);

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
        System.out.print("Characters:    \"");

        for (int i = start; i < start + length; i++) {
            // Instead of printing raw whitespace, we're escaping it

        }


        System.out.print("\"\n");


        StringBuilder sb = new StringBuilder();

        for (int i = start; i < start + length; i++) {

            switch (ch[i]) {
                case '\\':
                    wholeText.append(" ");
                    break;
                case '"':
                    wholeText.append(" ");
                    break;
                case '\n':
                    wholeText.append(" ");
                    break;
                case '\r':
                    wholeText.append(" ");
                    break;
                case '\t':
                    wholeText.append(" ");
                    break;
            }


            if (sb.toString().equals("&nbsp") && ch[i] == ';') {
                sb = new StringBuilder();
                continue;
            }

            if (Character.isWhitespace(ch[i])) {
                if (sb.length() == 0) continue;
                String str = sb.toString(); //.replaceAll("^\\p{Punct}+|\\p{Punct}+$", "");

                if (words.containsKey(str)) {
                    words.put(str, words.get(str) + 1.0);
                } else {
                    words.put(str, 1.0);
                }

                wholeText.append(str + " ");

                sb = new StringBuilder();

            } else if (Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + ch[i])) { //** not exactly sure what this pattern does but looks cool
                if (i == start + length - 1) {
                    if (sb.length() == 0) continue;
                    String str = sb.toString(); //.replaceAll("^\\p{Punct}+|\\p{Punct}+$", "");

                    if (words.containsKey(str)) {
                        words.put(str, words.get(str) + 1.0);
                    } else {
                        words.put(str, 1.0);
                    }

                    wholeText.append(str + " ");

                    sb = new StringBuilder();
                } else {
                    if (Character.isWhitespace(ch[i + 1])) {
                        if (sb.length() == 0) continue;
                        String str = sb.toString(); //.replaceAll("^\\p{Punct}+|\\p{Punct}+$", "");

                        if (words.containsKey(str)) {
                            words.put(str, words.get(str) + 1.0);
                        } else {
                            words.put(str, 1.0);
                        }

                        wholeText.append(str + " ");

                        sb = new StringBuilder();
                    } else sb.append(ch[i]);
                }
            } else {
                sb.append(ch[i]);
            }


        }

        if (sb.length() > 0) {
            String str = sb.toString();
            if (words.containsKey(str)) {
                words.put(str, words.get(str) + .0);
            } else {
                words.put(str, 1.0);
            }
        }

        wholeText.append(sb.toString() + " ");



        for (int i = start; i < start + length; i++) {

        }

        findWordPos(wholeText);
    }

    private void findWordPos(StringBuilder wholeText) {
        int wordPosition = 0;

        String[] words = wholeText.toString().split(" ");
        for (int i = 0; i < words.length; i++) {
            String word = words[i];

            if (wordPositions.containsKey(word)) {
                HashSet<Integer> toAdd = new HashSet<>();
                toAdd.add(wordPosition);
                wordPositions.put(word, toAdd);
            }
            else {
                wordPositions.get(word).add(i);
            }
            wordPosition += word.length() + 1;
        }
    }
}