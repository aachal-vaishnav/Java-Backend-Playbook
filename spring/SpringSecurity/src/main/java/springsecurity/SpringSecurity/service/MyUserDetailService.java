package springsecurity.SpringSecurity.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import springsecurity.SpringSecurity.model.UserPrincipals;
import springsecurity.SpringSecurity.model.Users;
import springsecurity.SpringSecurity.repo.UserRepo;

@Service
public class MyUserDetailService implements UserDetailsService {
    @Autowired
    private UserRepo repo;
    @Override
    public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException {
        Users user = repo.findByName(name);
        if(user==null) {
            System.out.println("User not found");
            throw new UsernameNotFoundException("User Not Found");
        }
        return new UserPrincipals(user);
    }
}
