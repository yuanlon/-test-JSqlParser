public class debug_test2 {
    public static void main(String[] args) {
        // Test different scenarios
        String[] inputs = {
            "select q'[incomplete from dual",
            "select q'[test]' from dual",
            "select [test] from dual",
            "select 'test' from dual"
        };
        
        for (String input : inputs) {
            String result = net.sf.jsqlparser.util.SqlUpperCaseUtil.toUpperCase(input, net.sf.jsqlparser.util.SqlUpperCaseUtil.DB_TYPE_ORACLE);
            System.out.println("Input:  " + input);
            System.out.println("Output: " + result);
            System.out.println();
        }
    }
}