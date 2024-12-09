package assignment;

import java.io.File;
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
    private HashSet<URL> allURLS;

    // Instance variables for an individual website
    private Stack<String> stack;
    private URL url;
    //private HashSet<URL> currentFoundURLS;
    //private ArrayList<String> allPictures;

    private StringBuilder words;
    private HashMap<String, HashSet<Integer>> wordPositions;


    // Testing variables // THESE TESTING COMMENTS LINES 30-41 CAN BE KEPT ***************************

    // Vincent Laptop
    //private String targetURL = "file://localhost/Users/joyce/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";
    // Marie Macbook
    //private String targetURL = "file:/Users/mariecho/Downloads/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0031.html";
    // Vincent PC
    // Superspoof
    //private String targetURL = "file://localhost/Users/vince/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";
    // rhf
    private String targetURL = "file://localhost/Users/vince/314h-prog7-prog7group5/rhf/www.netfunny.com/rhf/jokes/90q2/mud.html";
    private String currentURL = "";

    public CrawlingMarkupHandler() {
        stack = new Stack<>();
        index = new WebIndex();
        allURLS = new HashSet<>();
        //allPictures = new ArrayList<>();
        //currentFoundURLS = new HashSet<>();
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
    //long pageCount = 0;
    boolean start = true;
    long startTime = 0;
    public int pageCount = 0;
    /**
     * Called when the parser first starts reading a document.
     *
     * @param startTimeNanos the current time (in nanoseconds) when parsing starts
     * @param line           the line of the document where parsing starts
     * @param col            the column of the document where parsing starts
     */
    public void handleDocumentStart(long startTimeNanos, int line, int col) {
        //stack = new Stack<>();
        //allPictures = new ArrayList<>();
        words = new StringBuilder();
        wordPositions = new HashMap<>();
        //currentFoundURLS = new HashSet<>();
        //pageCount++;
        if (start)
        {
            start = false;
            startTime = startTimeNanos;
        }

        pageCount++;
        //System.out.println(pageCount);

        if (pageCount % 1000 == 0)
        {
            System.out.println(pageCount);
        }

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
        findWordPos();

//        System.err.println(words.toString());
//        System.out.println(wordPositions.size());
        index.insertIDToWords(words.toString(), url);
        index.insertIDToWordPositions(wordPositions, url);

        if (currentURL.equals(targetURL))
        {
            System.err.println(words.toString());
            System.out.println(wordPositions.size());
        }

        if (pageCount == 9300)
        {
            System.out.println("Indexing time: " + (endTimeNanos-startTime)/1000000000 + " seconds");
            //System.out.println("Target Goal: 5 seconds");

        }
    }

    //public long openEleCalls = 0;
    //public long handleTextCalls = 0;
    /**
     * Called at the start of any tag.
     *
     * @param elementName the element name (such as "div")
     * @param attributes  the element attributes map, or null if it has no attributes
     * @param line        the line in the document where this elements appears
     * @param col         the column in the document where this element appears
     */
    @Override
    public void handleOpenElement(String elementName, Map<String, String> attributes, int line, int col) {
        //elementName = elementName.toLowerCase();
        //stack.push(elementName);

        //System.out.println(elementName);
        if (attributes != null && ( attributes.containsKey("href") || attributes.containsKey("HREF"))) {
            //openEleCalls++;
            if (elementName.equalsIgnoreCase("a")) {
                String href;
                if (attributes.containsKey("href")) {
                    href = attributes.get("href");
                } else {
                    href = attributes.get("HREF");
                }

                // Illegal character ../../../../../external.html> ??
                if (href.contains("mailto:") || href.contains("News:") || href.contains("NEWS:") || href.contains("news:") || href.contains(">")) {
                    return;
                }
                //System.out.println(href);
                if (href != null) {
                    try {
                        URI urli = URI.create(url.toString());
                        //System.out.println(urli.toURL().toString());
                        URL foundURL = urli.resolve(href).normalize().toURL();

                        File f = new File(foundURL.getFile());
                        if (!f.exists()) {
                            System.err.println("File not found: " + f.getAbsolutePath());
                            return;
                        }

                        if (!allURLS.contains(foundURL)) {
                            //currentFoundURLS.add(foundURL);
                            allURLS.add(foundURL);
                            newURLs.add(foundURL);
                        }


                    } catch (MalformedURLException e) {
                        System.err.println("Invalid URL found in <a> tag: " + href);
                    }
                }
            }
//            } else if (elementName.equalsIgnoreCase("img")) {
//                String src = attributes.get("src");
//                if (src != null) {
//                    //allPictures.add(src);
//                }
//            }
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
//        elementName = elementName.toLowerCase();
//        if (!stack.isEmpty() && stack.peek().equals(elementName)) {
//            stack.pop();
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
        sb.append(ch, start, length);
        String input = sb.toString();

        sb = new StringBuilder();
        //handleTextCalls++;

        boolean inWord = false;

        for (int i = 0; i < input.length(); i++) {
            char chr = input.charAt(i);

            // Handle whitespace or invisible characters: newlines, tabs, spaces
            if (Character.isWhitespace(chr) || chr == '\n' || chr == '\r' || chr == '\t') {
                if (inWord) {
                    sb.append(' ');
                    inWord = false;
                }
                continue;
            }

            // Skip square brackets but preserve the content inside
            if (chr == '[' || chr == ']') {
                continue;
            }

            // Handle alphanumeric characters and valid punctuation within words
            if (Character.isLetterOrDigit(chr) || chr == '\'' || chr == '-') {
                sb.append(Character.toLowerCase(chr));
                inWord = true;
            } else if ((chr == '.' || chr == ',') && inWord &&
                    i + 1 < input.length() && Character.isLetterOrDigit(input.charAt(i + 1))) {
                // Append punctuation only if followed by a letter or digit
                sb.append(chr);
            } else if (inWord) {
                // End of word
                sb.append(' ');
                inWord = false;
            }
        }

        // Remove trailing space if present
        int lengthSb = sb.length();
        if (lengthSb > 0 && sb.charAt(lengthSb - 1) == ' ') {
            sb.deleteCharAt(lengthSb - 1);
        }

        // Add whitespace between non-empty text tags
        if (words.length() > 0 && sb.length() > 0) {
            words.append(' ');
        }
        words.append(sb);
    }









    private static final String PUNCTUATION_CHARS = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
    // Helper method for handleText
    private static boolean crawlingIsPunctuation(char ch) {
        return PUNCTUATION_CHARS.indexOf(ch) >= 0 || Character.getType(ch) == Character.OTHER_PUNCTUATION;
    }

    private void findWordPos() {
        int i = 0;
        Scanner scanner = new Scanner(words.toString());
        index.insertWordsToID(words.toString(), url);

        while (scanner.hasNext()) {
            String word = scanner.next();



//            if (currentURL.equals(targetURL))
//            {
//                System.err.println(i);
//            }
            if (!wordPositions.containsKey(word)) {
                HashSet<Integer> toAdd = new HashSet<>();
                toAdd.add(i);
                wordPositions.put(word, toAdd);
            }
            else {
                wordPositions.get(word).add(i);
            }

            i += word.length() + 1;
        }

        scanner.close();
    }


}