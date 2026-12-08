package excephandl;

import java.sql.*;
import java.util.Scanner;

public class UpdateData {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement state = null;

        try {
            //load and register Driver
            conn = JDBCUtil.getConnection();

            //execute query
            String sql = "UPDATE studentinfo SET sage=? WHERE id=?";

            //create statement
            state = conn.prepareStatement(sql);

            //taking input
            Scanner input = new Scanner(System.in);
            System.out.println("Enter Age");
            int sage = input.nextInt();
            System.out.println("Enter id");
            int id = input.nextInt();

            //set values respectively
            state.setInt(1, sage);
            state.setInt(2, id);

            int rowAffect = state.executeUpdate();//non-select, row will affect

            //process result
            if (rowAffect == 0) System.out.println("Update Failed");
            else System.out.println("Updated Successful");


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