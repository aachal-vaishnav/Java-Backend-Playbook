package excephandl;

import java.util.Scanner;
import java.sql.*;

public class InsertData {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement state = null;
        try{
            //load and register driver class and establish connection
            conn = JDBCUtil.getConnection();

            //execute query
            String sql = "Insert into studentinfo(id,sname,sage,scity) values(?,?,?,?)";

            //create statement
            state = conn.prepareStatement(sql);

            Scanner input = new Scanner(System.in);
            System.out.println("Enter Id"); int id = input.nextInt();
            input.nextLine(); // Consume leftover newline
            System.out.println("Enter Name"); String sname = input.nextLine();
            System.out.println("Enter Age"); int sage = input.nextInt();
            input.nextLine(); // Consume leftover newline
            System.out.println("Enter city"); String scity = input.nextLine();

            state.setInt(1,id);
            state.setString(2,sname);
            state.setInt(3,sage);
            state.setString(4,scity);

            int rowAffect = state.executeUpdate();//non-select, row will affect

            //process result
            if(rowAffect==0) System.out.println("Insertion Failed");
            else System.out.println("Insertion Successful");


        } catch (SQLException e ) {
            throw new RuntimeException(e);

        } finally {
            try {
                JDBCUtil.closeConnection(conn,state);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}