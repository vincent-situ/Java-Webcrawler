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

        for (int i = 1; i < 92; i++)
        {
            System.err.println(i);
            System.err.println(idx.IDToWordPositions.get(i).size());
        }
        // TODO: Implement this!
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

//        if (!validQuery(query))
//        {
//            System.out.println("NOT VALID QUERY");
//            HashSet<Page> allURLS = new HashSet<>();
//            ArrayList<URL> temp = idx.getAllURLS();
//
//            for (URL url : temp) {
//                allURLS.add(new Page(url));
//            }
//
//            return allURLS;
//        }

        StringBuilder sb = new StringBuilder();
        sb.append(query.charAt(0));

        for (int i = 1; i < query.length(); i++) {
            if (Character.isWhitespace(query.charAt(i)) && Character.isLetterOrDigit(query.charAt(i-1)) && Character.isLetterOrDigit(query.charAt(i+1))) {
                sb.append(" ");
            }
            else if (Character.isWhitespace(query.charAt(i))) {
                continue;
            }
            else {
                sb.append(query.charAt(i));
            }
        }

        query = sb.toString();
        sb = new StringBuilder();


        sb.append(query.charAt(0));
        boolean inQuotes = sb.charAt(0) == '"';
        boolean twoWords = false;
        for (int i = 1; i < query.length(); i++) {
            if (!inQuotes) {
                if (query.charAt(i - 1) == '"' && (query.charAt(i) == '(' || Character.isLetterOrDigit(query.charAt(i)))) {
                    sb.append("&");
                }

                if (query.charAt(i) == '"' && (query.charAt(i - 1) == ')' || Character.isLetterOrDigit(query.charAt(i-1)))) {
                    sb.append("&");
                }

                if (Character.isLetterOrDigit(query.charAt(i-1)) && query.charAt(i) == '(') {
                    sb.append("&");
                }

                if (Character.isLetterOrDigit(query.charAt(i)) && query.charAt(i - 1) == ')') {
                    sb.append("&");
                }

                if (query.charAt(i - 1) == ')' && query.charAt(i) == '!') {
                    sb.append("&");
                }

                if (query.charAt(i - 1) == '"' && query.charAt(i) == '!') {
                    sb.append("&");
                }

                if (Character.isLetterOrDigit(query.charAt(i-1)) && query.charAt(i) == '!') {
                    sb.append("&");
                }

                if (query.charAt(i - 1) == '"' && query.charAt(i) == '"') {
                    sb.append("&");
                }

                if (query.charAt(i) == ' ') {
                    sb.append("&");
                    twoWords = true;
                }
            }

            if (!twoWords) {
                sb.append(query.charAt(i));
            }
            twoWords = false;
            if (query.charAt(i) == '"') {
                inQuotes = !inQuotes;
            }
        }

        System.out.println(sb.toString());

//        String tokens[] = sb.toString().split("\\s+");

        //String regex = "\\s+|[&|!()]|\"[^\"]*\"|[^&|!()\\s\"]+";
        //String[] tokens = sb.toString().split(regex);

        TreeNode root = parseQuery(query);
        //TreeNode root = parseQuery(sb.toString());
        System.out.println(query + "IIIIIIIIIIII");
        //System.out.println(root.left);
        //System.out.println(root.right);

//        if (root.left == null && root.right == null) {
//            HashSet<Integer> URLIDs = idx.wordToID.get(root.data);
//
//            HashSet<Page> foundPages = new HashSet<>();
//            if (URLIDs != null && URLIDs.size() != 0)
//            {
//                for (Integer currentID : URLIDs) {
//                    foundPages.add(idx.IDtoPage.get(currentID));
//                }
//            }
//
//
//            return foundPages;
//        }

        foundURLS = traverseNode(root);

        urls = foundURLS;

        return urls;
    }

    private HashSet<Page> traverseNode(TreeNode given) {
        if (given == null)
            return new HashSet<>();
        HashSet<Page> left = traverseNode(given.left);
        HashSet<Page> right = traverseNode(given.right);
        System.out.println(given.data + " EEEEEEEEEEE");
        //HashSet<Page> currentPages = new HashSet<>();
        if (isOperator(given.data.charAt(0))) {
            System.out.println(given.data + "QQQQQQQQQQQQQQQ");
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
            System.out.println(given.data + "JJJJJJJJJJJ");
            if (given.data.charAt(0) == '!') {
                HashSet<Page> allPages = new HashSet<>();

                for (Integer id : idx.IDtoPage.keySet()) {
                    allPages.add(idx.IDtoPage.get(id));
                }
                System.out.println(allPages.size() + "JJJJJJJJJJJ");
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
                                    System.out.println(position);

                                    System.out.println(wordList.substring(position));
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
                System.out.println(words[0]);
                //System.out.println(words[1]);
                //System.out.println(words[2]);
                HashSet<Integer> URLIDs = idx.wordToID.get(words[0]);
                System.out.println(URLIDs.size());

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
                                System.out.println(position);

                                System.out.println(wordList.substring(position));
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

            } else {
                HashSet<Integer> URLIDs = idx.wordToID.get(given.data);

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
    //int runCounter = 0;
    public String GetToken(String stream) {
        //runCounter += 1;
        //System.out.println("ran: " + runCounter);
        //System.out.println("stream: " + stream);
        //System.out.println(positionOfQuery + " " + stream.length());
        if (positionOfQuery > stream.length() - 1)
        {
            //System.out.println("RETURN NULL");
            return null;
        }


        while (stream.charAt(positionOfQuery) == ' ') {
            positionOfQuery++;
        }

        String c = stream.substring(positionOfQuery, positionOfQuery + 1); //first character in stream;

        //System.out.println("c: " + c);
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
            //System.out.println("PPPPPPPPPPPPP");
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

                //System.out.println("ARRIVEDDDDDDDDDD");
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

                    //System.out.println("ARRIVEDDDDDDDDDD");
                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }
                    currentWord.append('"');
                    positionOfQuery++;
                } else if (stream.charAt(positionOfQuery) == '!'){
                    System.out.println(positionOfQuery);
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
                //System.out.println("Should be here");
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) != ' ') {

                    if (isOperator(stream.charAt(positionOfQuery))) {
                        break;
                    }
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;
                    //System.out.println(currentWord.length());
                    //System.out.println(positionOfQuery);


                }
                // rewind if last character of a word is an operator
//                char lastChar = stream.charAt(positionOfQuery - 1);
//                System.err.println(lastChar);
//                if (isOperator(lastChar)){
//                    System.out.println("shouldnt");
//                    currentWord.deleteCharAt(currentWord.length()-1);
//                    positionOfQuery--;
//                }
            }
            //System.out.println(currentWord.toString() + " GGGGGGGGGG");
            return currentWord.toString();
//            read until blank or operator;
//            rewind the stream one character if it was an operator
//            return a Token that contains a reference to the word;
        }
    }

    // make private later- used for testing
    public TreeNode parseQuery(String query) {

        String t = GetToken(query);
        //System.out.println("AHHHHH " + t);
        //System.out.println(positionOfQuery);
        if (t.equals("(")) {
            TreeNode left = parseQuery(query); // query.substring(0, ?)
            //System.out.println(left.data + " 2");
            String op = GetToken(query); // get the binary operator: AND or OR
            //System.out.println(op + " 3");
            TreeNode right = parseQuery(query); // query.substring(?)
            //System.out.println(right.data + " 4");

            GetToken(query); // read the remaining Right Parens

            TreeNode node = new TreeNode(op);
            node.left = left;
            node.right = right;
            return node;
        } else if (t.charAt(0) == '!' || t.charAt(0) == '"' || (t.charAt(0) >= 97 && t.charAt(0) <= 122) || (t.charAt(0) >= 65 && t.charAt(0) <= 90))//is word // not 100% sure this doesnt return a word

        {
            //System.out.println(t + " 1");

            return new TreeNode(t);
            //return makeWord(t); // return a simple word as a query
        } else {
            System.err.println("A parse error has occurred!");
// a parse error has occurred; do something
        }

        return new TreeNode("x");
    }


    /*
    private TreeNode parseQuery(String[] tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();

        for (int i = 0; i < tokens.length; i++) {
            switch (tokens[i]) {
                case "&":
                case "|":
                case "!":
                    while (!operators.empty()) {
                        output.add(operators.pop());
                    }
                    operators.push(tokens[i]);
                    break;
                case "(":
                    operators.push(tokens[i]);
                    break;
                case ")":  // "cheese mice and cats" & ("cat" ! "cats")
                    // ("cats")
                    while (!operators.empty() && operators.peek().equals("(")) {
                        output.add(operators.pop());
                    }
                    if (!operators.empty()) {
                        operators.pop();
                    }
                    break;
                default:
                    output.add(tokens[i]);
            }
        }
        while (!operators.empty()) {
            if (operators.peek().equals("(")) {
                operators.pop();
                continue;
            }
            output.add(operators.pop());
        }

        return buildTree(output);
    }
    */

    /*
    private TreeNode buildTree(List<String> postfix) {
        Stack<TreeNode> stack = new Stack<>();

        for (String token : postfix) {
            if (token.matches("[A-Za-z0-9]+")) { //assume tokens are alphanumeric for now, if not: use/change isOperator
                stack.push(new TreeNode(token));
            } else {

                TreeNode right = stack.pop();
                TreeNode left = stack.pop();
                TreeNode node = new TreeNode(token);
                node.left = left;
                node.right = right;
                stack.push(node);
            }
        }

        return stack.pop();
    }
    */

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
        //System.out.println();
        //System.out.println();
        while (token != null) {
            System.out.println(token);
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
