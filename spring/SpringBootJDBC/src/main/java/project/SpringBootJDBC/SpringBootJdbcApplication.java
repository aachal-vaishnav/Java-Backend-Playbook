package project.SpringBootJDBC;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import project.SpringBootJDBC.model.Person;
import project.SpringBootJDBC.repository.PersonRepo;

@SpringBootApplication
public class SpringBootJdbcApplication {

	public static void main(String[] args) {
		ApplicationContext applicationContext =SpringApplication.run(SpringBootJdbcApplication.class, args);

		Person person = applicationContext.getBean(Person.class);
		person.setId(101);
		person.setName("Aachal");
		person.setTech("Software Engineer");

		PersonRepo personRepo = applicationContext.getBean(PersonRepo.class);
		personRepo.save(person);

		System.out.println(personRepo.findAll());

	}

}
