package project;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("persons")
public class PersonResource {

    PersonRepository repo = new PersonRepository();

    //Get All Data From Database
    @GET
    @Path("all")
    @Produces({MediaType.APPLICATION_JSON,MediaType.APPLICATION_XML})
    public List<Person> getPersons(){
        System.out.println("We are getting list....");
        return repo.getPersons();
    }

    //Get Data For specific id
    @GET
    @Path("person/{id}")
    @Produces({MediaType.APPLICATION_JSON,MediaType.APPLICATION_XML})
    public Person getPerson(@PathParam("id") int id){
        System.out.println("getPerson called...");
        return repo.getPerson(id);
    }

    //Insert new data to Database
    @POST
    @Path("person")
    @Consumes({MediaType.APPLICATION_JSON,MediaType.APPLICATION_XML})
    public Person createPerson(Person person){
        System.out.println(person);
        repo.createPerson(person);
        return person;
    }

    //update existing data
    @PUT
    @Path("person")
    @Consumes({MediaType.APPLICATION_JSON,MediaType.APPLICATION_XML})
    public Person updatePerson(Person person){
        System.out.println(person);

        if(repo.getPerson(person.getId())==null){
            repo.createPerson(person);
        }else {
            repo.updatePerson(person);
        }
        return person;
    }

    //delete data
    @DELETE
    @Path("person/{id}")
    public void deletePerson(@PathParam("id") int id){
        System.out.println("Deleting person...");

        Person person = repo.getPerson(id);
        if(person != null) {
            repo.deletePerson(id);
        }
    }
}