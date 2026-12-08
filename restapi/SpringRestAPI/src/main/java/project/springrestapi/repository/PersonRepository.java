package project.springrestapi.repository;

import org.springframework.data.repository.CrudRepository;
import project.springrestapi.entity.Person;

public interface PersonRepository extends CrudRepository<Person,Integer> {

}
