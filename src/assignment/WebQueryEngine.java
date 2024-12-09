package assignment;

import java.net.URL;
import java.util.*;

/**
 * A query engine which holds an underlying web index and can answer textual queries with a
 * collection of relevant pages.
 */
public class WebQueryEngine {

    private HashSet<Page> foundURLS = new HashSet<>();
    private int positionOfQuery = 0;
    private WebIndex idx;

    /**
     * Returns a WebQueryEngine that uses the given Index to constructe answers to queries.
     *
     * @param index The WebIndex this WebQueryEngine should use.
     * @return A WebQueryEngine ready to be queried.
     */
    public static WebQueryEngine fromIndex(WebIndex index) {
        WebQueryEngine engine = new WebQueryEngine();
        engine.idx = index;
        return engine;
    }


    /**
     * Returns a Collection of URLs (as Strings) of web pages satisfying the query expression.
     *
     * @param query A query expression.
     * @return A collection of web pages satisfying the query.
     */
    public Collection<Page> query(String query) {
        resetPositionOfQuery();
        query = query.toLowerCase();

        HashSet<Page> urls = new HashSet<>();

        // If the query is null, return all URLs
        if (query == null) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;

        }
        // Trim and check for empty query string
        query = query.trim();
        if (query.isEmpty()) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;

        }

        // Determine if the query has no alphanumerical characters; if so, return all URLs
        boolean noWords = true;
        for (int i = 0; i < query.length(); i++) {
            if (String.valueOf(query.charAt(i)).matches("[A-Za-z0-9]+")) {
                noWords = false;
                break;
            }
        }

        if (noWords) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(query.charAt(0));

        boolean inQuotes = sb.charAt(0) == '"';

        //Remove all unnecessary white space and clean up query
        for (int i = 1; i < query.length(); i++) {
            if (Character.isWhitespace(query.charAt(i)) && Character.isLetterOrDigit(query.charAt(i - 1)) && Character.isLetterOrDigit(query.charAt(i + 1))) {
                sb.append(" ");
            } else if (Character.isWhitespace(query.charAt(i))) {
                if (inQuotes) {
                    sb.append(query.charAt(i));
                }
            } else {
                sb.append(query.charAt(i));
            }
            if (query.charAt(i) == '"') {
                inQuotes = !inQuotes;
            }
        }

        query = sb.toString();
        sb = new StringBuilder();
        sb.append(query.charAt(0));
        inQuotes = sb.charAt(0) == '"';
        // Initialize logical operator handling flags
        boolean twoWords = false;
        boolean addedAnd = false;

        for (int i = 1; i < query.length(); i++) {
            // If not in double quotes
            if (!inQuotes) {
                // Handle logical 'AND' insertions when a condition is met and a transition is detected
                if (query.charAt(i - 1) == '"' && (query.charAt(i) == '(' || Character.isLetterOrDigit(query.charAt(i)))) {
                    // If an AND condition is already added, wrap it in parentheses; otherwise, just append '&'
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true; // Mark AND condition as added
                }

                // Handle logical transitions involving double quotes and parentheses
                if (query.charAt(i) == '"' && (query.charAt(i - 1) == ')' || Character.isLetterOrDigit(query.charAt(i - 1)))) {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle transitions into a new logical AND when encountering '(' preceded by alphanumerics
                if (Character.isLetterOrDigit(query.charAt(i - 1)) && query.charAt(i) == '(') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle transitions into a new logical AND when encountering '(' preceded by alphanumerics
                if (query.charAt(i - 1) == ')' && query.charAt(i) == '(') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle logical AND transitions when ')' precedes an alphanumerical character
                if (Character.isLetterOrDigit(query.charAt(i)) && query.charAt(i - 1) == ')') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle negation patterns '!' in logical query constructs
                if (query.charAt(i - 1) == ')' && query.charAt(i) == '!') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle patterns of negation using '!' and quotation boundaries
                if (query.charAt(i - 1) == '"' && query.charAt(i) == '!') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (Character.isLetterOrDigit(query.charAt(i - 1)) && query.charAt(i) == '!') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle a sequence of double quotes
                if (query.charAt(i - 1) == '"' && query.charAt(i) == '"') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                // Handle logical spaces or delimiters between multiple terms in queries
                if (query.charAt(i) == ' ') {
                    if (addedAnd) {
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    twoWords = true; // Indicate that we've encountered a two-word query sequence
                    addedAnd = true;
                }
            }

            // If this is not part of a two-word sequence, just append it directly
            if (!twoWords) {
                sb.append(query.charAt(i));
            }

            // Adjust flags
            twoWords = false;
            if (query.charAt(i) == '"') {
                inQuotes = !inQuotes;
            }
        }

        // After processing the query string, check if AND logic adjustments need wrapping
        if (addedAnd) {
            sb.insert(0, '(');
            sb.append(")");
        }

        query = sb.toString();

        // Validate query and if invalid, return all indexed pages
        if (!validQuery(sb.toString())) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;
        }

        // Parse the cleaned and validated query string into a parse tree
        TreeNode root = parseQuery(query);

        // Traverse the parse tree to find matching URLs
        foundURLS = traverseNode(root);
        urls = foundURLS;

        return urls;
    }

    /**
     * Traverse the parse tree to find matching URLs
     */
    private HashSet<Page> traverseNode(TreeNode given) {
        // If the node is null, return an empty set
        if (given == null)
            return new HashSet<>();
        if (given.data == null)
            return new HashSet<>();
        // Recursively traverse the left and right child nodes to collect results
        HashSet<Page> left = traverseNode(given.left);
        HashSet<Page> right = traverseNode(given.right);

        // If the current node represents an operator (AND, OR), handle it accordingly
        if (isOperator(given.data.charAt(0))) {
            // Handle AND operator logic
            if (given.data.charAt(0) == '&') {
                // Keep only common pages between left and right nodes
                if (left.size() < right.size()) {
                    left.removeIf(current -> !(right.contains(current)));
                    return left;
                } else {
                    right.removeIf(current -> !(left.contains(current)));
                    return right;
                }
            } else {
                // Handle OR logic: combine results from both left and right
                right.addAll(left);
                return right;
            }
        } else {
            // Handle non-operator nodes, which could involve NOT or regular queries
            if (given.data.charAt(0) == '!') {
                // Handle NOT queries (negation of certain word presence)
                HashSet<Page> allPages = new HashSet<>();

                // Add all pages to a master set
                for (Integer id : idx.IDtoPage.keySet()) {
                    allPages.add(idx.IDtoPage.get(id));
                }

                if (given.data.charAt(1) == '"') {
                    // Handle negation for phrase queries starting with negation
                    String[] words = given.data.substring(2, given.data.length() - 1).split(" "); // Extract phrase words
                    HashSet<Integer> URLIDs = idx.wordToID.get(words[0]);
                    HashSet<Page> foundPages = new HashSet<>();

                    if (URLIDs != null) {
                        for (Integer currentID : URLIDs) {
                            Page found = idx.IDtoPage.get(currentID);
                            HashMap<String, HashSet<Integer>> wordPositions = idx.IDToWordPositions.get(currentID); // Fetch word positions data
                            String wordList = idx.IDToWords.get(currentID);
                            HashSet<Integer> actualPositions = wordPositions.get(words[0]); // Get actual positions of words in the page content

                            if (actualPositions != null) {
                                for (int position : actualPositions) {
                                    boolean breaker = false;
                                    Scanner wordChecker = new Scanner(wordList.substring(position)); // Create a scanner to check the sequence match from a position onward

                                    // Iterate over the sequence of words in the query
                                    for (int i = 0; i < words.length; i++) {
                                        if (!wordChecker.hasNext() || !wordChecker.next().equals(words[i])) {
                                            breaker = true;
                                            break;
                                        }
                                    }

                                    if (breaker) continue; // Skip to next sequence if any mismatch is found

                                    foundPages.add(found); // Add page to the matched results
                                    break; // Stop further checking for the current page
                                }
                            }
                        }
                    }

                    // Exclude pages that matched the phrase query from the overall results
                    allPages.removeAll(foundPages);
                } else {
                    // Handle NOT logic for single words
                    HashSet<Integer> deleteIDs = idx.wordToID.get(given.data.substring(1));
                    if (deleteIDs != null) {
                        for (int id : deleteIDs) {
                            allPages.remove(idx.IDtoPage.get(id));
                        }
                    }
                }

                return allPages;
            } else if (given.data.charAt(0) == '"') {
                // Handle exact phrase queries like "word word word"
                String[] words = given.data.substring(1, given.data.length() - 1).split(" ");
                HashSet<Integer> URLIDs = idx.wordToID.get(words[0]);
                HashSet<Page> foundPages = new HashSet<>();

                if (URLIDs != null) {
                    for (Integer currentID : URLIDs) {
                        Page found = idx.IDtoPage.get(currentID);
                        HashMap<String, HashSet<Integer>> wordPositions = idx.IDToWordPositions.get(currentID);
                        String wordList = idx.IDToWords.get(currentID);
                        HashSet<Integer> actualPositions = wordPositions.get(words[0]);

                        if (actualPositions != null) {
                            for (int position : actualPositions) {
                                boolean breaker = false;
                                Scanner wordChecker = new Scanner(wordList.substring(position));

                                // Validate if the entire phrase exists at the given position
                                for (int i = 0; i < words.length; i++) {
                                    if (!wordChecker.hasNext() || !wordChecker.next().equals(words[i])) {
                                        breaker = true;
                                        break;
                                    }
                                }

                                if (breaker) continue;
                                foundPages.add(found);
                                break;
                            }
                        }
                    }
                }

                return foundPages;
            } else {
                // Handle regular word queries
                HashSet<Integer> URLIDs = idx.wordToID.get(given.data);
                HashSet<Page> foundPages = new HashSet<>();

                if (URLIDs != null) {
                    for (Integer currentID : URLIDs) {
                        foundPages.add(idx.IDtoPage.get(currentID));
                    }
                }

                return foundPages;
            }
        }
    }

    /**
     * Return the next token (operator, quoted string, negation, or identifier)
     */
    public String GetToken(String stream) {

        // Check if we've reached the end of the stream; no more tokens to parse
        if (positionOfQuery > stream.length() - 1) {
            return null; // End of stream
        }

        // Skip spaces until the next meaningful token is encountered
        while (stream.charAt(positionOfQuery) == ' ') {
            positionOfQuery++;
        }

        // Extract the current character (potential token) from the stream
        String c = stream.substring(positionOfQuery, positionOfQuery + 1);

        // Handle specific operators by checking their presence, skipping spaces after each
        if (c.equals("&")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "&";
        }
        if (c.equals("|")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "|";
        }
        if (c.equals("(")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "(";
        }
        if (c.equals(")")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return ")";
        } else {
            // Handle other cases that aren't explicit operators or special symbols
            StringBuilder currentWord = new StringBuilder();

            // Handle quoted strings
            if (stream.charAt(positionOfQuery) == '"') {
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                // Skip spaces after the opening quote
                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                // Capture the full quoted string
                while (!(stream.charAt(positionOfQuery) == '"')) {
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                    boolean found = false;

                    // Backtrack spaces to ensure proper token alignment
                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                        found = true;
                    }

                    if (found) {
                        positionOfQuery--;
                    }
                }

                // Skip spaces and append the closing quote
                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }
                currentWord.append('"');
                positionOfQuery++;
            } else if (stream.charAt(positionOfQuery) == '!') {
                // Handle negation patterns starting with `!`
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                // Skip spaces
                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                // Handle standalone negation
                if (positionOfQuery >= stream.length() || isOperator(stream.charAt(positionOfQuery))) {
                    return "!";
                }

                // Handle structured negation with quotes
                if (stream.charAt(positionOfQuery) == '"') {
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                    // Skip spaces
                    while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }

                    while (!(stream.charAt(positionOfQuery) == '"')) {

                        currentWord.append(stream.charAt(positionOfQuery));
                        positionOfQuery++;

                        // Found is for backtracking one position to ensure 1 space between words
                        boolean found = false;

                        while (stream.charAt(positionOfQuery) == ' ') {
                            positionOfQuery++;
                            found = true;
                        }
                        if (found) {
                            positionOfQuery--;
                        }


                    }

                    // Skip spaces and append the closing quote
                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }
                    currentWord.append('"');
                    positionOfQuery++;
                } else if (stream.charAt(positionOfQuery) == '!') {
                    // Handle normal negation patterns
                    return "!";
                } else {
                    // Otherwise handle other text patterns until we reach a delimiter or space
                    while (!(positionOfQuery >= stream.length() || (stream.charAt(positionOfQuery) == ' ' || stream.charAt(positionOfQuery) == ')' || stream.charAt(positionOfQuery) == '!' ))) {
                        currentWord.append(stream.charAt(positionOfQuery));
                        positionOfQuery++;
                    }

                    // Rewind if the last character is an operator
                    char lastChar = stream.charAt(positionOfQuery - 1);
                    if (isOperator(lastChar)) {
                        currentWord.deleteCharAt(currentWord.length() - 1);
                        positionOfQuery--;
                    }
                }
            } else {
                // Handle simple, non-special strings or sequences of characters
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                // Append characters until a space or operator is encountered
                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) != ' ') {
                    if (isOperator(stream.charAt(positionOfQuery))) {
                        break;
                    }
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                }
            }
            return currentWord.toString();
        }
    }

    /**
     * Parses a logical query string and constructs a binary expression tree representation
     */
    public TreeNode parseQuery(String query) {
        // Get the next token from the query string
        String t = GetToken(query);

        if (t == null) {
            return null;
        }
        // Handle the case where the token is an opening parenthesis, indicating a subexpression
        if (t.equals("(")) {
            TreeNode left = parseQuery(query); // Recursively parse the left subtree
            String op = GetToken(query);
            TreeNode right = parseQuery(query); // Recursively parse the right subtree
            GetToken(query);

            TreeNode node = new TreeNode(op);
            node.left = left;
            node.right = right;
            return node;
        } else if (t.charAt(0) == '!' || t.charAt(0) == '"' ||
                (t.charAt(0) >= 97 && t.charAt(0) <= 122) ||
                (t.charAt(0) >= 65 && t.charAt(0) <= 90)) {
            // Handle cases where token is a valid operand, negation, or identifier (letters or quoted string)
            return new TreeNode(t);
        } else {
            System.err.println("A parse error has occurred!");
        }

        // Return a default error node in case of invalid input
        return new TreeNode("x");
    }

    /**
     * Validates a logical query string to ensure it adheres to syntax rules and logical structure
     */
    public boolean validQuery(String query) {

        int parenthesisCount = 0;
        int quotationCount = 0;

        // Loop through each character in the query to validate parentheses and quotations
        for (int i = 0; i < query.length(); i++) {
            if (query.charAt(i) == '"') {
                quotationCount++;
            }
            if (query.charAt(i) == '(') {
                parenthesisCount++;
            }
            if (query.charAt(i) == ')') {
                parenthesisCount--;
                if (parenthesisCount < 0) {// When closing parenthesis before opening
                    System.err.println("Invalid Query: closing parenthesis behind opening parenthesis");
                    return false;
                }
            }
        }

        // If unequal open/close parenthesis or unequal quotation marks
        if (parenthesisCount != 0 || quotationCount % 2 == 1) {
            System.err.println("Invalid Query: parenthesis or quotations are wrong");
            return false;
        }

        // Must have correct parenthesis and quotation marks count
        int operatorCount = 0;
        int wordCount = 0;

        boolean isNotActive = false;

        int savedQueryIndex = positionOfQuery;
        positionOfQuery = 0;

        String token = GetToken(query);

        // Tokenize the query string and validate operators, parentheses, and tokens
        while (token != null) {
            System.out.println(token);
            if (token.length() == 1 && (token.charAt(0) == '|' || token.charAt(0) == '&')) {
                // Handle logical operators
                if (isNotActive) {
                    positionOfQuery = savedQueryIndex;
                    System.err.println("Invalid Query: can not have operator directly after !");
                    return false; // Cannot have operator or ! directly after !
                }
                operatorCount++;
            } else if (token.charAt(0) == '(' || token.charAt(0) == ')') {
                // Handle parentheses
                if (isNotActive) {
                    positionOfQuery = savedQueryIndex;
                    System.err.println("Invalid Query: can not have operator directly after !");
                    return false; // Cannot have operator or ! directly after !
                }
                parenthesisCount++;
            } else {
                char firstChar = token.charAt(0);
                if (firstChar == '"') {
                    // Handle quoted strings
                    wordCount++;
                } else if (firstChar == '!') {
                    // Handle negations
                    if (token.length() == 1) {
                        if (isNotActive) {
                            positionOfQuery = savedQueryIndex;
                            System.err.println("Invalid Query: can not have ! directly after !");
                            return false; // Cannot have operator or ! directly after !
                        }
                        isNotActive = true;
                    } else {
                        wordCount++;
                    }
                } else {
                    wordCount++;
                }
            }
            token = GetToken(query);
        }

        // Restore query index to its original position
        positionOfQuery = savedQueryIndex;

        // Check invalid condition for single-word queries surrounded by parentheses
        if (wordCount == 1 && parenthesisCount == 2) {
            System.err.println("Invalid Query: can not have query of one word surrounded with parenthesis");
            return false;
        }

        // Ensure logical operators are one less than the word count
        if (operatorCount + 1 == wordCount) {
            return true;
        } else {
            System.err.println("Invalid Query: operators (" + operatorCount + ") is not 1 less than words (" + wordCount + ") for query: " + query);
            return false;
        }
    }

    /**
     * Reset position of query for testing
     */
    public void resetPositionOfQuery() {
        positionOfQuery = 0;
    }

    /**
     * Return whether character is operator
     */
    private boolean isOperator(char c) {
        return c == '(' || c == ')' || c == '&' || c == '|';
    }
}
