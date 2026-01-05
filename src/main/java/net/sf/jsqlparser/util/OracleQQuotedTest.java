package net.sf.jsqlparser.util;

/**
 * Test class to demonstrate Oracle Q-quoted string issues
 * 
 * @author JSqlParser
 */
public class OracleQQuotedTest {
    
    public static void main(String[] args) {
        System.out.println("=== Oracle Q-quoted String Test ===");
        
        // Test cases for Oracle Q-quoted strings
        String[] testCases = {
            // Q-quoted with brackets
            "select q'[Hello World]' as greeting from dual",
            
            // Q-quoted with curly braces  
            "select q'{Hello World}' as greeting from dual",
            
            // Q-quoted with parentheses
            "select q'(Hello World)' as greeting from dual",
            
            // Q-quoted with angle brackets
            "select q'<Hello World>' as greeting from dual",
            
            // Q-quoted with pipes (most common)
            "select q'|Hello World|' as greeting from dual",
            
            // Q-quoted with embedded quotes
            "select q'[It''s a \"test\" string]' as greeting from dual",
            
            // Q-quoted with newlines
            "select q'[Line 1\nLine 2]' as greeting from dual",
            
            // Mixed with regular strings
            "select q'[Hello]' as col1, 'World' as col2 from dual",
            
            // Q-quoted in WHERE clause
            "select * from users where name = q'[John's Pizza]'",
            
            // Complex case with multiple Q-quoted strings
            "select q'[Start]', q'{Middle}', q'|End|' from dual"
        };
        
        for (int i = 0; i < testCases.length; i++) {
            String input = testCases[i];
            String result = SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE);
            
            System.out.println("\nTest " + (i + 1) + ":");
            System.out.println("Input:  " + input);
            System.out.println("Output: " + result);
            
            // Check if Q-quoted content is preserved
            if (result.contains("Q'[") || result.contains("Q'{") || result.contains("Q'(") || 
                result.contains("Q'<") || result.contains("Q'|")) {
                System.out.println("❌ Q-quoted strings not handled correctly");
            } else {
                System.out.println("✅ Q-quoted strings handled correctly");
            }
        }
    }
}