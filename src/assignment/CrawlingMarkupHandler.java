package assignment;

import java.io.File;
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
    private ArrayList<String> allPictures;

    private StringBuilder words;
    private HashMap<String, HashSet<Integer>> wordPositions;


    // Testing variables

    // Vincent Laptop
    //private String targetURL = "file://localhost/Users/joyce/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";
    // Marie Macbook
    //private String targetURL = "file:/Users/mariecho/Downloads/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0031.html";
    // Vincent pc
    private String targetURL = "file://localhost/Users/vince/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";

    private String currentURL = "";

    // Test helping function
    private void changeCurrentURL(String newCurrent)
    {
        currentURL = newCurrent;
    }

    public CrawlingMarkupHandler() {
        stack = new Stack<>();
        index = new WebIndex();
        allURLS = new ArrayList<>();
        allPictures = new ArrayList<>();
        currentFoundURLS = new HashSet<>();
        wordPositions = new HashMap<>();
        words = new StringBuilder();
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
        if (url != null)
            currentURL = url.toString();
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
//        newURLs.clear();
//        System.out.println(urls);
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
        if (currentURL.equals(targetURL))
        {
            //System.out.println(currentURL);
        }
        stack = new Stack<>(); //.clear();
        allPictures = new ArrayList<>(); //.clear();
        words = new StringBuilder();//.setLength(0);
        wordPositions = new HashMap<>(); //.clear();
        currentFoundURLS = new HashSet<>();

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

//        words.clear();
//        stack.clear();
//        allPictures.clear();
//        wordPositions.clear();
//        currentFoundURLS.clear();

        findWordPos();



        //System.out.println(wordPositions.size());
        index.insertIDToWords(words.toString(), url);
        index.insertIDToWordPositions(wordPositions, url);

//        currentFoundURLS.clear();
//        words.clear();
//        allPictures.clear();
        if (currentURL.equals(targetURL))
        {
            Scanner testOut = new Scanner(words.toString());
            //while(testOut.hasNext())
            //System.out.println(testOut.next());
            System.out.println(wordPositions.size() + " SSSSSSS");
            System.out.println(wordPositions.get("blatant").size() + " NNNNNNN");
            System.out.println(index.IDiterator + "DDDDDD");
            System.out.println(wordPositions.get("blatant").size() + "ZZZZZZZZ");
            System.out.println(index.IDToWordPositions.get(69).size() + "HHHHHHHHH");

            System.out.println(index.IDToWords.get(69));


        }
    }

    /**
     * Called at the start of any tag.
     *
     * @param elementName the element name (such as "div")
     * @param attributes  the element attributes map, or null if it has no attributes
     * @param line        the line in the document where this elements appears
     * @param col         the column in the document where this element appears
     */
//    public void handleOpenElement(String elementName, Map<String, String> attributes, int line, int col) {
//
//        if (!allURLS.contains(url)) {
//            allURLS.add(url);
//        }
//
//        stack.push(elementName);
//
////        System.out.println("xxxxxxxxxxxxxxxxxxxxx");
////        System.out.println(attributes);
//
//        if (attributes == null) {
//            return;
//        }
//
//        for (String key : attributes.keySet()) {
//            String value = attributes.get(key);
//
//            if (key.equalsIgnoreCase("href")) {
//                try {
//                    if (!value.startsWith("http://") && !value.startsWith("https://")) {
//                        value = "http://" + value;
//                    }
//
//                    URL url = new URL(value);
//                    newURLs.add(url);
//                    currentFoundURLS.add(url);
//                } catch (MalformedURLException e) {
//                    System.err.println("Invalid URL: " + value);
//                    e.printStackTrace();
//                }
//            }
//
//            // ** Can add more checks for other attributes if necessary later
//        }
//
//
//
//        //** Checking for images
//        if (elementName.equals("img")) {
//            allPictures.add(attributes.get("src"));
//
//            // ** Alternate words to the image if not loaded on website properly. I think this can be treated as extra words
//            if (attributes.get("alt") != null) {
//                String[] altWords = attributes.get("alt").split(" ");
//                for (String singleWord : altWords) {
//                    if (words.containsKey(singleWord)) {
//                        words.put(singleWord, words.get(singleWord) + 1.0);
//                    } else {
//                        words.put(singleWord, 1.0);
//                    }
//                }
//            }
//
//
//        }
//    }

    @Override
    public void handleOpenElement(String elementName, Map<String, String> attributes, int line, int col) {
//        if (!allURLS.contains(url)) {
//            allURLS.add(url);
//        }

        stack.push(elementName);

        if (attributes != null && ( attributes.containsKey("href") || attributes.containsKey("HREF"))) {
            if (elementName.equalsIgnoreCase("a")) {
                String href;
                if (attributes.containsKey("href")) {
                    href = attributes.get("href");
                }
                else {
                    href = attributes.get("HREF");
                }

                if (href != null) {
                    try {
                        URI urli = URI.create(url.toString());
                        URL foundURL = urli.resolve(href).normalize().toURL();
//                        URL foundURL = new URL(url.toString() + href);


                        File f = new File(foundURL.getFile());
                        if(!f.exists()){
                            return;
                        }

//                        if (!index.getVisitedURLS().contains(foundURL)) {
//                            if (foundURL.toString().endsWith("html")) {
//                                index.addVisitedURL(foundURL);
//                                newURLs.add(foundURL);
//                                currentFoundURLS.add(foundURL);
//                            }
//                        }

                        if (!allURLS.contains(foundURL)) {

                            //System.out.println(foundURL);
                            currentFoundURLS.add(foundURL);
                            allURLS.add(foundURL);
                            newURLs.add(foundURL);
                        }


                    } catch (MalformedURLException e) {
                        System.err.println("Invalid URL found in <a> tag: " + href);
                    }
                }
            } else if (elementName.equalsIgnoreCase("img")) {
                String src = attributes.get("src");
                if (src != null) {
                    allPictures.add(src);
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
        }
//        } else {
//            System.err.println("unmatched closing tag"); //** this should never happen because the spec says single tags still call open and close
//        }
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

                    int j = 0;
                    while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                        sb.deleteCharAt(j);
                    }

                    j = sb.length()-1;
                    while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                        sb.deleteCharAt(j);
                        j--;
                    }

                    if(sb.length() > 0) {
                        words.append(sb.toString().toLowerCase() + " ");
                        index.insertWordToID(sb.toString().toLowerCase(), url);
                    }

                    sb = new StringBuilder();
                }
                else {
                    if (Character.isWhitespace(ch[i + 1])) {
                        if(sb.length() == 0) continue;

                        int j = 0;
                        while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                            sb.deleteCharAt(j);
                        }

                        j = sb.length()-1;
                        while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                            sb.deleteCharAt(j);
                            j--;
                        }


                        if(sb.length() > 0) {
                            words.append(sb.toString().toLowerCase() + " ");
                            index.insertWordToID(sb.toString().toLowerCase(), url);
                        }

                        sb = new StringBuilder();
                    }
                    else {
                        sb.append(ch[i]);
                    }
                }
            }
            else if (Character.isWhitespace(ch[i])) {
                if(sb.length() == 0) continue;

                int j = 0;
                while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                    sb.deleteCharAt(j);
                }

                j = sb.length()-1;
                while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                    sb.deleteCharAt(j);
                    j--;
                }

                if(sb.length() > 0) {
                    words.append(sb.toString().toLowerCase() + " ");
                    index.insertWordToID(sb.toString().toLowerCase(), url);
                }

                sb = new StringBuilder();
            } else {
                sb.append(ch[i]);
            }
        }
        if(sb.length() != 0){

            int j = 0;
            while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                sb.deleteCharAt(j);
            }

            j = sb.length()-1;
            while (sb.length() > 0 && Pattern.matches("[\\p{Punct}\\p{IsPunctuation}]", "" + sb.charAt(j))) {
                sb.deleteCharAt(j);
                j--;
            }

            if(sb.length() > 0) {
                words.append(sb.toString().toLowerCase() + " ");
                index.insertWordToID(sb.toString().toLowerCase(), url);
            }
        }
    }

    private void findWordPos() {
        int i = 0;
        Scanner scanner = new Scanner(words.toString());

        while (scanner.hasNext()) {
            String word = scanner.next();

            if (currentURL.equals(targetURL))
            {
                //System.out.println(word);
            }

            if (!wordPositions.containsKey(word)) {
                HashSet<Integer> toAdd = new HashSet<>();
                toAdd.add(i);
                wordPositions.put(word, toAdd);
                if (currentURL.equals(targetURL))
                System.out.println("C " + word);
            }
            else {
                wordPositions.get(word).add(i);
                if (currentURL.equals(targetURL))
                System.out.println("D " + word);

            }

            i += word.length() + 1;
        }
        if (currentURL.equals(targetURL))
        System.out.println("EEE " + wordPositions.size());
        scanner.close();
    }
}