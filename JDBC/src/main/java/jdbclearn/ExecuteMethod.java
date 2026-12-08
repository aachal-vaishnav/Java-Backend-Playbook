package jdbclearn;

import java.sql.*;

public class ExecuteMethod {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        //load and register driver class
        Class.forName("com.mysql.cj.jdbc.Driver");

        //establish db connection
        String url ="jdbc:mysql://localhost:3306/jdbclearn";
        String user ="root";
        String pass ="mysql2026";
        Connection conn = DriverManager.getConnection(url,user,pass);

        //create statement
        Statement state = conn.createStatement();

        //execute query
        String sql = "INSERT INTO studentinfo(id,sname,sage,scity) VALUES (2,'Aachal',23,'Nashik')";
        boolean result = state.execute(sql);

        //process result
        if (result) {
            System.out.println("ResultSet is returned(Select)");
            ResultSet res = state.getResultSet();
            while(res.next()) System.out.println(res.getInt(1)+" "+res.getString(1)+" "+res.getInt(1)+" "+res.getInt(1));
        } else {
            System.out.println("No ResultSet is returned(Insert,Update,Delete)");
            int rowAffect = state.getUpdateCount();
            if(rowAffect==0) System.out.println("Operation failed");
            else System.out.println("Operation Successful");
        }

        //close resources
        state.close();
        conn.close();
    }
}