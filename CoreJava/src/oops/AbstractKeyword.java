package oops;

abstract class Car{
    public abstract void drive();
    public void music(){
        System.out.println("play music");
    }
}
class WagonR extends Car{
    @Override
    public void drive(){
        System.out.println("Drive");
    }
}
public class AbstractKeyword {

    public static void main(String[] args) {
        Car c = new WagonR();
        c.drive();
        c.music();
    }
}