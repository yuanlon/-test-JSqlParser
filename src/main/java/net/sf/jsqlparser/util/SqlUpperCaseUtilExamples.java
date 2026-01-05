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
 * Comprehensive examples demonstrating SqlUpperCaseUtil functionality.
 *
 * @author JSQLParser
 */
public class SqlUpperCaseUtilExamples {

    public static void main(String[] args) {
        System.out.println("=== SqlUpperCaseUtil Comprehensive Examples ===\n");

        // Example 1: Basic SQL conversion
        System.out.println("Example 1: Basic SQL conversion");
        String basicSql = "select id, name, email from users where status = 'active' and created_date > '2023-01-01'";
        System.out.println("Oracle:  " + SqlUpperCaseUtil.oracleToUpperCase(basicSql));
        System.out.println("MySQL:   " + SqlUpperCaseUtil.mysqlToUpperCase(basicSql));
        System.out.println("SQLServer: " + SqlUpperCaseUtil.sqlServerToUpperCase(basicSql));
        System.out.println();

        // Example 2: Complex query with joins and subqueries
        System.out.println("Example 2: Complex query with joins and subqueries");
        String complexSql = "select u.name, count(o.order_id) as total_orders, " +
                           "sum(o.total_amount) as total_spent " +
                           "from users u " +
                           "left join orders o on u.user_id = o.user_id " +
                           "where u.status = 'active' " +
                           "and u.created_date >= '2023-01-01' " +
                           "and u.user_id in (select user_id from premium_customers where tier = 'gold') " +
                           "group by u.name " +
                           "having count(o.order_id) > 5 " +
                           "order by total_spent desc";
        System.out.println("Oracle:  " + SqlUpperCaseUtil.oracleToUpperCase(complexSql));
        System.out.println();

        // Example 3: Quoted identifiers preservation
        System.out.println("Example 3: Quoted identifiers preservation");
        String oracleQuoted = "select \"First Name\", \"Last Name\" from \"User Accounts\" where \"Account Status\" = 'active'";
        String mysqlQuoted = "select `first_name`, `last_name` from `user_accounts` where `account_status` = 'active'";
        String sqlServerQuoted = "select [First Name], [Last Name] from [User Accounts] where [Account Status] = 'active'";
        
        System.out.println("Oracle quoted:  " + SqlUpperCaseUtil.oracleToUpperCase(oracleQuoted));
        System.out.println("MySQL quoted:   " + SqlUpperCaseUtil.mysqlToUpperCase(mysqlQuoted));
        System.out.println("SQLServer quoted: " + SqlUpperCaseUtil.sqlServerToUpperCase(sqlServerQuoted));
        System.out.println();

        // Example 4: Comments preservation
        System.out.println("Example 4: Comments preservation");
        String sqlWithComments = "select u.name, -- Customer name\n" +
                                  "       o.order_date, -- Order date\n" +
                                  "       o.total_amount /* Total amount including tax */\n" +
                                  "from users u\n" +
                                  "join orders o on u.user_id = o.user_id -- Join condition\n" +
                                  "where u.status = 'active' -- Only active users\n" +
                                  "  and o.status = 'completed' /* Completed orders only */";
        System.out.println("Oracle:  " + SqlUpperCaseUtil.oracleToUpperCase(sqlWithComments));
        System.out.println();

        // Example 5: String literals and escape characters
        System.out.println("Example 5: String literals and escape characters");
        String sqlWithStrings = "select * from users " +
                               "where name = 'John O''Brien' " +
                               "and email = 'john@example.com' " +
                               "and description = 'User with special characters' " +
                               "and path = 'C:\\Users\\John\\\\Documents'";
        System.out.println("Oracle:  " + SqlUpperCaseUtil.oracleToUpperCase(sqlWithStrings));
        
        // Example 5b: Oracle Q-quoted strings
        System.out.println("\nExample 5b: Oracle Q-quoted strings");
        System.out.println("Oracle Q-quoted with brackets: " + SqlUpperCaseUtil.toUpperCase("select q'[John's Pizza]' as name from users", SqlUpperCaseUtil.DB_TYPE_ORACLE));
        System.out.println("Oracle Q-quoted with braces:   " + SqlUpperCaseUtil.toUpperCase("select q'{Hello World}' as greeting from dual", SqlUpperCaseUtil.DB_TYPE_ORACLE));
        System.out.println("Oracle Q-quoted with pipes:    " + SqlUpperCaseUtil.toUpperCase("select q'|It's a \"test\"|' as message from dual", SqlUpperCaseUtil.DB_TYPE_ORACLE));
        System.out.println();

        // Example 6: DDL statements
        System.out.println("Example 6: DDL statements");
        String createTableOracle = "create table \"User Accounts\" (\n" +
                                  "  \"User ID\" number primary key,\n" +
                                  "  \"User Name\" varchar2(100) not null,\n" +
                                  "  \"Email Address\" varchar2(255) unique,\n" +
                                  "  \"Account Created\" date default sysdate\n" +
                                  ")";
        String createTableMySQL = "create table `user_accounts` (\n" +
                                 "  `user_id` int primary key auto_increment,\n" +
                                 "  `user_name` varchar(100) not null,\n" +
                                 "  `email_address` varchar(255) unique,\n" +
                                 "  `account_created` datetime default current_timestamp\n" +
                                 ")";
        System.out.println("Oracle CREATE TABLE: " + SqlUpperCaseUtil.oracleToUpperCase(createTableOracle));
        System.out.println("MySQL CREATE TABLE:  " + SqlUpperCaseUtil.mysqlToUpperCase(createTableMySQL));
        System.out.println();

        // Example 7: Mixed quoted and unquoted identifiers
        System.out.println("Example 7: Mixed quoted and unquoted identifiers");
        String mixedSql = "select u.name, \"Registration Date\", o.\"Order Total\"\n" +
                         "from users u\n" +
                         "join orders o on u.user_id = o.user_id\n" +
                         "where u.status = 'active' and o.\"Order Status\" = 'completed'";
        System.out.println("Oracle:  " + SqlUpperCaseUtil.oracleToUpperCase(mixedSql));
        System.out.println();

        // Example 8: Using different database types with the same SQL
        System.out.println("Example 8: Same SQL with different database types");
        String genericSql = "select * from user_orders where status = 'pending' and created_date > '2024-01-01'";
        System.out.println("Oracle:    " + SqlUpperCaseUtil.toUpperCase(genericSql, "ORACLE"));
        System.out.println("MySQL:     " + SqlUpperCaseUtil.toUpperCase(genericSql, "MYSQL"));
        System.out.println("SQLServer: " + SqlUpperCaseUtil.toUpperCase(genericSql, "SQLSERVER"));
        System.out.println();

        // Example 9: Error handling
        System.out.println("Example 9: Error handling");
        try {
            SqlUpperCaseUtil.toUpperCase("select * from users", "INVALID_DB");
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly caught exception for invalid database type: " + e.getMessage());
        }

        try {
            SqlUpperCaseUtil.toUpperCase("select * from users", null);
        } catch (IllegalArgumentException e) {
            System.out.println("Correctly caught exception for null database type: " + e.getMessage());
        }
        System.out.println();

        // Example 10: Edge cases
        System.out.println("Example 10: Edge cases");
        System.out.println("Empty string: '" + SqlUpperCaseUtil.oracleToUpperCase("") + "'");
        System.out.println("Whitespace: '" + SqlUpperCaseUtil.oracleToUpperCase("   ") + "'");
        System.out.println("Null: " + SqlUpperCaseUtil.oracleToUpperCase(null));
        System.out.println();

        System.out.println("=== All examples completed successfully! ===");
    }
}