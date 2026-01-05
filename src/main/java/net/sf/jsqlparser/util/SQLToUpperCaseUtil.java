package net.sf.jsqlparser.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SQLToUpperCaseUtil {

    // Patterns for different database quoted identifiers
    private static final Pattern MYSQL_QUOTED_IDENTIFIER = Pattern.compile("`([^`]*)`");
    private static final Pattern SQLSERVER_QUOTED_IDENTIFIER = Pattern.compile("\\[([^\\]]*)\\]");
    private static final Pattern ORACLE_QUOTED_IDENTIFIER = Pattern.compile("\"([^\"]*)\"");
    
    // Pattern for single-quoted strings
    private static final Pattern SINGLE_QUOTED_STRING = Pattern.compile("'([^']|'')*'");
    
    // Pattern for Oracle q-quoted strings (q'[...]', q'{...}', q'\...\', etc.)
    private static final Pattern ORACLE_Q_QUOTED_STRING = Pattern.compile("q'([^\\w\\s])(.*?)\\1'", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    
    // Pattern for multi-line comments
    private static final Pattern MULTI_LINE_COMMENT = Pattern.compile("/\\*[\\s\\S]*?\\*/");
    
    // Pattern for single-line comments
    private static final Pattern SINGLE_LINE_COMMENT = Pattern.compile("--.*$", Pattern.MULTILINE);
    
    public enum DatabaseType {
        MYSQL, SQLSERVER, ORACLE
    }
    
    public static String convertToUpperCase(String sql, DatabaseType databaseType) {
        if (sql == null || sql.isEmpty()) {
            return sql;
        }
        
        List<PreservedElement> preservedElements = new ArrayList<>();
        
        // Step 1: Preserve multi-line comments
        Matcher multiLineMatcher = MULTI_LINE_COMMENT.matcher(sql);
        StringBuffer sb = new StringBuffer();
        while (multiLineMatcher.find()) {
            String comment = multiLineMatcher.group();
            String placeholder = "/*PRESERVED_COMMENT_" + preservedElements.size() + "*/";
            preservedElements.add(new PreservedElement(placeholder, comment));
            multiLineMatcher.appendReplacement(sb, Matcher.quoteReplacement(placeholder));
        }
        sql = multiLineMatcher.appendTail(sb).toString();
        
        // Step 2: Preserve single-line comments
        Matcher singleLineMatcher = SINGLE_LINE_COMMENT.matcher(sql);
        sb = new StringBuffer();
        while (singleLineMatcher.find()) {
            String comment = singleLineMatcher.group();
            String placeholder = "--PRESERVED_COMMENT_" + preservedElements.size();
            preservedElements.add(new PreservedElement(placeholder, comment));
            singleLineMatcher.appendReplacement(sb, Matcher.quoteReplacement(placeholder));
        }
        sql = singleLineMatcher.appendTail(sb).toString();
        
        // Step 3: Preserve Oracle q-quoted strings if database is Oracle
        if (databaseType == DatabaseType.ORACLE) {
            // Handle q-quoted strings with escaped delimiters
            Pattern qPattern = Pattern.compile("q'([^\\w\\s])(.*?)\\1'", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher qMatcher = qPattern.matcher(sql);
            StringBuffer sbQ = new StringBuffer();
            while (qMatcher.find()) {
                String original = qMatcher.group();
                String placeholder = "Q_PRESERVED_" + preservedElements.size();
                preservedElements.add(new PreservedElement(placeholder, original));
                qMatcher.appendReplacement(sbQ, Matcher.quoteReplacement(placeholder));
            }
            sql = qMatcher.appendTail(sbQ).toString();
        }
        
        // Step 4: Preserve quoted identifiers based on database type
        Pattern quotedPattern;
        switch (databaseType) {
            case MYSQL:
                quotedPattern = MYSQL_QUOTED_IDENTIFIER;
                break;
            case SQLSERVER:
                quotedPattern = SQLSERVER_QUOTED_IDENTIFIER;
                break;
            case ORACLE:
                quotedPattern = ORACLE_QUOTED_IDENTIFIER;
                break;
            default:
                quotedPattern = null;
        }
        
        if (quotedPattern != null) {
            Matcher quotedMatcher = quotedPattern.matcher(sql);
            sb = new StringBuffer();
            while (quotedMatcher.find()) {
                String quoted = quotedMatcher.group();
                String placeholder = "PRESERVED_IDENTIFIER_" + preservedElements.size();
                preservedElements.add(new PreservedElement(placeholder, quoted));
                quotedMatcher.appendReplacement(sb, Matcher.quoteReplacement(placeholder));
            }
            sql = quotedMatcher.appendTail(sb).toString();
        }
        
        // Step 5: Preserve single-quoted strings
        Matcher stringMatcher = SINGLE_QUOTED_STRING.matcher(sql);
        sb = new StringBuffer();
        while (stringMatcher.find()) {
            String string = stringMatcher.group();
            String placeholder = "'PRESERVED_STRING_" + preservedElements.size() + "'";
            preservedElements.add(new PreservedElement(placeholder, string));
            stringMatcher.appendReplacement(sb, Matcher.quoteReplacement(placeholder));
        }
        sql = stringMatcher.appendTail(sb).toString();
        
        // Step 6: Convert remaining text to uppercase
        sql = sql.toUpperCase();
        
        // Step 7: Restore preserved elements
        for (PreservedElement element : preservedElements) {
            sql = sql.replace(element.placeholder, element.original);
        }
        
        return sql;
    }
    
    private static class PreservedElement {
        String placeholder;
        String original;
        
        PreservedElement(String placeholder, String original) {
            this.placeholder = placeholder;
            this.original = original;
        }
    }
    
    // Test method
    public static void main(String[] args) {
        // Test Oracle q-quoted strings
        String oracleSql = "SELECT * FROM employees WHERE name = q'[O'Neil]' AND address = q'\\S Main St'";
        String upperOracle = convertToUpperCase(oracleSql, DatabaseType.ORACLE);
        System.out.println("Original Oracle SQL: " + oracleSql);
        System.out.println("Uppercase Oracle SQL: " + upperOracle);
        System.out.println();
        
        // Test MySQL quoted identifiers
        String mysqlSql = "SELECT `id`, `name` FROM `users` WHERE `age` > 18";
        String upperMysql = convertToUpperCase(mysqlSql, DatabaseType.MYSQL);
        System.out.println("Original MySQL SQL: " + mysqlSql);
        System.out.println("Uppercase MySQL SQL: " + upperMysql);
        System.out.println();
        
        // Test SQL Server quoted identifiers
        String sqlserverSql = "SELECT [ID], [Name] FROM [Users] WHERE [Age] > 18";
        String upperSqlserver = convertToUpperCase(sqlserverSql, DatabaseType.SQLSERVER);
        System.out.println("Original SQL Server SQL: " + sqlserverSql);
        System.out.println("Uppercase SQL Server SQL: " + upperSqlserver);
    }
}