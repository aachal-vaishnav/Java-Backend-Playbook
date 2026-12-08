package oops;

class Mobile{
    String brand;
    int price;
    static String name;

    static{
        name = "Phone";
    }
    public void show(){
        System.out.println(brand+" "+price+" "+name);
    }
    public static void show1(Mobile obj){
        //System.out.println(brand+" "+price);//Non-static field 'price' and 'brand cannot be referenced from a static context
        System.out.println(obj.brand+" "+obj.price);
        System.out.println(name);
        System.out.println("in static method");
    }
}
public class StaticKeyword {
    public static void main(String[] args) {
        Mobile m = new Mobile();
        //Mobile.name = "Smartphone";

        m.brand = "Apple";
        m.price = 1500;

        Mobile m1 = new Mobile();
        m1.brand = "samsung";
        m1.price = 1700;

        m.show();
        m1.show();

        Mobile.show1(m);
        Mobile.show1(m1);
    }
}