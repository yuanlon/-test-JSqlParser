package net.sf.jsqlparser.util;

/**
 * Simple test runner for SqlUpperCaseUtil without JUnit dependency
 * 
 * @author JSqlParser
 */
public class SqlUpperCaseUtilSimpleTest {
    
    private static int testsPassed = 0;
    private static int testsTotal = 0;
    
    public static void main(String[] args) {
        System.out.println("=== SqlUpperCaseUtil Simple Test Runner ===");
        
        // Run all tests
        testBasicConversion();
        testOracleQuotedIdentifiers();
        testMySQLQuotedIdentifiers();
        testSQLServerQuotedIdentifiers();
        testCommentsPreservation();
        testStringLiterals();
        testErrorHandling();
        testEdgeCases();
        
        // Print summary
        System.out.println("\n=== Test Summary ===");
        System.out.println("Tests passed: " + testsPassed + "/" + testsTotal);
        
        if (testsPassed == testsTotal) {
            System.out.println("✅ All tests passed!");
            System.exit(0);
        } else {
            System.out.println("❌ Some tests failed!");
            System.exit(1);
        }
    }
    
    private static void assertEquals(String expected, String actual, String testName) {
        testsTotal++;
        if (expected == null && actual == null) {
            testsPassed++;
            System.out.println("✅ " + testName);
        } else if (expected != null && expected.equals(actual)) {
            testsPassed++;
            System.out.println("✅ " + testName);
        } else {
            System.out.println("❌ " + testName);
            System.out.println("  Expected: " + expected);
            System.out.println("  Actual:   " + actual);
        }
    }
    
    private static void assertNull(String actual, String testName) {
        testsTotal++;
        if (actual == null) {
            testsPassed++;
            System.out.println("✅ " + testName);
        } else {
            System.out.println("❌ " + testName);
            System.out.println("  Expected: null");
            System.out.println("  Actual:   " + actual);
        }
    }
    
    private static void assertThrows(Runnable testCode, String testName) {
        testsTotal++;
        try {
            testCode.run();
            System.out.println("❌ " + testName + " (expected exception but none was thrown)");
        } catch (Exception e) {
            testsPassed++;
            System.out.println("✅ " + testName + " (correctly threw " + e.getClass().getSimpleName() + ")");
        }
    }
    
    private static void testBasicConversion() {
        System.out.println("\n--- Basic Conversion Tests ---");
        String input = "select id, name, email from users where status = 'active'";
        String expected = "SELECT ID, NAME, EMAIL FROM USERS WHERE STATUS = 'active'";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Basic SQL conversion");
    }
    
    private static void testOracleQuotedIdentifiers() {
        System.out.println("\n--- Oracle Quoted Identifiers Tests ---");
        String input = "select * from \"MyTable\" where \"MyColumn\" = 'value'";
        String expected = "SELECT * FROM \"MyTable\" WHERE \"MyColumn\" = 'value'";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Oracle quoted identifiers");
    }
    
    private static void testMySQLQuotedIdentifiers() {
        System.out.println("\n--- MySQL Quoted Identifiers Tests ---");
        String input = "select * from `my_table` where `my_column` = 'value'";
        String expected = "SELECT * FROM `my_table` WHERE `my_column` = 'value'";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_MYSQL), "MySQL quoted identifiers");
    }
    
    private static void testSQLServerQuotedIdentifiers() {
        System.out.println("\n--- SQL Server Quoted Identifiers Tests ---");
        String input = "select * from [MyTable] where [MyColumn] = 'value'";
        String expected = "SELECT * FROM [MyTable] WHERE [MyColumn] = 'value'";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_SQLSERVER), "SQL Server quoted identifiers");
    }
    
    private static void testCommentsPreservation() {
        System.out.println("\n--- Comments Preservation Tests ---");
        String input = "select name -- customer name\nfrom users /* user table */ where id = 1";
        String expected = "SELECT NAME -- customer name\nFROM USERS /* user table */ WHERE ID = 1";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Comments preservation");
    }
    
    private static void testStringLiterals() {
        System.out.println("\n--- String Literals Tests ---");
        String input = "select * from users where name = 'John''s Pizza' and type = 'restaurant'";
        String expected = "SELECT * FROM USERS WHERE NAME = 'John''s Pizza' AND TYPE = 'restaurant'";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE), "String literals with quotes");
        
        // Test Oracle Q-quoted strings
        String qInput = "select q'[John''s Pizza]' as name from users";
        String qExpected = "SELECT q'[John''s Pizza]' AS NAME FROM USERS";
        assertEquals(qExpected, SqlUpperCaseUtil.toUpperCase(qInput, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Oracle Q-quoted strings");
        
        String qInput2 = "select q'{Hello World}' as greeting from dual";
        String qExpected2 = "SELECT q'{Hello World}' AS GREETING FROM DUAL";
        assertEquals(qExpected2, SqlUpperCaseUtil.toUpperCase(qInput2, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Oracle Q-quoted with braces");
    }
    
    private static void testErrorHandling() {
        System.out.println("\n--- Error Handling Tests ---");
        
        assertThrows(() -> {
            SqlUpperCaseUtil.toUpperCase("select * from users", "INVALID_DB");
        }, "Invalid database type");
        
        assertThrows(() -> {
            SqlUpperCaseUtil.toUpperCase("select * from users", null);
        }, "Null database type");
    }
    
    private static void testEdgeCases() {
        System.out.println("\n--- Edge Cases Tests ---");
        assertNull(SqlUpperCaseUtil.toUpperCase(null, SqlUpperCaseUtil.DB_TYPE_ORACLE), "Null SQL input");
        assertEquals("", SqlUpperCaseUtil.toUpperCase("", SqlUpperCaseUtil.DB_TYPE_ORACLE), "Empty string");
        assertEquals("   ", SqlUpperCaseUtil.toUpperCase("   ", SqlUpperCaseUtil.DB_TYPE_ORACLE), "Whitespace only");
        
        // Test case insensitive database types
        String input = "select * from users";
        String expected = "SELECT * FROM USERS";
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "oracle"), "Lowercase database type");
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "Oracle"), "Mixed case database type");
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "ORACLE"), "Uppercase database type");
    }
}