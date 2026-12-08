package jdbclearn;

import java.sql.*;
public class DeleteData {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        //load and register driver class
        Class.forName("com.mysql.cj.jdbc.Driver");

        //establish connection
        String url = "jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String pass = "mysql2026";

        Connection conn = DriverManager.getConnection(url, user, pass);

        //create statement
        Statement state = conn.createStatement();

        //execute query
        String sql = "DELETE FROM studentinfo WHERE id=1";
        int rowAffected = state.executeUpdate(sql);

        //process result
        if (rowAffected == 0) System.out.println("Data is not deleted");
        else System.out.println("Data deleted successfully");

        //close resource
        state.close();
        conn.close();
    }
}