

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/PostMethod")
public class PostMethod extends HttpServlet {
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		System.out.println("Control in Server");
		
		String name = request.getParameter("uname");
		String city = request.getParameter("ucity");
		
		if(name.equals("Aachal") && city.equals("Nashik")) {
			System.out.print("thank you");
		}else {
			System.out.print("Sorry");
		}
	}

}
