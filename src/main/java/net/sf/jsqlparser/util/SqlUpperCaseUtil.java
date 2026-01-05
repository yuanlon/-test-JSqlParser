/*-
 * #%L
 * JSQLParser library
 * %%
 * Copyright (C) 2004 - 2025 JSQLParser
 * %%
 * Dual licensed under GNU LGPL 2.1 or Apache License 2.0
 * #L%
 */
package net.sf.jsqlparser.util;

import java.util.regex.Pattern;

/**
 * Utility class to convert SQL statements to uppercase while preserving:
 * - Quoted identifiers (table names, column names, etc.)
 * - String literals
 * - Comments
 * - Escape characters
 * - Oracle Q-quoted strings (q'[]', q'{}', q'()', q'<>', q'||', etc.)
 * 
 * Supports Oracle, MySQL, and SQLServer database types.
 * 
 * Oracle Q-quoted strings are special string literals that use the format:
 * q'<delimiter>content<delimiter>' where delimiter can be:
 * - Paired: [], {}, (), <>
 * - Single character: |, #, @, !, etc.
 * 
 * Examples:
 * - q'[Hello World]' → q'[Hello World]' (preserved as-is)
 * - q'{It''s a "test"}' → q'{It''s a "test"}' (preserved as-is)
 * - q'[incomplete → Q'[INCOMPLETE (incomplete Q-quoted converted to uppercase)
 *
 * @author JSQLParser
 */
public final class SqlUpperCaseUtil {

    private static final String NOT_SUPPORTED_YET = "Not supported yet.";

    // Database type constants
    public static final String DB_TYPE_ORACLE = "ORACLE";
    public static final String DB_TYPE_MYSQL = "MYSQL";
    public static final String DB_TYPE_SQLSERVER = "SQLSERVER";

    // Quote characters for different databases
    private static final char ORACLE_QUOTE = '"';
    private static final char MYSQL_QUOTE = '`';
    private static final char SQLSERVER_QUOTE = '['; // SQL Server uses [ and ]
    private static final char SQLSERVER_QUOTE_END = ']';

    // String quote characters
    private static final char SINGLE_QUOTE = '\'';
    private static final char DOUBLE_QUOTE = '"';

    // Comment patterns
    private static final Pattern LINE_COMMENT_PATTERN = Pattern.compile("^\\s*--.*$", Pattern.MULTILINE);
    private static final Pattern BLOCK_COMMENT_PATTERN = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);

    private SqlUpperCaseUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts SQL statement to uppercase based on database type.
     * 
     * @param sql The SQL statement to convert
     * @param dbType The database type (ORACLE, MYSQL, SQLSERVER)
     * @return The uppercase SQL statement
     * @throws IllegalArgumentException if dbType is not supported
     */
    public static String toUpperCase(String sql, String dbType) {
        if (sql == null || sql.trim().isEmpty()) {
            return sql;
        }

        if (dbType == null) {
            throw new IllegalArgumentException("Database type cannot be null");
        }

        String normalizedDbType = dbType.toUpperCase();
        switch (normalizedDbType) {
            case DB_TYPE_ORACLE:
                return convertToUpperCaseOracle(sql);
            case DB_TYPE_MYSQL:
                return convertToUpperCaseMySQL(sql);
            case DB_TYPE_SQLSERVER:
                return convertToUpperCaseSqlServer(sql);
            default:
                throw new IllegalArgumentException("Unsupported database type: " + dbType);
        }
    }

    /**
     * Converts SQL statement to uppercase for Oracle database.
     * Preserves double-quoted identifiers and Q-quoted strings.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String convertToUpperCaseOracle(String sql) {
        return convertToUpperCaseOracleWithQStrings(sql);
    }

    /**
     * Enhanced Oracle conversion that handles Q-quoted strings.
     * Q-quoted strings in Oracle use format: q'<delimiter>content<delimiter>'
     * where delimiter can be: [], {}, (), <>, ||, or any single character
     * 
     * This method handles both complete and incomplete Q-quoted strings:
     * - Complete: q'[Hello]' → q'[Hello]' (preserved as-is)
     * - Incomplete: q'[incomplete → Q'[INCOMPLETE (converted to uppercase)
     * 
     * The algorithm uses a state machine to track different SQL contexts and
     * ensures proper handling of nested structures and edge cases.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    private static String convertToUpperCaseOracleWithQStrings(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return sql;
        }

        StringBuilder result = new StringBuilder();
        int length = sql.length();
        boolean inQuotedIdentifier = false;
        boolean inSingleQuoteString = false;
        boolean inDoubleQuoteString = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inQQuotedString = false;
        boolean escapeNext = false;
        char qQuoteDelimiter = 0;
        char qQuoteEndDelimiter = 0;
        
        for (int i = 0; i < length; i++) {
            char currentChar = sql.charAt(i);
            char nextChar = (i + 1 < length) ? sql.charAt(i + 1) : '\0';
            char prevChar = (i > 0) ? sql.charAt(i - 1) : '\0';

            // Handle escape sequences
            if (escapeNext) {
                result.append(currentChar);
                escapeNext = false;
                continue;
            }

            // Handle escape character
            if (currentChar == '\\' && !inLineComment && !inBlockComment && !inQQuotedString) {
                result.append(currentChar);
                escapeNext = true;
                continue;
            }

            // Handle Q-quoted strings (Oracle specific)
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && 
                !inLineComment && !inBlockComment && !inQQuotedString) {
                
                // Check for Q-quoted string start: q' or Q'
                if ((currentChar == 'q' || currentChar == 'Q') && nextChar == '\'') {
                    // Look ahead to find the delimiter
                    if (i + 2 < length) {
                        char delimiter = sql.charAt(i + 2);
                        char endDelimiter = delimiter;
                        
                        // Handle paired delimiters: [], {}, (), <>
                        switch (delimiter) {
                            case '[':
                                endDelimiter = ']';
                                break;
                            case '{':
                                endDelimiter = '}';
                                break;
                            case '(':
                                endDelimiter = ')';
                                break;
                            case '<':
                                endDelimiter = '>';
                                break;
                            // Single character delimiters like |, #, @, etc.
                            default:
                                // Single character delimiter
                                break;
                        }
                        
                        // Find the matching end delimiter
                        int endPos = findQQuoteEnd(sql, i + 3, delimiter, endDelimiter);
                        if (endPos != -1 && endPos + 1 < length && sql.charAt(endPos + 1) == '\'') {
                            // Found valid Q-quoted string
                            inQQuotedString = true;
                            qQuoteDelimiter = delimiter;
                            qQuoteEndDelimiter = endDelimiter;
                            
                            // Append the q' or Q' part (convert Q to uppercase)
                            result.append(currentChar == 'Q' ? 'Q' : 'q');
                            result.append('\'');
                            result.append(delimiter);
                            
                            // Skip to after the delimiter
                            i += 2;
                            continue;
                        } else {
                            // Incomplete Q-quoted string - treat as regular SQL and convert to uppercase
                            result.append(Character.toUpperCase(currentChar));
                            // Process the quote and content as regular SQL that should be uppercased
                            i++; // Move to the quote character
                            if (i < length) {
                                result.append(sql.charAt(i)); // Append the quote as-is
                                // Process remaining characters as regular SQL (convert to uppercase)
                                i++;
                                while (i < length) {
                                    char ch = sql.charAt(i);
                                    if (ch == '\'') {
                                        // Found closing quote - treat as end of string
                                        result.append(ch);
                                        break;
                                    } else {
                                        // Convert to uppercase as regular SQL content
                                        result.append(Character.toUpperCase(ch));
                                    }
                                    i++;
                                }
                                continue;
                            }
                        }
                    } else {
                        // Not enough characters for a valid Q-quoted string - convert q and continue
                        result.append(Character.toUpperCase(currentChar));
                        continue;
                    }
                }
            }
            
            // Handle end of Q-quoted string
            if (inQQuotedString && currentChar == qQuoteEndDelimiter) {
                // Check if this is followed by the closing quote
                if (i + 1 < length && sql.charAt(i + 1) == '\'') {
                    inQQuotedString = false;
                    result.append(currentChar);
                    result.append('\'');
                    i++; // Skip the closing quote
                    continue;
                }
            }
            
            if (inQQuotedString) {
                result.append(currentChar);
                continue;
            }

            // Handle block comments
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && !inLineComment) {
                if (currentChar == '/' && nextChar == '*') {
                    inBlockComment = true;
                    result.append(currentChar);
                    continue;
                } else if (currentChar == '*' && nextChar == '/' && inBlockComment) {
                    inBlockComment = false;
                    result.append(currentChar).append(nextChar);
                    i++; // Skip next character
                    continue;
                }
            }
            
            if (inBlockComment) {
                result.append(currentChar);
                continue;
            }

            // Handle line comments
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && !inBlockComment) {
                if (currentChar == '-' && nextChar == '-') {
                    inLineComment = true;
                    result.append(currentChar).append(nextChar);
                    i++; // Skip next character
                    continue;
                } else if (currentChar == '\n' && inLineComment) {
                    inLineComment = false;
                }
            }
            
            if (inLineComment) {
                result.append(currentChar);
                continue;
            }

            // Handle quoted identifiers (Oracle uses double quotes)
            if (!inSingleQuoteString && !inDoubleQuoteString && !inBlockComment && !inLineComment) {
                if (currentChar == ORACLE_QUOTE) {
                    inQuotedIdentifier = !inQuotedIdentifier;
                    result.append(currentChar);
                    continue;
                }
            }

            // Handle string literals
            if (!inQuotedIdentifier) {
                if (currentChar == SINGLE_QUOTE) {
                    inSingleQuoteString = !inSingleQuoteString;
                    result.append(currentChar);
                    continue;
                } else if (currentChar == DOUBLE_QUOTE && !inQuotedIdentifier) {
                    // Only treat double quote as string if it's not the identifier quote
                    inDoubleQuoteString = !inDoubleQuoteString;
                    result.append(currentChar);
                    continue;
                }
            }

            // Convert to uppercase if not in any special context
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && !inQQuotedString) {
                result.append(Character.toUpperCase(currentChar));
            } else {
                result.append(currentChar);
            }
        }

        return result.toString();
    }

    /**
     * Find the end position of a Q-quoted string delimiter.
     * 
     * @param sql The SQL string
     * @param startPos Starting position after the opening delimiter
     * @param delimiter The opening delimiter character
     * @param endDelimiter The closing delimiter character
     * @return Position of the closing delimiter, or -1 if not found
     */
    private static int findQQuoteEnd(String sql, int startPos, char delimiter, char endDelimiter) {
        int depth = 1; // For nested paired delimiters
        boolean inEscape = false;
        
        for (int i = startPos; i < sql.length(); i++) {
            char currentChar = sql.charAt(i);
            
            if (inEscape) {
                inEscape = false;
                continue;
            }
            
            if (currentChar == '\\') {
                inEscape = true;
                continue;
            }
            
            if (delimiter == endDelimiter) {
                // Single character delimiter
                if (currentChar == delimiter) {
                    return i;
                }
            } else {
                // Paired delimiters like [], {}, (), <>
                if (currentChar == delimiter) {
                    depth++;
                } else if (currentChar == endDelimiter) {
                    depth--;
                    if (depth == 0) {
                        return i;
                    }
                }
            }
        }
        
        return -1; // Not found
    }

    /**
     * Converts SQL statement to uppercase for MySQL database.
     * Preserves backtick-quoted identifiers.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String convertToUpperCaseMySQL(String sql) {
        return convertToUpperCase(sql, MYSQL_QUOTE, MYSQL_QUOTE);
    }

    /**
     * Converts SQL statement to uppercase for SQLServer database.
     * Preserves square bracket-quoted identifiers.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String convertToUpperCaseSqlServer(String sql) {
        return convertToUpperCase(sql, SQLSERVER_QUOTE, SQLSERVER_QUOTE_END);
    }

    /**
     * Core method to convert SQL to uppercase while preserving quoted identifiers,
     * strings, and comments.
     * 
     * @param sql The SQL statement to convert
     * @param quoteChar The quote character for identifiers
     * @param quoteEndChar The end quote character (may be same as quoteChar)
     * @return The uppercase SQL statement
     */
    private static String convertToUpperCase(String sql, char quoteChar, char quoteEndChar) {
        if (sql == null || sql.trim().isEmpty()) {
            return sql;
        }

        StringBuilder result = new StringBuilder();
        int length = sql.length();
        boolean inQuotedIdentifier = false;
        boolean inSingleQuoteString = false;
        boolean inDoubleQuoteString = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean escapeNext = false;
        
        for (int i = 0; i < length; i++) {
            char currentChar = sql.charAt(i);
            char nextChar = (i + 1 < length) ? sql.charAt(i + 1) : '\0';

            // Handle escape sequences
            if (escapeNext) {
                result.append(currentChar);
                escapeNext = false;
                continue;
            }

            // Handle escape character
            if (currentChar == '\\' && !inLineComment && !inBlockComment) {
                result.append(currentChar);
                escapeNext = true;
                continue;
            }

            // Handle block comments
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && !inLineComment) {
                if (currentChar == '/' && nextChar == '*') {
                    inBlockComment = true;
                    result.append(currentChar);
                    continue;
                } else if (currentChar == '*' && nextChar == '/' && inBlockComment) {
                    inBlockComment = false;
                    result.append(currentChar).append(nextChar);
                    i++; // Skip next character
                    continue;
                }
            }
            
            if (inBlockComment) {
                result.append(currentChar);
                continue;
            }

            // Handle line comments
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString && !inBlockComment) {
                if (currentChar == '-' && nextChar == '-') {
                    inLineComment = true;
                    result.append(currentChar).append(nextChar);
                    i++; // Skip next character
                    continue;
                } else if (currentChar == '\n' && inLineComment) {
                    inLineComment = false;
                }
            }
            
            if (inLineComment) {
                result.append(currentChar);
                continue;
            }

            // Handle quoted identifiers
            if (!inSingleQuoteString && !inDoubleQuoteString) {
                if (quoteChar == quoteEndChar) {
                    // Same start and end quote character (Oracle, MySQL style)
                    if (currentChar == quoteChar) {
                        inQuotedIdentifier = !inQuotedIdentifier;
                        result.append(currentChar);
                        continue;
                    }
                } else {
                    // Different start and end quote character (SQL Server style)
                    if (currentChar == quoteChar) {
                        inQuotedIdentifier = true;
                        result.append(currentChar);
                        continue;
                    } else if (currentChar == quoteEndChar && inQuotedIdentifier) {
                        inQuotedIdentifier = false;
                        result.append(currentChar);
                        continue;
                    }
                }
            }

            // Handle string literals
            if (!inQuotedIdentifier) {
                if (currentChar == SINGLE_QUOTE) {
                    inSingleQuoteString = !inSingleQuoteString;
                    result.append(currentChar);
                    continue;
                } else if (currentChar == DOUBLE_QUOTE && quoteChar != DOUBLE_QUOTE) {
                    // Only treat double quote as string if it's not the identifier quote
                    inDoubleQuoteString = !inDoubleQuoteString;
                    result.append(currentChar);
                    continue;
                }
            }

            // Convert to uppercase if not in any special context
            if (!inQuotedIdentifier && !inSingleQuoteString && !inDoubleQuoteString) {
                result.append(Character.toUpperCase(currentChar));
            } else {
                result.append(currentChar);
            }
        }

        return result.toString();
    }

    /**
     * Convenience method to convert SQL to uppercase with Oracle syntax.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String oracleToUpperCase(String sql) {
        return convertToUpperCaseOracle(sql);
    }

    /**
     * Convenience method to convert SQL to uppercase with MySQL syntax.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String mysqlToUpperCase(String sql) {
        return convertToUpperCaseMySQL(sql);
    }

    /**
     * Convenience method to convert SQL to uppercase with SQLServer syntax.
     * 
     * @param sql The SQL statement to convert
     * @return The uppercase SQL statement
     */
    public static String sqlServerToUpperCase(String sql) {
        return convertToUpperCaseSqlServer(sql);
    }
}