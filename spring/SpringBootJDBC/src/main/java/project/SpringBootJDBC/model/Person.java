package project.SpringBootJDBC.model;

import lombok.Data;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


@Component
@Scope("prototype")
@Data
public class Person {
    private int id;
    private String name;
    private String tech;
}
