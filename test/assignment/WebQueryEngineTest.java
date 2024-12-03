package assignment;

import org.junit.Assert;
import org.junit.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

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
    public void testQuery() {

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
    }

    @Test
    public void testParseQuery() {
        testEngine = new WebQueryEngine();

        TreeNode root = testEngine.parseQuery("hello");


        Assert.assertEquals("hello", root.toString());
    }

    @Test
    public void testValidQuery() {

    }

}
