package project.SpringBootJDBC.repository;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import project.SpringBootJDBC.model.Person;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@Data
public class PersonRepo {
    private JdbcTemplate jdbcTemplate;

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    @Autowired
    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Person person) {
        String sql = "Insert Into person(id,name,tech) values(?,?,?)";
        int rowsAffected = jdbcTemplate.update(sql, person.getId(), person.getName(), person.getTech());
        System.out.println(rowsAffected);
    }

    public List<Person> findAll() {
        String sql = "SELECT * FROM person";

        RowMapper<Person> rowMapper = (rs, rowNum) -> {
            Person person = new Person();
            person.setId(rs.getInt("id"));
            person.setName(rs.getString("name"));
            person.setTech(rs.getString("tech"));
            return person;
        };

        return jdbcTemplate.query(sql, rowMapper);
    }
}