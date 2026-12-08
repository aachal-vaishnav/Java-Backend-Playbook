package di.DependencyInjectionDemo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component

public class Developer {

    @Autowired
    @Qualifier("laptop")
    private Computer computer;

//    public Developer(Laptop laptop){
//        this.laptop = laptop;
//    }
//    @Autowired
//    public void setLaptop(Laptop laptop){
//        this.laptop = laptop;
//    }
    public void build(){
        computer.compile();
        System.out.println("Working on some project");
    }
}
