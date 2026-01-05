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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test class for SqlUpperCaseUtil.
 *
 * @author JSQLParser
 */
public class SqlUpperCaseUtilTest {

    @Test
    @DisplayName("Test basic SQL uppercase conversion")
    public void testBasicUpperCaseConversion() {
        String input = "select * from users where id = 1";
        String expected = "SELECT * FROM USERS WHERE ID = 1";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_MYSQL));
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_SQLSERVER));
    }

    @Test
    @DisplayName("Test Oracle quoted identifiers preservation")
    public void testOracleQuotedIdentifiers() {
        String input = "select * from \"MyTable\" where \"MyColumn\" = 'value'";
        String expected = "SELECT * FROM \"MyTable\" WHERE \"MyColumn\" = 'VALUE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
        assertEquals(expected, SqlUpperCaseUtil.oracleToUpperCase(input));
    }

    @Test
    @DisplayName("Test MySQL quoted identifiers preservation")
    public void testMySQLQuotedIdentifiers() {
        String input = "select * from `my_table` where `my_column` = 'value'";
        String expected = "SELECT * FROM `my_table` WHERE `my_column` = 'VALUE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_MYSQL));
        assertEquals(expected, SqlUpperCaseUtil.mysqlToUpperCase(input));
    }

    @Test
    @DisplayName("Test SQLServer quoted identifiers preservation")
    public void testSQLServerQuotedIdentifiers() {
        String input = "select * from [My Table] where [My Column] = 'value'";
        String expected = "SELECT * FROM [My Table] WHERE [My Column] = 'VALUE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_SQLSERVER));
        assertEquals(expected, SqlUpperCaseUtil.sqlServerToUpperCase(input));
    }

    @Test
    @DisplayName("Test string literals preservation")
    public void testStringLiteralsPreservation() {
        String input = "select * from users where name = 'John Doe' and status = 'ACTIVE'";
        String expected = "SELECT * FROM USERS WHERE NAME = 'John Doe' AND STATUS = 'ACTIVE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test double quoted string literals")
    public void testDoubleQuotedStrings() {
        String input = "select * from users where description = \"Test Description\"";
        String expected = "SELECT * FROM USERS WHERE DESCRIPTION = \"Test Description\"";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_MYSQL));
    }

    @Test
    @DisplayName("Test line comments preservation")
    public void testLineCommentsPreservation() {
        String input = "select * from users -- This is a line comment\nwhere id = 1";
        String expected = "SELECT * FROM USERS -- This is a line comment\nWHERE ID = 1";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test block comments preservation")
    public void testBlockCommentsPreservation() {
        String input = "select * from users /* This is a block comment */ where id = 1";
        String expected = "SELECT * FROM USERS /* This is a block comment */ WHERE ID = 1";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test multiline block comments preservation")
    public void testMultilineBlockCommentsPreservation() {
        String input = "select * from users\n/* This is a\n   multiline block\n   comment */\nwhere id = 1";
        String expected = "SELECT * FROM USERS\n/* This is a\n   multiline block\n   comment */\nWHERE ID = 1";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test escape characters preservation")
    public void testEscapeCharactersPreservation() {
        String input = "select * from users where name = 'John\\'s' and path = 'C:\\Users\\John'";
        String expected = "SELECT * FROM USERS WHERE NAME = 'John\\'S' AND PATH = 'C:\\USERS\\JOHN'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test complex SQL with joins")
    public void testComplexSQLWithJoins() {
        String input = "select u.name, o.order_id from users u inner join orders o on u.id = o.user_id where u.status = 'active'";
        String expected = "SELECT U.NAME, O.ORDER_ID FROM USERS U INNER JOIN ORDERS O ON U.ID = O.USER_ID WHERE U.STATUS = 'ACTIVE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test SQL with subqueries")
    public void testSQLWithSubqueries() {
        String input = "select * from users where id in (select user_id from orders where total > 100)";
        String expected = "SELECT * FROM USERS WHERE ID IN (SELECT USER_ID FROM ORDERS WHERE TOTAL > 100)";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test SQL with functions")
    public void testSQLWithFunctions() {
        String input = "select upper(name), count(*) from users group by upper(name)";
        String expected = "SELECT UPPER(NAME), COUNT(*) FROM USERS GROUP BY UPPER(NAME)";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test mixed quoted identifiers and strings")
    public void testMixedQuotedIdentifiersAndStrings() {
        String input = "select \"First Name\", 'John' as \"Default Name\" from users";
        String expected = "SELECT \"First Name\", 'JOHN' AS \"Default Name\" FROM USERS";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test empty and null input")
    public void testEmptyAndNullInput() {
        assertNull(SqlUpperCaseUtil.toUpperCase(null, SqlUpperCaseUtil.DB_TYPE_ORACLE));
        assertEquals("", SqlUpperCaseUtil.toUpperCase("", SqlUpperCaseUtil.DB_TYPE_ORACLE));
        assertEquals("   ", SqlUpperCaseUtil.toUpperCase("   ", SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test invalid database type")
    public void testInvalidDatabaseType() {
        String input = "select * from users";
        
        assertThrows(IllegalArgumentException.class, () -> {
            SqlUpperCaseUtil.toUpperCase(input, "INVALID_DB");
        });
    }

    @Test
    @DisplayName("Test null database type")
    public void testNullDatabaseType() {
        String input = "select * from users";
        
        assertThrows(IllegalArgumentException.class, () -> {
            SqlUpperCaseUtil.toUpperCase(input, null);
        });
    }

    @Test
    @DisplayName("Test case insensitive database type")
    public void testCaseInsensitiveDatabaseType() {
        String input = "select * from users";
        String expected = "SELECT * FROM USERS";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "oracle"));
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "Oracle"));
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, "ORACLE"));
    }

    @Test
    @DisplayName("Test Oracle CREATE TABLE with quoted identifiers")
    public void testOracleCreateTable() {
        String input = "create table \"Users\" (\"UserID\" number, \"UserName\" varchar2(100))";
        String expected = "CREATE TABLE \"Users\" (\"UserID\" NUMBER, \"UserName\" VARCHAR2(100))";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test MySQL CREATE TABLE with backticks")
    public void testMySQLCreateTable() {
        String input = "create table `user_accounts` (`user_id` int, `user_name` varchar(100))";
        String expected = "CREATE TABLE `user_accounts` (`user_id` INT, `user_name` VARCHAR(100))";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_MYSQL));
    }

    @Test
    @DisplayName("Test SQLServer CREATE TABLE with brackets")
    public void testSQLServerCreateTable() {
        String input = "create table [User Accounts] ([User ID] int, [User Name] varchar(100))";
        String expected = "CREATE TABLE [User Accounts] ([User ID] INT, [User Name] VARCHAR(100))";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_SQLSERVER));
    }

    @Test
    @DisplayName("Test INSERT statement with values")
    public void testInsertStatement() {
        String input = "insert into users (name, email) values ('John Doe', 'john@example.com')";
        String expected = "INSERT INTO USERS (NAME, EMAIL) VALUES ('JOHN DOE', 'JOHN@EXAMPLE.COM')";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test UPDATE statement")
    public void testUpdateStatement() {
        String input = "update users set status = 'active' where id = 1";
        String expected = "UPDATE USERS SET STATUS = 'ACTIVE' WHERE ID = 1";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test DELETE statement")
    public void testDeleteStatement() {
        String input = "delete from users where status = 'inactive'";
        String expected = "DELETE FROM USERS WHERE STATUS = 'INACTIVE'";
        
        assertEquals(expected, SqlUpperCaseUtil.toUpperCase(input, SqlUpperCaseUtil.DB_TYPE_ORACLE));
    }

    @Test
    @DisplayName("Test convenience methods")
    public void testConvenienceMethods() {
        String input = "select * from users";
        String expected = "SELECT * FROM USERS";
        
        assertEquals(expected, SqlUpperCaseUtil.oracleToUpperCase(input));
        assertEquals(expected, SqlUpperCaseUtil.mysqlToUpperCase(input));
        assertEquals(expected, SqlUpperCaseUtil.sqlServerToUpperCase(input));
    }
}