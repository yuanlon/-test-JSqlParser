package net.sf.jsqlparser.util;

/**
 * Comprehensive test for Oracle Q-quoted strings edge cases
 * 
 * @author JSqlParser
 */
public class OracleQQuotedEdgeCasesTest {
    
    public static void main(String[] args) {
        System.out.println("=== Oracle Q-quoted Strings Edge Cases Test ===");
        
        int testsPassed = 0;
        int testsTotal = 0;
        
        // Test cases for edge cases
        String[] inputs = {
            // Mixed case Q
            "select Q'[Hello]' from dual",
            "select q'[Hello]' from dual",
            
            // Different delimiters
            "select q'(Hello)' from dual",
            "select q'{Hello}' from dual",
            "select q'<Hello>' from dual",
            "select q'|Hello|' from dual",
            
            // Nested paired delimiters
            "select q'[Hello [World]]' from dual",
            "select q'{Hello {World}}' from dual",
            "select q'(Hello (World))' from dual",
            "select q'<Hello <World>>' from dual",
            
            // Single character delimiters (not paired)
            "select q'#Hello#' from dual",
            "select q'@Hello@' from dual",
            "select q'!Hello!' from dual",
            
            // Mixed with regular strings
            "select 'normal', q'[q-quoted]' from dual",
            "select q'[q-quoted]', 'normal' from dual",
            
            // In WHERE clauses
            "select * from users where name = q'[John''s Pizza]'",
            "select * from products where description = q'{Item: \"Special\"}'",
            
            // Mixed with quoted identifiers
            "select \"Column\" from \"Table\" where value = q'[test]'",
            
            // With comments
            "select q'[hello]' -- Q-quoted string\nfrom dual",
            "select q'[hello]' /* Q-quoted string */ from dual",
            
            // Empty Q-quoted strings
            "select q'[]' from dual",
            "select q'{}' from dual",
            "select q'||' from dual",
            
            // Complex content
            "select q'[Line 1\nLine 2\nLine 3]' from dual",
            "select q'{Special chars: !@#$%^&*()}' from dual",
            
            // Multiple Q-quoted strings
            "select q'[first]', q'{second}', q'|third|' from dual",
            
            // Q-quoted in subqueries
            "select * from (select q'[test]' as col from dual) t",
            
            // Q-quoted with functions
            "select upper(q'[hello]') from dual",
            "select concat(q'[hello]', q'[world]') from dual",
            
            // Edge case: Q without quote (should not be treated as Q-quoted)
            "select q, 'test' from dual",
            
            // Edge case: Q followed by something other than quote
            "select q(123) from dual",
            
            // Edge case: Incomplete Q-quoted (should not match)
            "select q'[incomplete from dual"
        };
        
        String[] expected = {
            "SELECT Q'[Hello]' FROM DUAL",
            "SELECT q'[Hello]' FROM DUAL",
            
            "SELECT q'(Hello)' FROM DUAL",
            "SELECT q'{Hello}' FROM DUAL",
            "SELECT q'<Hello>' FROM DUAL",
            "SELECT q'|Hello|' FROM DUAL",
            
            "SELECT q'[Hello [World]]' FROM DUAL",
            "SELECT q'{Hello {World}}' FROM DUAL",
            "SELECT q'(Hello (World))' FROM DUAL",
            "SELECT q'<Hello <World>>' FROM DUAL",
            
            "SELECT q'#Hello#' FROM DUAL",
            "SELECT q'@Hello@' FROM DUAL",
            "SELECT q'!Hello!' FROM DUAL",
            
            "SELECT 'normal', q'[q-quoted]' FROM DUAL",
            "SELECT q'[q-quoted]', 'normal' FROM DUAL",
            
            "SELECT * FROM USERS WHERE NAME = q'[John''s Pizza]'",
            "SELECT * FROM PRODUCTS WHERE DESCRIPTION = q'{Item: \"Special\"}'",
            
            "SELECT \"Column\" FROM \"Table\" WHERE VALUE = q'[test]'",
            
            "SELECT q'[hello]' -- Q-quoted string\nFROM DUAL",
            "SELECT q'[hello]' /* Q-quoted string */ FROM DUAL",
            
            "SELECT q'[]' FROM DUAL",
            "SELECT q'{}' FROM DUAL",
            "SELECT q'||' FROM DUAL",
            
            "SELECT q'[Line 1\nLine 2\nLine 3]' FROM DUAL",
            "SELECT q'{Special chars: !@#$%^&*()}' FROM DUAL",
            
            "SELECT q'[first]', q'{second}', q'|third|' FROM DUAL",
            
            "SELECT * FROM (SELECT q'[test]' AS COL FROM DUAL) T",
            
            "SELECT UPPER(q'[hello]') FROM DUAL",
            "SELECT CONCAT(q'[hello]', q'[world]') FROM DUAL",
            
            "SELECT Q, 'test' FROM DUAL",
            
            "SELECT Q(123) FROM DUAL",
            
            "SELECT Q'[INCOMPLETE FROM DUAL"
        };
        
        for (int i = 0; i < inputs.length; i++) {
            testsTotal++;
            String input = inputs[i];
            String expectedResult = expected[i];
            String actual = SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE);
            
            System.out.println("\nTest " + (i + 1) + ":");
            System.out.println("Input:    " + input);
            System.out.println("Expected: " + expectedResult);
            System.out.println("Actual:   " + actual);
            
            if (expectedResult.equals(actual)) {
                testsPassed++;
                System.out.println("✅ PASSED");
            } else {
                System.out.println("❌ FAILED");
            }
        }
        
        System.out.println("\n=== Test Summary ===");
        System.out.println("Tests passed: " + testsPassed + "/" + testsTotal);
        
        if (testsPassed == testsTotal) {
            System.out.println("✅ All edge case tests passed!");
        } else {
            System.out.println("❌ Some edge case tests failed!");
        }
    }
}