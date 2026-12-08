

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;


@WebServlet("/Register")
public class Register extends HttpServlet {
	
	public void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		
		System.out.println("Control in Servlet");
		
		String name = request.getParameter("uname");
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String city = request.getParameter("ucity");
		
		
		
		try {
			//load and register driver
		Class.forName("com.mysql.cj.jdbc.Driver");
		
		//establish connection
		String url = "jdbc:mysql://localhost:3306/jdbclearn";
		String user = "root";
		String pass = "mysql2026";
		

		Connection conn = DriverManager.getConnection(url,user,pass);
		
		
		//prepared statement as we want value at runtime not hard coded
		String sql = "INSERT INTO personinfo(uname,email,password,ucity) Values(?,?,?,?)";
		PreparedStatement state = conn.prepareStatement(sql);
		
		//fill placeholder
		state.setString(1, name);
		state.setString(2, email);
		state.setString(3, password);
		state.setString(4, city);
		
		
		//process result
		int rowAffect = state.executeUpdate();
		
		PrintWriter writer = response.getWriter();
		
		if(rowAffect!=0) {
			writer.println("Registration success");
		}else {
			writer.println("Registration failed");
		}
		
		state.close(); conn.close();
		
		}catch(ClassNotFoundException e) {
			System.out.println("class not found");
		}catch( SQLException e) {
			System.out.println("SQL Exception");
		}
		
		//
		
	}

}
