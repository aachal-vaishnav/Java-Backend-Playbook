package excephandl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class RetrieveData {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement state = null;
        ResultSet result = null;
        try {
            //load and register Driver
            conn = JDBCUtil.getConnection();

            //execute query
            String sql = "SELECT * FROM studentinfo WHERE id=?";

            //create statement
            state = conn.prepareStatement(sql);

            //taking input
            Scanner input = new Scanner(System.in);
            System.out.println("Enter id");
            int id = input.nextInt();

            //set values respectively
            state.setInt(1, id);

            result = state.executeQuery();//non-select, row will affect

            //process result
            if (result.next()) {
                int sid = result.getInt(1);
                String sname = result.getString(2);
                int sage = result.getInt(3);
                String scity = result.getString(4);
                System.out.println(sid+" "+sname+" "+sage+" "+scity);
            }
            else {
                System.out.println("No Record with id "+ id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);

        } finally {
            try {
                assert conn != null;
                assert state != null;
                JDBCUtil.closeConnection(conn, state);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
