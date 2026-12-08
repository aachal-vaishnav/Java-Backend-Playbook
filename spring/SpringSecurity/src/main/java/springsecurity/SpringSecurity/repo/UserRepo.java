package springsecurity.SpringSecurity.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import springsecurity.SpringSecurity.model.Users;

@Repository
public interface UserRepo extends JpaRepository<Users, Integer>{
        Users findByName(String name) ;
}