package excephandl;

import java.util.Scanner;
import java.sql.*;

public class DeleleData {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement state = null;

        try {
            //load and register Driver
            conn = JDBCUtil.getConnection();

            //execute query
            String sql = "DELETE FROM studentinfo WHERE id=?";

            //create statement
            state = conn.prepareStatement(sql);

            //taking input
            Scanner input = new Scanner(System.in);

            System.out.println("Enter id");
            int id = input.nextInt();

            //set values respectively
            state.setInt(1, id);

            int rowAffect = state.executeUpdate();//non-select, row will affect

            //process result
            if (rowAffect == 0) System.out.println("Delete Failed");
            else System.out.println("Deleted Successful");


        } catch (SQLException e) {
            throw new RuntimeException(e);

        } finally {
            try {
                JDBCUtil.closeConnection(conn, state);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
