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
     * The WebCrawler's main method starts crawling a set of pages. You can change this method as
     * you see fit, as long as it takes URLs as inputs and saves an Index at "index.db".
     */
    private static URL lastUrl; // Stores the last URL being processed for use in the CrawlingMarkupHandler
    private static HashSet<URL> visited = new HashSet<>(); // Keeps track of already visited URLs to avoid duplicates

    public static void main(String[] args) {
        // Basic usage information
        if (args.length == 0) {
            // If no URLs are provided as input, display an error message and terminate the program
            System.err.println("Error: No URLs specified.");
            System.exit(1);
        }

        // Queue to store URLs remaining to be processed
        Queue<URL> remaining = new LinkedList<>();

        // Convert each argument to a URL and add it to the queue
        for (String url : args) {
            try {
                remaining.add(new URL(url));
            } catch (MalformedURLException e) {
                // Ignore malformed URLs and display an error message for each one
                System.err.printf("Error: URL '%s' was malformed and will be ignored!%n", url);
            }
        }

        // Create a parser from the attoparser library and initialize the handler for markup
        ISimpleMarkupParser parser = new SimpleMarkupParser(ParseConfiguration.htmlConfiguration());
        CrawlingMarkupHandler handler = new CrawlingMarkupHandler();

        // Try to start crawling, adding new URLs as they are discovered
        try {
            while (!remaining.isEmpty()) {
                // Skip non-HTML URLs to ensure we only process relevant content
                if (!remaining.peek().toString().endsWith("html") && !remaining.peek().toString().endsWith("htm") && !remaining.peek().toString().endsWith("txt")) {
                    remaining.poll();
                    continue;
                }

                // Retrieve the next URL and set it for the handler
                lastUrl = remaining.peek();
                handler.setURL(lastUrl);

//                System.out.println("Parsing " + lastUrl);

                // Parse the content of the current URL using the parser
                parser.parse(new InputStreamReader(remaining.poll().openStream()), handler);

                // Add newly discovered URLs to the queue if they haven't been visited yet
                for (URL currentUrl : handler.newURLs()) {
                    if (visited.add(currentUrl)) { // Add only if it's not already in the visited set
                        remaining.add(currentUrl);
                    }
                }
            }

            // Save the index to the specified file after crawling is complete
            handler.getIndex().save("index.db");
        } catch (Exception e) {
            // Generic exception handling; logs the error and terminates the program
            System.err.println("Error: Index generation failed!");
            e.printStackTrace();
            System.exit(1);
        }
    }
}
