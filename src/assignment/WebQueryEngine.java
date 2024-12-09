package assignment;

import java.net.URL;
import java.util.*;

/**
 * A query engine which holds an underlying web index and can answer textual queries with a
 * collection of relevant pages.
 * <p>
 * TODO: Implement this!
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
        // TODO: Implement this!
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
        System.out.println("1 : " + query);
        resetPositionOfQuery();
        query = query.toLowerCase();

        HashSet<Page> urls = new HashSet<>();

        if (query == null) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;

        }

        query = query.trim();

        if (query.isEmpty()) {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;

        }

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
        System.out.println("2 : " + query);
        StringBuilder sb = new StringBuilder();
        sb.append(query.charAt(0));

        boolean inQuotes = sb.charAt(0) == '"';

        for (int i = 1; i < query.length(); i++) {
            if (Character.isWhitespace(query.charAt(i)) && Character.isLetterOrDigit(query.charAt(i-1)) && Character.isLetterOrDigit(query.charAt(i+1))) {
                sb.append(" ");
            }
            else if (Character.isWhitespace(query.charAt(i))) {
                if (inQuotes) {
                    sb.append(query.charAt(i));
                }
            }
            else {
                sb.append(query.charAt(i));
            }
            if (query.charAt(i) == '"') {
                inQuotes = !inQuotes;
            }
        }

        query = sb.toString();
        sb = new StringBuilder();

        System.out.println("3 : " + query);
        sb.append(query.charAt(0));
        inQuotes = sb.charAt(0) == '"';
        boolean twoWords = false;

        // necessary to change    this this this    to  ((this&this)&this)
        boolean addedAnd = false;
        //boolean implicitAddedIsOnRight

        for (int i = 1; i < query.length(); i++) {
            if (!inQuotes) {
                if (query.charAt(i - 1) == '"' && (query.charAt(i) == '(' || Character.isLetterOrDigit(query.charAt(i)))) {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }

                    addedAnd = true;
                }

                if (query.charAt(i) == '"' && (query.charAt(i - 1) == ')' || Character.isLetterOrDigit(query.charAt(i-1)))) {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (Character.isLetterOrDigit(query.charAt(i-1)) && query.charAt(i) == '(') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (Character.isLetterOrDigit(query.charAt(i)) && query.charAt(i - 1) == ')') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (query.charAt(i - 1) == ')' && query.charAt(i) == '!') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (query.charAt(i - 1) == '"' && query.charAt(i) == '!') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (Character.isLetterOrDigit(query.charAt(i-1)) && query.charAt(i) == '!') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (query.charAt(i - 1) == '"' && query.charAt(i) == '"') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    addedAnd = true;
                }

                if (query.charAt(i) == ' ') {
                    if (addedAnd){
                        sb.insert(0, '(');
                        sb.append(")&");
                    } else {
                        sb.append('&');
                    }
                    twoWords = true;
                    addedAnd = true;
                }
            }

            if (!twoWords) {
                sb.append(query.charAt(i));
            }
            twoWords = false;
            if (query.charAt(i) == '"') {
                inQuotes = !inQuotes;
            }
            System.out.println("4 : " + sb.toString());
        }
        if (addedAnd)
        {
            sb.insert(0, '(');
            sb.append(")");
        }

        query = sb.toString();
        System.out.println("4 : " + query);

        if (!validQuery(sb.toString()))
        {
            HashSet<Page> allURLS = new HashSet<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;
        }
        System.out.println("5 : " + query);

        TreeNode root = parseQuery(query);
        foundURLS = traverseNode(root);
        System.out.println(foundURLS.size());
        urls = foundURLS;

        return urls;
    }

    private HashSet<Page> traverseNode(TreeNode given) {
        if (given == null)
            return new HashSet<>();
        HashSet<Page> left = traverseNode(given.left);
        HashSet<Page> right = traverseNode(given.right);

        if (isOperator(given.data.charAt(0))) {
            // And operator
            if (given.data.charAt(0) == '&') {
                if (left.size() < right.size()) {
                    left.removeIf(current -> !(right.contains(current)));
                    return left;
                } else {
                    right.removeIf(current -> !(left.contains(current)));
                    return right;
                }
            } else { // Or operator
                right.addAll(left);
                return right;
            }
        } else {
            // Not query
            if (given.data.charAt(0) == '!') {
                HashSet<Page> allPages = new HashSet<>();

                for (Integer id : idx.IDtoPage.keySet()) {
                    allPages.add(idx.IDtoPage.get(id));
                }
                if (given.data.charAt(1) == '"') // Not phrase query
                {
                    String[] words = given.data.substring(2, given.data.length() - 1).split(" ");

                    HashSet<Integer> URLIDs = idx.wordToID.get(words[0]);

                    HashSet<Page> foundPages = new HashSet<>();
                    if (URLIDs != null) {
                        for (Integer currentID : URLIDs) {
                            Page found = idx.IDtoPage.get(currentID);
                            HashMap<String, HashSet<Integer>> wordPositions = idx.IDToWordPositions.get(currentID);
                            String wordList = idx.IDToWords.get(currentID);
                            HashSet<Integer> actualPositions = wordPositions.get(words[0]);
                            if (actualPositions != null)
                            {
                                for (int position : actualPositions) {
                                    boolean breaker = false;
                                    Scanner wordChecker = new Scanner(wordList.substring(position));

                                    for (int i = 0; i < words.length; i++) {
                                        if (!wordChecker.hasNext() || !(wordChecker.next().equals(words[i]))) {
                                            breaker = true;
                                            break;
                                        }
                                    }

                                    if (breaker) {
                                        continue;
                                    }

                                    foundPages.add(found);
                                    break;

                                }
                            }


                        }
                    }

                    allPages.removeAll(foundPages);


                } else { // Not single word
                    HashSet<Integer> deleteIDs = idx.wordToID.get(given.data.substring(1));

                    if (deleteIDs == null)
                        return allPages;
                    for (int id : deleteIDs) {
                        allPages.remove(idx.IDtoPage.get(id));
                    }
                }


                return allPages;

            } else if (given.data.charAt(0) == '"') { //phrase
                //  "word word word"
                String[] words = given.data.substring(1, given.data.length() - 1).split(" ");

                HashSet<Integer> URLIDs = idx.wordToID.get(words[0]);

                HashSet<Page> foundPages = new HashSet<>();
                if (URLIDs != null) {
                    for (Integer currentID : URLIDs) {
                        Page found = idx.IDtoPage.get(currentID);
                        HashMap<String, HashSet<Integer>> wordPositions = idx.IDToWordPositions.get(currentID);
                        String wordList = idx.IDToWords.get(currentID);
                        HashSet<Integer> actualPositions = wordPositions.get(words[0]);
                        if (actualPositions != null)
                        {
                            for (int position : actualPositions) {
                                boolean breaker = false;
                                Scanner wordChecker = new Scanner(wordList.substring(position));

                                for (int i = 0; i < words.length; i++) {
                                    if (!wordChecker.hasNext() || !(wordChecker.next().equals(words[i]))) {
                                        breaker = true;
                                        break;
                                    }
                                }

                                if (breaker) {
                                    continue;
                                }

                                foundPages.add(found);
                                break;

                            }
                        }


                    }
                }


                return foundPages;

            } else { // Regular word
                HashSet<Integer> URLIDs = idx.wordToID.get(given.data);
                System.out.println(URLIDs.size());
                HashSet<Page> foundPages = new HashSet<>();
                if (URLIDs == null)
                    return foundPages;
                for (Integer currentID : URLIDs) {
                    foundPages.add(idx.IDtoPage.get(currentID));
                }

                return foundPages;

            }
        }
    }

    // Make private later
    public String GetToken(String stream) {

        if (positionOfQuery > stream.length() - 1)
        {
            // There are no more tokens to parse
            return null;
        }


        while (stream.charAt(positionOfQuery) == ' ') {
            positionOfQuery++;
        }

        String c = stream.substring(positionOfQuery, positionOfQuery + 1); //first character in stream;

        if (c.equals("&")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "&";
        } else if (c.equals("|")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "|";
        } else if (c.equals("(")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "(";
        } else if (c.equals(")")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return ")";
        } else {
            StringBuilder currentWord = new StringBuilder();

            if (stream.charAt(positionOfQuery) == '"') {
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                while (!(stream.charAt(positionOfQuery) == '"')) {
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                    // found is for backtracking one position to ensure 1 space between words
                    boolean found = false;

                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                        found = true;
                    }
                    if (found) {
                        positionOfQuery--;
                    }


                }

                while (stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }
                currentWord.append('"');
                positionOfQuery++;
            } else if (stream.charAt(positionOfQuery) == '!') {

                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                // Single !
                if (positionOfQuery >= stream.length() || isOperator(stream.charAt(positionOfQuery))) {
                    return "!";
                }

                // Structure as in !"hello", otherwise just !hello
                if (stream.charAt(positionOfQuery) == '"') {
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                    while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }

                    while (!(stream.charAt(positionOfQuery) == '"')) {

                        currentWord.append(stream.charAt(positionOfQuery));
                        positionOfQuery++;

                        // found is for backtracking one position to ensure 1 space between words
                        boolean found = false;

                        while (stream.charAt(positionOfQuery) == ' ') {
                            positionOfQuery++;
                            found = true;
                        }
                        if (found) {
                            positionOfQuery--;
                        }


                    }

                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }
                    currentWord.append('"');
                    positionOfQuery++;
                } else if (stream.charAt(positionOfQuery) == '!'){
                    return "!";
                } else {
                    while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) != ' ') {
                        currentWord.append(stream.charAt(positionOfQuery));
                        positionOfQuery++;
                    }

                    // rewind if last character of a word is an operator
                    char lastChar = stream.charAt(positionOfQuery - 1);
                    if (isOperator(lastChar)) {
                        currentWord.deleteCharAt(currentWord.length() - 1);
                        positionOfQuery--;
                    }
                }


            } else {
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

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

    // make private later- used for testing
    public TreeNode parseQuery(String query) {

        String t = GetToken(query);
        System.out.println(query);
        System.out.println(t);
        if (t.equals("(")) {
            TreeNode left = parseQuery(query);
            String op = GetToken(query);
            TreeNode right = parseQuery(query);
            GetToken(query);

            TreeNode node = new TreeNode(op);
            node.left = left;
            node.right = right;
            return node;
        } else if (t.charAt(0) == '!' || t.charAt(0) == '"' || (t.charAt(0) >= 97 && t.charAt(0) <= 122) || (t.charAt(0) >= 65 && t.charAt(0) <= 90)){
            return new TreeNode(t);
        } else {
            System.err.println("A parse error has occurred!");
        }

        return new TreeNode("x");
    }

    // make this private later
    // Intended to be used before parsing
    public boolean validQuery(String query) {
        int parenthesisCount = 0;
        int quotationCount = 0;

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
        // & | ) ( "hello !hello hello
        String token = GetToken(query);
        while (token != null) {
            if (token.length() == 1 && ( token.charAt(0) == '|' || token.charAt(0) == '&' ))// length will never be null, checked before method call
            {
                if (isNotActive) {
                    positionOfQuery = savedQueryIndex;
                    System.err.println("Invalid Query: can not have operator directly after !");
                    return false; // can not have operator or ! directly after !
                }
                operatorCount++;
            } else if (token.charAt(0) == '(' || token.charAt(0) == ')') {
                if (isNotActive) {
                    positionOfQuery = savedQueryIndex;
                    System.err.println("Invalid Query: can not have operator directly after !");
                    return false; // can not have operator or ! directly after !
                }
                parenthesisCount++;
            } else {
                char firstChar = token.charAt(0);
                if (firstChar == '"') {
                    wordCount++;
                } else if (firstChar == '!') { // He!!o will not be a word searched

                    if (token.length() == 1) {
                        if (isNotActive) {
                            positionOfQuery = savedQueryIndex;
                            System.err.println("Invalid Query: can not have ! directly after !");
                            return false; // can not have operator or ! directly after !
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
        positionOfQuery = savedQueryIndex;
        if (wordCount == 1 && parenthesisCount == 2)
        {
            System.err.println("Invalid Query: can not have query of one word surrounded with parenthesis");
            return false;
        }
        if (operatorCount + 1 == wordCount){
            return true;
        } else {
            System.err.println("Invalid Query: operators (" + operatorCount + ") is not 1 less than words (" + wordCount + ") for query: " + query);
            return false;
        }

    }

    /**
     * Method to reset position of query for testing
     */
    public void resetPositionOfQuery() {
        positionOfQuery = 0;
    }

    private boolean isOperator(char c) {
        return c == '(' || c == ')'|| c == '&' || c == '|';
    }
}
