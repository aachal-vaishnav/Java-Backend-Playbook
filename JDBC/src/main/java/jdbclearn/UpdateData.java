package jdbclearn;

import java.sql.*;

public class UpdateData {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        //load and register the driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        //establish connection - connection object DriverManager class->getConnection()
        String url ="jdbc:mysql://localhost:3306/jdbclearn";
        String user ="root";
        String password ="mysql2026";

        Connection conn = DriverManager.getConnection(url,user,password);

        //create statement
        Statement state = conn.createStatement();

        //execute query
        String sql = "UPDATE studentinfo set sage=23 where id=1";
        int rowAffected = state.executeUpdate(sql);

        //process result
        if(rowAffected == 0){
            System.out.println("Unable to update data");
        }else{
            System.out.println("Data update successfully");
        }

        //close resources
        state.close();
        conn.close();
    }
}