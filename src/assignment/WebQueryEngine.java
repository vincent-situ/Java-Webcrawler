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
        String tokens[] = query.split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < tokens.length-1; i++) {
            sb.append(tokens[i]);
            if (!isOperator(tokens[i].charAt(tokens[i].length()-1)) &&
                    !isOperator(tokens[i+1].charAt(0))){
                sb.append(" ");
            }
        }
        sb.append(tokens[tokens.length-1]);

        if(query.isEmpty()) { //if query empty, return all or return none?
            for(PageInformation info: idx.getPages()){
                for (URL u: info.getCurrentFoundURLS()) {
                    urls.add(new Page(u));
                }
            }
            return urls;
        }

        boolean noWords = true;
        for (int i = 0; i < sb.length(); i++) {
            if(!isOperator(sb.charAt(i))){
                noWords = false;
                break;
            }
        }

        if(noWords){ //if query only contains operators (no words) reutrn all or return none?
            for(PageInformation info: idx.getPages()){
                for (URL u: info.getCurrentFoundURLS()) {
                    urls.add(new Page(u));
                }
            }
            return urls;
        }

        // add implicit ands
        //negative queries
        //parse tree

        
        return urls;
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
