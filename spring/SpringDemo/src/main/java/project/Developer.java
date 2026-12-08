package project;

public class Developer {

    private Computer computer;

    public Developer(){
        System.out.println("Constructor Developer");
    }

    public Developer(Computer computer){
        this.computer=computer;
    }

    public Computer getComputer() {
        return computer;
    }

    public void setComputer(Computer computer) {
        this.computer = computer;
    }
    public void build(){
        System.out.println("Working on some project");
        computer.compile();
    }
}
