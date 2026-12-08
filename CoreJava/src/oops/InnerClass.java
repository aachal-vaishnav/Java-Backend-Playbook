package oops;

abstract class Human2{
    int age;
    abstract public void show();
    static class Child2{
        public void config(){
            System.out.println("in config");
        }
    }

}

public class InnerClass {
    public static void main(String[] args) {
//        Human2 h1 = new Human2();
//        h1.show();
//

        Human2 h2 = new Human2() {
            public void show(){
                System.out.println("hey i am anonymous");
            }
        };
        h2.show();

        Human2.Child2 b = new Human2.Child2();
        b.config();

    }
}