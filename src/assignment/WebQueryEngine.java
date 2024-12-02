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

    private LinkedList<Page> foundURLS = new LinkedList<>();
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

        // search using operators allowed?
        // "("
        // (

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

        if (!hasMatchingParentheses(query)) {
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
            if (query.charAt(i - 1) == ')' && query.charAt(i) == '(') {
                sb.append("&");
            }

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

    private String GetToken(String stream) {
        while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
            positionOfQuery++;
        }

        String c = stream.substring(positionOfQuery, positionOfQuery + 1); //first character in stream;

        if (c == "&") {
            positionOfQuery++;
            while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                positionOfQuery++;
            }
            return "&";
        }
        else if (c == "|") {
            positionOfQuery++;
            while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                positionOfQuery++;
            }
            return "|";
        }
        else if (c == "(") {
            positionOfQuery++;
            while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                positionOfQuery++;
            }
            return "(";
        }
        else if (c == ")") {
            positionOfQuery++;
            while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                positionOfQuery++;
            }
            return ")";
        }
        else
        {
            StringBuilder currentWord = new StringBuilder();

            if (stream.substring(positionOfQuery, positionOfQuery + 1).equals("\"")) {
                currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1));
                positionOfQuery++;

                while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                    positionOfQuery++;
                }

                while (currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1)).equals("\""))
                {
                    currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1));
                    positionOfQuery++;

                    while (stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                        positionOfQuery++;
                    }


                }

                currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1));
                currentWord.append("\"");
            }

            else
            {
                currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1));
                positionOfQuery++;

                while (!stream.substring(positionOfQuery, positionOfQuery + 1).equals(" ")) {
                    currentWord.append(stream.substring(positionOfQuery, positionOfQuery + 1));
                    positionOfQuery++;
                }
            }
//            read until blank or operator;
//            rewind the stream one character if it was an operator
//            return a Token that contains a reference to the word;
        }

        return "x";
    }


    private TreeNode parseQuery(String query)
    {
        String t = GetToken(query);
        if (t.equals("("))
        {
            TreeNode left = parseQuery(query.substring(0, positionOfQuery)); // query.substring(0, ?)
            //op = getOperator(); // get the binary operator: AND or OR
            TreeNode right = parseQuery(query.substring(positionOfQuery)); // query.substring(?)
            //op = getToken(); // read the remaining Right Parens

            //TreeNode node = new TreeNode(op);
//            node.left = left;
//            node.right = right;
//            return node;
        }
        else if (t.matches("[A-Za-z0-9]+"))
        {
            //return makeWord(t); // return a simple word as a query
        }
        else
        {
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

    private boolean hasMatchingParentheses(String query) {
        int count = 0;
        for (int i = 0; i < query.length(); i++) {
            if (query.charAt(i) == '(') {
                count++;
            }
            if (query.charAt(i) == ')') {
                count--;
            }
        }
        return count == 0;
    }

    private boolean isOperator(char c){
        if (c == '(' || c == ')' || c == '!' || c == '&' || c == '|') {
            return true;
        }
        return false;
    }

    private boolean containsWord(URL url, String word){
        // get pageinformation of url
        // if words.contains(word) return true

        return false;
    }
}
