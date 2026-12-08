

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/ServletLife")
public class ServletLife extends HttpServlet {
	
	static {
		System.out.println("Servlet is loaded");
	}
	
	public ServletLife() {
		System.out.println("Servlet is Object is created");
	}

	public void init(ServletConfig config) throws ServletException {
		System.out.println("Servlet initialized");
	}
	
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		System.out.println("Service method to handle http request and to give response back");
	}

	public void destroy() {
		System.out.println("Servlet is destroy");
	}


}
