package assignment;

import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedList;

import static org.junit.Assert.assertEquals;

/*
 * Any comments and methods here are purely descriptions or suggestions.
 * This is your test file. Feel free to change this as much as you want.
 */

public class WebQueryEngineTest {

    // This will run ONCE before all other tests. It can be useful to setup up
    // global variables and anything needed for all of the tests.
    static WebQueryEngine testEngine;

    @BeforeAll
    public static void setupAll() {
        testEngine = new WebQueryEngine();
    }

    // This will run before EACH test.
    @BeforeEach
    public void setupEach() {

    }

    @Test
    public void testGetToken() {
        testEngine = new WebQueryEngine();

        Assert.assertEquals("hello", testEngine.GetToken("hello"));
        Assert.assertEquals(null, testEngine.GetToken("hello"));

        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(hello | cheese)"));
        Assert.assertEquals("hello", testEngine.GetToken("(hello | cheese)"));
        Assert.assertEquals("|", testEngine.GetToken("(hello | cheese)"));
        Assert.assertEquals("cheese", testEngine.GetToken("(hello | cheese)"));
        Assert.assertEquals(")", testEngine.GetToken("(hello | cheese)"));

        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("   (    hello    |    cheese   )    "));
        Assert.assertEquals("hello", testEngine.GetToken("   (    hello    |    cheese   )    "));
        Assert.assertEquals("|", testEngine.GetToken("   (    hello    |    cheese   )    "));
        Assert.assertEquals("cheese", testEngine.GetToken("   (    hello    |    cheese   )    "));
        Assert.assertEquals(")", testEngine.GetToken("   (    hello    |    cheese   )    "));
        Assert.assertEquals(null, testEngine.GetToken("   (    hello    |    cheese   )    "));

        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("cat", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("&", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("(", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("hello", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("|", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals("cheese", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals(")", testEngine.GetToken("(cat & (hello | cheese))"));
        Assert.assertEquals(")", testEngine.GetToken("(cat & (hello | cheese))"));


        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("cat", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("&", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("(", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("hello", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("|", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("cheese", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   cat    & (   hello    |    cheese    )   )"));

        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("\"cat\"", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("&", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("(", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("hello", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("|", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("cheese", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(null, testEngine.GetToken("(   \"cat\"    & (   hello    |    cheese    )   )"));

        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("!\"cat\"", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("&", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("(", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("hello", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("|", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals("cheese", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(")", testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));
        Assert.assertEquals(null, testEngine.GetToken("(   !\"cat\"    & (   hello    |    cheese    )   )"));


        testEngine.resetPositionOfQuery();

        Assert.assertEquals("(", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals("this", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals("|", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals("\"and the\"", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals(")", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals("&", testEngine.GetToken("(this | \"and the\")&\"go to\""));
        Assert.assertEquals("\"go to\"", testEngine.GetToken("(this | \"and the\")&\"go to\""));



    }

    @Test
    public void testParseQuery() {
        testEngine = new WebQueryEngine();

        TreeNode root = testEngine.parseQuery("hello");
        Assert.assertEquals("hello", root.toString());

        testEngine.resetPositionOfQuery();

        root = testEngine.parseQuery("(hello | cheese)");
        Assert.assertEquals("|", root.data);
        Assert.assertEquals("hello", root.left.data);
        Assert.assertEquals("cheese", root.right.data);

        testEngine.resetPositionOfQuery();

        root = testEngine.parseQuery("(cat & (hello | cheese))");
        Assert.assertEquals("&", root.data);
        Assert.assertEquals("cat", root.left.data);
        Assert.assertEquals("|", root.right.data);
        Assert.assertEquals("hello", root.right.left.data);
        Assert.assertEquals("cheese", root.right.right.data);




    }

    @Test
    public void testQuery(){
        try {
            testEngine = WebQueryEngine.fromIndex(
                    (WebIndex) Index.load("index.db"));
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println(e.getMessage());
        }

        HashSet<Page> allPages;

        allPages = (HashSet<Page>) testEngine.query("hello");

        allPages = (HashSet<Page>) testEngine.query("(hello | cheese)");

        allPages = (HashSet<Page>) testEngine.query("(cat & (hello | cheese))");

        allPages = (HashSet<Page>) testEngine.query("(   !\"cat\"    & (   hello    |    cheese    )   )");

        allPages = (HashSet<Page>) testEngine.query("\"\"");

        allPages = (HashSet<Page>) testEngine.query("\"hi\"\"hello\"");
        allPages = (HashSet<Page>) testEngine.query("\"hi\" \"hello\"");

        allPages = (HashSet<Page>) testEngine.query("\"hi\"hello");
        allPages = (HashSet<Page>) testEngine.query("hi hello");
        allPages = (HashSet<Page>) testEngine.query("hi hello bye");
        allPages = (HashSet<Page>) testEngine.query("hi \"hello\" bye");

        allPages = (HashSet<Page>) testEngine.query("hi !yes");
        allPages = (HashSet<Page>) testEngine.query("\"hi\" !yes");
        allPages = (HashSet<Page>) testEngine.query("\"hi\" &!yes");

        allPages = (HashSet<Page>) testEngine.query("\"and\" \"this\"");

        allPages = (HashSet<Page>) testEngine.query("(a & \" b b b\") |                  \t !c");
        allPages = (HashSet<Page>) testEngine.query("(\" a-'a \" & \" b b b\") |                  \t !c");
        //Assert.assertEquals("hello", root.toString());
    }

    @Test
    public void testValidQuery() {
        try {
            testEngine = WebQueryEngine.fromIndex(
                    (WebIndex) Index.load("index.db"));
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println(e.getMessage());
        }

        Assert.assertEquals(true, testEngine.validQuery("Hello"));
        Assert.assertEquals(true, testEngine.validQuery("\"Hello\""));

        // Character mash
        Assert.assertEquals(true, testEngine.validQuery("Hehd:''::??>><<asjidhj**-+kasdjias19028389235893465=-144-=12.,//..,/llo"));

        Assert.assertEquals(false, testEngine.validQuery("\"Hello"));
        Assert.assertEquals(false, testEngine.validQuery("Hello\""));


        Assert.assertEquals(true, testEngine.validQuery("(Hello | hello)"));
        Assert.assertEquals(true, testEngine.validQuery("((Hello | hello) | ((Hello | hello) | (Hello | ((Hello | hello) | (Hello | (Hello | hello))))))"));
        Assert.assertEquals(false, testEngine.validQuery("((Hello | hello) | ((Hello | hello) | (Hello | (!(Hello | hello) | (Hello | (Hello | hello))))))"));
        Assert.assertEquals(true, testEngine.validQuery("  (    Hello    |   Hello)  "   ));

        // Parenthesis tests
        Assert.assertEquals(false, testEngine.validQuery(")(Hello)"));
        Assert.assertEquals(false, testEngine.validQuery("(Hello"));
        Assert.assertEquals(false, testEngine.validQuery("Hello)"));
        Assert.assertEquals(false, testEngine.validQuery("(Hello)"));
        Assert.assertEquals(false, testEngine.validQuery("    )(     great |     (     great |     !great   )   )    " ));
        Assert.assertEquals(false, testEngine.validQuery("    (     !great |     (     !great |     !great  ( )   )    " ));

        // Operator/word tests
        Assert.assertEquals(false, testEngine.validQuery("(Hello | Hello Hello)"));
        Assert.assertEquals(false, testEngine.validQuery("(Hello | |)"));
        Assert.assertEquals(false, testEngine.validQuery("(Hello & &)"));
        Assert.assertEquals(false, testEngine.validQuery("Hello Hello"));
        Assert.assertEquals(false, testEngine.validQuery("!Hello Hello"));
        Assert.assertEquals(false, testEngine.validQuery("!Hello Hello"));
        Assert.assertEquals(false, testEngine.validQuery("\"Hello\" Hello"));
        Assert.assertEquals(false, testEngine.validQuery("!!"));
        Assert.assertEquals(false, testEngine.validQuery("!(great | great)"));

        // Series of valid queries with not operator
        Assert.assertEquals(true, testEngine.validQuery("(great | !great)"));
        Assert.assertEquals(true, testEngine.validQuery("(!great | !great)"));
        Assert.assertEquals(true, testEngine.validQuery("    (     great |     !great   )    " ));
        Assert.assertEquals(true, testEngine.validQuery("  (     !great   |    !great)   "));
        Assert.assertEquals(true, testEngine.validQuery("    (     great |     (     great |     !great   )   )    " ));
        Assert.assertEquals(true, testEngine.validQuery("    (     !great |     (     !great |     !great   )   )    " ));

        // Series of false queries with not operator
        Assert.assertEquals(false, testEngine.validQuery("!(Hello | hello)"));
        Assert.assertEquals(false, testEngine.validQuery("(Hello !| hello)"));
        //Assert.assertEquals(false, testEngine.validQuery("(Hello | hello!)")); no queries have punctuation afterwards
        Assert.assertEquals(false, testEngine.validQuery("(!great !| !great)"));

        Assert.assertEquals(true, testEngine.validQuery("(\"(Hello | hello)\" | ((Hello | hello) | (Hello | \"((Hello | hello) | (Hello | (Hello | hello)))\")))"));
        Assert.assertEquals(true, testEngine.validQuery("(!\"(Hello | hello)\" | ((Hello | hello) | (Hello | \"((Hello | hello) | (Hello | (Hello | hello)))\")))"));
        Assert.assertEquals(true, testEngine.validQuery("(!\"(Hello | hello)\" | ((Hello | hello) | (Hello | \"((Hello | hello) | (Hello | (Hello | hello)))\")))"));


        Assert.assertEquals(false , testEngine.validQuery("(!\"(Hello | hello) | \"((Hello | hello) | (Hello | \"((Hello | hello) | (Hello | (Hello | hello)))\")))"));

        Assert.assertEquals(true , testEngine.validQuery("((((In & !Springfield) | (they're | eating)) & \"the dogs\") | (the & people)) (\"that came\" | !in)"));

    }

}
