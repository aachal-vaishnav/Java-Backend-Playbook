package excephandl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

class JDBCUtil {
    static{
        //the moment we load class static block executed
        //load and register Driver class
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        //static method invoke directly with class name
        //for connection direct use classname and method name withour object

        String url = "jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String pass = "mysql2026";

        //the class using connection have responsibility to handle sql exception
        return DriverManager.getConnection(url,user,pass);
    }

    public static void closeConnection(Connection conn, Statement state) throws SQLException{
        state.close();
        conn.close();
    }
}