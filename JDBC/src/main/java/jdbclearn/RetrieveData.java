package jdbclearn;
import java.sql.*;

public class RetrieveData {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        //load and register
        Class.forName("com.mysql.cj.jdbc.Driver");

        //establish db connection
        String url ="jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String pass = "mysql2026";

        Connection conn = DriverManager.getConnection(url,user,pass);

        //create statement
        Statement state = conn.createStatement();

        //execute query
        String sql = "SELECT *  FROM studentinfo  ";
        ResultSet result = state.executeQuery(sql);

        //process result
        while(result.next()){//if there is any next
            int resId= result.getInt(1);//column number as an arg
            String  resName = result.getString(2);
            int resAge = result.getInt(3);
            String resCity = result.getString(4);
            System.out.println(resId+" "+resName+" "+resAge+" "+resCity);
        }
        //close connection
        state.close();
        conn.close();
    }
}