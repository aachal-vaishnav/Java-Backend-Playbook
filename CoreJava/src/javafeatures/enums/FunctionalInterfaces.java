package javafeatures.enums;

@FunctionalInterface
interface A {
    //@FunctionalInterface-> warning if more than 1 method declare in this interface-
    void show(int i);
}

public class FunctionalInterfaces {
    public static void main(String[] args) {
        A obj = new A(){
            public void show(int i){
                System.out.println("In Show");
            }
        };
        A obj1 = (int i) ->{
            System.out.println("In Show");
            System.out.println("Multiple line");
        };
        A obj2 = (int i) -> System.out.println(i+100);
        obj.show(5);
        obj1.show(5);
        obj2.show(5);
    }
}