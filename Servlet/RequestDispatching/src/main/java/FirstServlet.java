

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;


@WebServlet("/FirstServlet")
public class FirstServlet extends HttpServlet {
	
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		System.out.println("Control in first Servlet");
		
		String name = request.getParameter("uname");
		String city = request.getParameter("ucity");
		
		RequestDispatcher requestDispatcher = request.getRequestDispatcher("/SecondServlet");
	
		 HttpSession session = request.getSession();
		 session.setAttribute("name", name);
		 
	     //requestDispatcher.forward(request, response);
		 requestDispatcher.include(request, response);
		 
		 
	     PrintWriter writer = response.getWriter();
	     
		
	     writer.println("Response from Servlet 1 ");
	     writer.close();
			
	     
	}

}
