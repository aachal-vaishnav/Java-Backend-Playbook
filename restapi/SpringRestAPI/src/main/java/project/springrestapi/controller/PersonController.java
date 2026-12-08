package project.springrestapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import project.springrestapi.repository.PersonRepository;
import project.springrestapi.entity.Person;

import java.util.List;

@RestController
@RequestMapping("persons")
public class PersonController {

    @Autowired
    PersonRepository repo;

    @GetMapping
    public List<Person> getAllPersons(){
        return (List<Person>) repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Person> getPerson(@PathVariable Integer id){
         return repo.findById(id)
                 .map(ResponseEntity::ok)
                 .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
