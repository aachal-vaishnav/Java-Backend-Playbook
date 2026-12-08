package di.DependencyInjectionDemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class DependencyInjectionDemoApplication {

	public static void main(String[] args) {
		ApplicationContext applicationContext =
				SpringApplication.run(DependencyInjectionDemoApplication.class, args);
		Developer developer = applicationContext.getBean(Developer.class);
		developer.build();
	}

}
