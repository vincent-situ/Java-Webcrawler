package assignment;
import java.net.URL;
import java.util.*;

/**
 * A query engine which holds an underlying web index and can answer textual queries with a
 * collection of relevant pages.
 *
 * TODO: Implement this!
 */
public class WebQueryEngine {

    private final LinkedList<Page> foundURLS = new LinkedList<>();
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
        // TODO: Implement this!

        LinkedList<Page> urls = new LinkedList<>();

        query = query.trim();

        if(query.isEmpty()) {
            ArrayList<Page> allURLS = new ArrayList<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;

        }

        boolean noWords = true;
        for (int i = 0; i < query.length(); i++) {
            if(String.valueOf(query.charAt(i)).matches("[A-Za-z0-9]+")){
                noWords = false;
                break;
            }
        }

        if(noWords){
            ArrayList<Page> allURLS = new ArrayList<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;
        }

        if (!validQuery(query))
        {
            ArrayList<Page> allURLS = new ArrayList<>();
            ArrayList<URL> temp = idx.getAllURLS();

            for (URL url : temp) {
                allURLS.add(new Page(url));
            }

            return allURLS;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(sb.toString().charAt(0));
        boolean inQuotes = sb.charAt(0) == '"';
        boolean twoWords = false;
        for (int i = 1; i < query.length(); i++) {
            if (!inQuotes) {
                if (query.charAt(i - 1) == '"' && (query.charAt(i) == '(' || !isOperator(query.charAt(i)))) {
                    sb.append("&");
                }

                if (query.charAt(i) == '"' && (query.charAt(i - 1) == ')' || !isOperator(query.charAt(i - 1)))) {
                    sb.append("&");
                }

                if (!isOperator(query.charAt(i - 1)) && query.charAt(i) == '(') {
                    sb.append("&");
                }

                if (!isOperator(query.charAt(i)) && query.charAt(i - 1) == ')') {
                    sb.append("&");
                }

                if (query.charAt(i - 1) == ')' && query.charAt(i) == '!') {
                    sb.append("&");
                }

                if (query.charAt(i - 1) == '"' && query.charAt(i) == '!') {
                    sb.append("&");
                }

                if (!isOperator(query.charAt(i - 1)) && query.charAt(i) == '!') {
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

//        String tokens[] = sb.toString().split("\\s+");

        //String regex = "\\s+|[&|!()]|\"[^\"]*\"|[^&|!()\\s\"]+";
        //String[] tokens = sb.toString().split(regex);



        //TreeNode root = parseQuery(tokens);

        //traverseNode(root);

        urls = foundURLS;

        return urls;
    }

    private void traverseNode(TreeNode given) {

        traverseNode(given.left);



        traverseNode(given.right);
    }

    // Make private later
    //int runCounter = 0;
    public String GetToken(String stream) {
        //runCounter += 1;
        //System.out.println("ran: " + runCounter);

        System.out.println(positionOfQuery + " " + stream.length());
        if (positionOfQuery > stream.length() - 1)
            return null;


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
        }
        else if (c.equals("|")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "|";
        }
        else if (c.equals("(")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return "(";
        }
        else if (c.equals(")")) {
            positionOfQuery++;
            while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                positionOfQuery++;
            }
            return ")";
        }
        else
        {
            StringBuilder currentWord = new StringBuilder();

            if (stream.charAt(positionOfQuery) == '"') {
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                while (!(stream.charAt(positionOfQuery) == '"'))
                {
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

                System.out.println("ARRIVEDDDDDDDDDD");
                while (stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }
                currentWord.append('"');
                positionOfQuery++;
            }

            else if (stream.charAt(positionOfQuery) == '!') {

                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                    positionOfQuery++;
                }

                // Structure as in !"hello", otherwise just !hello
                if (stream.charAt(positionOfQuery) == '"') {
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;

                    while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }

                    while (!(stream.charAt(positionOfQuery) == '"'))
                    {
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

                    System.out.println("ARRIVEDDDDDDDDDD");
                    while (stream.charAt(positionOfQuery) == ' ') {
                        positionOfQuery++;
                    }
                    currentWord.append('"');
                    positionOfQuery++;
                }
                else {
                    while (positionOfQuery < stream.length() &&  stream.charAt(positionOfQuery) != ' ') {
                        currentWord.append(stream.charAt(positionOfQuery));
                        positionOfQuery++;
                    }

                    // rewind if last character of a word is an operator
                    char lastChar = stream.charAt(positionOfQuery - 1);
                    if (isOperator(lastChar)){
                        currentWord.deleteCharAt(currentWord.length()-1);
                        positionOfQuery--;
                    }
                }



            }
            else
            {
                System.out.println("Should be here");
                currentWord.append(stream.charAt(positionOfQuery));
                positionOfQuery++;

                while (positionOfQuery < stream.length() && stream.charAt(positionOfQuery) != ' ') {

                    if (isOperator(stream.charAt(positionOfQuery)))
                    {
                        break;
                    }
                    currentWord.append(stream.charAt(positionOfQuery));
                    positionOfQuery++;
                    System.out.println(currentWord.length());
                    System.out.println(positionOfQuery);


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

            return currentWord.toString();
//            read until blank or operator;
//            rewind the stream one character if it was an operator
//            return a Token that contains a reference to the word;
        }
    }

    // make private later- used for testing
    public TreeNode parseQuery(String query)
    {
        String t = GetToken(query);
        System.out.println(t);
        if (t.equals("("))
        {
            TreeNode left = parseQuery(query); // query.substring(0, ?)
            String op = GetToken(query); // get the binary operator: AND or OR
            TreeNode right = parseQuery(query); // query.substring(?)
            GetToken(query); // read the remaining Right Parens

            TreeNode node = new TreeNode(op);
            node.left = left;
            node.right = right;
            return node;
        }
        else if (t.matches("[A-Za-z0-9]+"))//is word // not 100% sure this doesnt return a word

        {
            return new TreeNode(t);
            //return makeWord(t); // return a simple word as a query
        }
        else
        {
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

    // Intended to be used before parsing
    private boolean validQuery(String query)
    {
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
                if (parenthesisCount < 0) // When closing parenthesis before opening
                    return false;
            }
        }
        // If unequal open/close parenthesis or unequal quotation marks
        if (parenthesisCount != 0 || quotationCount % 2 == 1){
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

        while (token != null)
        {
            if (token.length() == 1 && isOperator(token.charAt(0)) )// length will never be null, checked before method call
            {
                if (isNotActive){
                    positionOfQuery = savedQueryIndex;
                    return false; // can not have operator or ! directly after !
                }
                operatorCount++;
            }
            else {
                char firstChar = token.charAt(0);
                if (firstChar == '"') {
                    wordCount++;
                } else if (firstChar == '!') { // He!!o will not be a word searched

                    if (token.length() == 1) {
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
        return operatorCount + 1 == wordCount;

    }

    /**
     * Method to reset position of query for testing
     *
     */
    public void resetPositionOfQuery(){
        positionOfQuery = 0;
    }

    private boolean isOperator(char c){
        return c == '(' || c == ')' || c == '!' || c == '&' || c == '|';
    }
}
