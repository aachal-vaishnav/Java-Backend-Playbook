package javafeatures.enums;

enum Laptop{
    MacBook(2000), XPS(2200), Surface, ThinkPad(1800);
    private int price;
Laptop(){}
Laptop(int price){
    this.price = price;
}

public int getPrice() {
    return price;
}

public void setPrice(int price) {
    this.price = price;
}
}
public class Demo {
    public static void main(String[] args) {
        Laptop lap = Laptop.MacBook;
        System.out.println(lap + " " + lap.getPrice());

        for (Laptop laps : Laptop.values()) {
            System.out.println(laps + ":" + laps.getPrice());
        }
        //output = MacBook 2000
        //MacBook:2000
        //XPS:2200
        //Surface:0
        //ThinkPad:1800
    }
}