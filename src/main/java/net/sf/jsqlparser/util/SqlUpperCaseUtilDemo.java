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

/**
 * Simple test class to verify SqlUpperCaseUtil functionality.
 *
 * @author JSQLParser
 */
public class SqlUpperCaseUtilDemo {

    public static void main(String[] args) {
        System.out.println("=== SqlUpperCaseUtil Demo ===\n");

        // Test 1: Basic SQL conversion
        System.out.println("Test 1: Basic SQL conversion");
        String basicSql = "select * from users where id = 1";
        String result1 = SqlUpperCaseUtil.toUpperCase(basicSql, SqlUpperCaseUtil.DB_TYPE_ORACLE);
        System.out.println("Input:  " + basicSql);
        System.out.println("Output: " + result1);
        System.out.println("Expected: SELECT * FROM USERS WHERE ID = 1");
        System.out.println("Pass: " + "SELECT * FROM USERS WHERE ID = 1".equals(result1) + "\n");

        // Test 2: Oracle quoted identifiers
        System.out.println("Test 2: Oracle quoted identifiers");
        String oracleSql = "select * from \"MyTable\" where \"MyColumn\" = 'value'";
        String result2 = SqlUpperCaseUtil.oracleToUpperCase(oracleSql);
        System.out.println("Input:  " + oracleSql);
        System.out.println("Output: " + result2);
        System.out.println("Expected: SELECT * FROM \"MyTable\" WHERE \"MyColumn\" = 'value'");
        System.out.println("Pass: " + "SELECT * FROM \"MyTable\" WHERE \"MyColumn\" = 'value'".equals(result2) + "\n");

        // Test 3: MySQL quoted identifiers
        System.out.println("Test 3: MySQL quoted identifiers");
        String mysqlSql = "select * from `my_table` where `my_column` = 'value'";
        String result3 = SqlUpperCaseUtil.mysqlToUpperCase(mysqlSql);
        System.out.println("Input:  " + mysqlSql);
        System.out.println("Output: " + result3);
        System.out.println("Expected: SELECT * FROM `my_table` WHERE `my_column` = 'value'");
        System.out.println("Pass: " + "SELECT * FROM `my_table` WHERE `my_column` = 'value'".equals(result3) + "\n");

        // Test 4: SQLServer quoted identifiers
        System.out.println("Test 4: SQLServer quoted identifiers");
        String sqlServerSql = "select * from [My Table] where [My Column] = 'value'";
        String result4 = SqlUpperCaseUtil.sqlServerToUpperCase(sqlServerSql);
        System.out.println("Input:  " + sqlServerSql);
        System.out.println("Output: " + result4);
        System.out.println("Expected: SELECT * FROM [My Table] WHERE [My Column] = 'value'");
        System.out.println("Pass: " + "SELECT * FROM [My Table] WHERE [My Column] = 'value'".equals(result4) + "\n");

        // Test 5: Comments preservation
        System.out.println("Test 5: Comments preservation");
        String sqlWithComments = "select * from users -- This is a line comment\nwhere id = 1 /* block comment */";
        String result5 = SqlUpperCaseUtil.toUpperCase(sqlWithComments, SqlUpperCaseUtil.DB_TYPE_ORACLE);
        System.out.println("Input:  " + sqlWithComments);
        System.out.println("Output: " + result5);
        System.out.println("Expected: SELECT * FROM USERS -- This is a line comment\nWHERE ID = 1 /* block comment */");
        System.out.println("Pass: " + "SELECT * FROM USERS -- This is a line comment\nWHERE ID = 1 /* block comment */".equals(result5) + "\n");

        // Test 6: Complex SQL with joins
        System.out.println("Test 6: Complex SQL with joins");
        String complexSql = "select u.name, o.order_id from users u inner join orders o on u.id = o.user_id where u.status = 'active'";
        String result6 = SqlUpperCaseUtil.toUpperCase(complexSql, SqlUpperCaseUtil.DB_TYPE_ORACLE);
        System.out.println("Input:  " + complexSql);
        System.out.println("Output: " + result6);
        System.out.println("Expected: SELECT U.NAME, O.ORDER_ID FROM USERS U INNER JOIN ORDERS O ON U.ID = O.USER_ID WHERE U.STATUS = 'active'");
        System.out.println("Pass: " + "SELECT U.NAME, O.ORDER_ID FROM USERS U INNER JOIN ORDERS O ON U.ID = O.USER_ID WHERE U.STATUS = 'active'".equals(result6) + "\n");

        // Test 7: Error handling
        System.out.println("Test 7: Error handling");
        try {
            SqlUpperCaseUtil.toUpperCase("select * from users", "INVALID_DB");
            System.out.println("Error: Should have thrown exception for invalid database type");
        } catch (IllegalArgumentException e) {
            System.out.println("Pass: Correctly threw IllegalArgumentException for invalid database type");
        }

        try {
            SqlUpperCaseUtil.toUpperCase("select * from users", null);
            System.out.println("Error: Should have thrown exception for null database type");
        } catch (IllegalArgumentException e) {
            System.out.println("Pass: Correctly threw IllegalArgumentException for null database type");
        }

        System.out.println("\n=== Demo completed ===");
    }
}