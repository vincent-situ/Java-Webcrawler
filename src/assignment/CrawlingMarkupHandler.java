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
    private boolean start = true;
    private long startTime = 0;
    public int pageCount = 0;

    // Instance variables for an individual website
    private URL url;
    private StringBuilder words;
    private HashMap<String, HashSet<Integer>> wordPositions;

//    Testing variables
//    Vincent Laptop
//    private String targetURL = "file://localhost/Users/joyce/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";
//    Marie Macbook
//    private String targetURL = "file:///Users/mariecho/Downloads/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0031.html";
//    Vincent PC
//    Superspoof
//    private String targetURL = "file://localhost/Users/vince/314h-prog7-prog7group5/superspoof/www.superspoof.com/news/story-0002.html";
//    rhf
//    private String targetURL = "file://localhost/Users/vince/314h-prog7-prog7group5/rhf/www.netfunny.com/rhf/jokes/90q2/mud.html";
//    private String currentURL = "";

    // Constructor initializes the web index, URL sets, and text processing structures
    public CrawlingMarkupHandler() {
        index = new WebIndex();
        allURLS = new HashSet<>();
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

    /**
     * Sets the current URL being processed and updates the corresponding string representation.
     */
    public void setURL(URL url) {
        if (url == null) {
            System.err.println("URL is null");
        }
        this.url = url;
//        if (url != null) currentURL = url.toString();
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
     * Called when the parser first starts reading a document.
     *
     * @param startTimeNanos the current time (in nanoseconds) when parsing starts
     * @param line           the line of the document where parsing starts
     * @param col            the column of the document where parsing starts
     */
    public void handleDocumentStart(long startTimeNanos, int line, int col) {
        words = new StringBuilder();
        wordPositions = new HashMap<>();
        if (start) {
            start = false;
            startTime = startTimeNanos;
        }

        pageCount++;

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
        findWordPos(); // Identify word positions in the document

        // Update the index with words and their positions
        index.insertIDToWords(words.toString(), url);
        index.insertIDToWordPositions(wordPositions, url);

        // Log parsing duration for a specific page count
        if (pageCount == 9300) {
            System.out.println("Indexing time: " + (endTimeNanos - startTime) / 1000000000 + " seconds");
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
    @Override
    public void handleOpenElement(String elementName, Map<String, String> attributes, int line, int col) {
        // Extract the href attribute value
        if (elementName.equalsIgnoreCase("a")) {
            if (attributes != null) {
                String href = "";
                for (String s: attributes.keySet()) {
                    if (s.equalsIgnoreCase("href")) {
                        href = attributes.get(s);
                        break;
                    }
                }

                // Ignore invalid or unwanted href formats
                if (href.contains("mailto:") || href.contains("News:") || href.contains("NEWS:") || href.contains("news:") || href.contains(">")) {
                    return;
                }

                // Remove ? and #
                if(href.contains("?")) {
                    href = href.substring(0, href.indexOf("?") == -1 ? href.length() : href.indexOf("?"));
                }

                if(href.contains("#")) {
                    href = href.substring(0, href.indexOf("#") == -1 ? href.length() : href.indexOf("#"));
                }

                if (href != null) {
                    try {
                        // Resolve and normalize the found URL
                        URI urli = URI.create(url.toString());
                        URL foundURL = urli.resolve(href).normalize().toURL();

                        // Check if the URL points to an existing file
                        File f = new File(foundURL.getFile());
                        if (!f.exists()) {
                            System.err.println("File not found: " + f.getAbsolutePath());
                            return;
                        }

                        // Add the URL to the appropriate sets if it's new
                        if (!allURLS.contains(foundURL)) {
                            allURLS.add(foundURL);
                            newURLs.add(foundURL);
                        }

                    } catch (MalformedURLException e) {
                        System.err.println("Invalid URL found in <a> tag: " + href);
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
        if (ch == null) {
            System.err.println("Null character array");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(ch, start, length);
        String input = sb.toString();

        // Remove all nbsp cases
        input = input.replaceAll("&nbsp;", " ");

        sb = new StringBuilder();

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

    /**
     * Identifies and records positions of each word in the current document.
     */
    private void findWordPos() {
        int i = 0;
        Scanner scanner = new Scanner(words.toString()); // Scanner to tokenize the entire text string into words
        index.insertWordsToID(words.toString(), url);

        while (scanner.hasNext()) {
            String word = scanner.next(); // Extract the next word from the scanner

            // If the word does not already exist in the wordPositions map, create a new entry
            if (!wordPositions.containsKey(word)) {
                HashSet<Integer> toAdd = new HashSet<>();
                toAdd.add(i);
                wordPositions.put(word, toAdd);
            } else { // If the word already exists in the index
                wordPositions.get(word).add(i);
            }

            i += word.length() + 1; // Update the index position
        }
        scanner.close();
    }
}