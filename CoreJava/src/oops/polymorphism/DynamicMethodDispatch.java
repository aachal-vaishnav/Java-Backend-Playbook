package oops.polymorphism;

class Computer{
    public void show(){
        System.out.println("in A show");
    }
}
class Laptop extends Computer {
    public void show() {
        System.out.println("in B show");
    }
}

class Mobile extends Computer {
    public void show() {
        System.out.println("in C show");
    }
}

public class DynamicMethodDispatch {
    public static void main(String[] args) {

        //dynamic dispatch at runtime it will decide which child object parent is referring
        Computer b2 = new Computer();
        b2.show();//in a show

        //type is still Computer but Object change
        b2 = new Laptop();
        b2.show();//in b show

        //type is still Computer but Object change
        b2 = new Mobile();
        b2.show();//in c show
    }
}