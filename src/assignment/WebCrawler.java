package assignment;

import java.io.*;
import java.net.*;
import java.util.*;

import org.attoparser.simple.*;
import org.attoparser.config.ParseConfiguration;

/**
 * The entry-point for WebCrawler; takes in a list of URLs to start crawling from and saves an index
 * to index.db.
 */
public class WebCrawler {
    /**
     * The WebCrawler's main method starts crawling a set of pages.  You can change this method as
     * you see fit, as long as it takes URLs as inputs and saves an Index at "index.db".
     */
    private static URL lastUrl; //** for CrawlingMarkupHandler to access
    private static HashSet<URL> visited = new HashSet<>();

    public static void main(String[] args) {
        // Basic usage information
        if (args.length == 0) {
            System.err.println("Error: No URLs specified.");
            System.exit(1);
        }

        // We'll throw all of the args into a queue for processing.
        Queue<URL> remaining = new LinkedList<>();

        for (String url : args) {
            try {
                remaining.add(new URL(url));
            } catch (MalformedURLException e) {
                // Throw this one out!
                System.err.printf("Error: URL '%s' was malformed and will be ignored!%n", url);
            }
        }

        // Create a parser from the attoparser library, and our handler for markup.
        ISimpleMarkupParser parser = new SimpleMarkupParser(ParseConfiguration.htmlConfiguration());
        CrawlingMarkupHandler handler = new CrawlingMarkupHandler();

        // Try to start crawling, adding new URLS as we see them.
        int count = 0;
        try {

            while (!remaining.isEmpty()) {
                // Parse the next URL's page

                if(!remaining.peek().toString().endsWith("html")){
                    remaining.poll();
                    continue;
                }

                lastUrl = remaining.peek();
                handler.setURL(lastUrl);
                //System.out.println(remaining.peek());

                parser.parse(new InputStreamReader(remaining.poll().openStream()), handler);

                for (URL currentUrl : handler.newURLs()) {
                    if (visited.add(currentUrl)) {
                        remaining.add(currentUrl);
                    }
                }

                count++;

            }

            System.out.println(count);

            WebIndex index = (WebIndex) handler.getIndex();

            System.out.println(index.wordToID.size());
            System.out.println(index.IDToWordPositions.size() + "AAAAAAAAAA");
            System.out.println(index.IDToWordPositions.get(1).size() + "AAAAAAAAAA");

            System.out.println(index.IDtoPage.size());
            System.out.println(index.IDToWords.size());
            System.out.println(index.allURLS.size());


            for (int i = 1; i < 92; i++)
            {
                System.err.println("Index" + i);
                System.err.println(index.IDToWordPositions.get(i).size());
            }

            handler.getIndex().save("index.db");
        } catch (Exception e) {
            // Bad exception handling :(
            System.err.println("Error: Index generation failed!");
            e.printStackTrace();
            System.exit(1);
        }

    }

    public static URL getLastUrl() //**
    {
        return lastUrl;
    }
}
