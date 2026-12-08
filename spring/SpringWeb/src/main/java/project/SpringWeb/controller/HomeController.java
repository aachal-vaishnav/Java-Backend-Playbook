package project.SpringWeb.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @RequestMapping("/")
    public String welcome(){
        return "Welcome!";
    }

    @RequestMapping("/about")
    public String about(){
        return "We don't teach, We EDUCATE";
    }
}
