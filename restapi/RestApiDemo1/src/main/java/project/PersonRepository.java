package project;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class PersonRepository {
    Connection conn = null;

    public PersonRepository(){
        String url = "jdbc:mysql://localhost:3306/restdb";
        String user = "root";
        String pass = "mysql2026";
        //load driver and establish connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println(e);
        }

    }
    public List<Person> getPersons(){
        List<Person> persons = new ArrayList<>();
        String sql = "Select * from person";
        try {
            Statement state = conn.createStatement();
            ResultSet result = state.executeQuery(sql);

            while(result.next()){
                Person p = new Person();
                p.setId(result.getInt(1));
                p.setName(result.getString(2));
                p.setPoints(result.getInt(3));

                persons.add(p);
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return persons;
    }
    public Person getPerson(int id) {
        String sql = "Select * from person Where id="+id;
        try {
            Statement state = conn.createStatement();
            ResultSet result = state.executeQuery(sql);

            if(result.next()){

                Person person = new Person();
                person.setId(result.getInt(1));
                person.setName(result.getString(2));
                person.setPoints(result.getInt(3));
                return person;
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return null;
    }

    public void createPerson(Person person) {
        String sql = "INSERT INTO person(id,name,points) VALUES (?,?,?)";
        try {
            PreparedStatement state = conn.prepareStatement(sql);

            state.setInt(1,person.getId());
            state.setString(2,person.getName());
            state.setInt(3,person.getPoints());

            state.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public void updatePerson(Person person) {
        String sql = "UPDATE person SET name=?,points=? where id=? ";

        try {
            PreparedStatement state = conn.prepareStatement(sql);

            state.setString(1,person.getName());
            state.setInt(2,person.getPoints());
            state.setInt(3,person.getId());

            state.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public void deletePerson(int id) {
        String sql = "DELETE FROM person WHERE id=?";
        try {
            PreparedStatement state = conn.prepareStatement(sql);

            state.setInt(1,id);

            state.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}
