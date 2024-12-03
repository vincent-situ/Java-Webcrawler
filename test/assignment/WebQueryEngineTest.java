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

    }

    @Test
    public void testParseQuery() {
        TreeNode root = testEngine.parseQuery("hello");


        Assert.assertEquals("hello", root.toString());
    }

    @Test
    public void testValidQuery() {

    }

}
