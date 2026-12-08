package jdbclearn;
import java.sql.*;

public class InsertData {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        //load and register the driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        //establish connection - connection object DriverManager class->getConnection()
        String url = "jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String password = "mysql2026";

        Connection conn = DriverManager.getConnection(url, user, password);

        //statement
        Statement state = conn.createStatement();


        //execute query
        String sql = "INSERT INTO studentinfo(id,sname,sage,scity) VALUES(1,'Aachal Vaishnav',22,'Nashik')";

        int rowAffected = state.executeUpdate(sql);

        //process result
        if (rowAffected == 0) {
            System.out.println("Unable to insert data");
        } else {
            System.out.println("Data insert successfully");
        }

        //close resources
        state.close();
        conn.close();
    }
}