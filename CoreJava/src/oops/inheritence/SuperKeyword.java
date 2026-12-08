package oops.inheritence;

class A{
    public A(){
        super();//here why super even if no class extends(parent), so every class in java extends Object class, it is parent class to every other class in java
        System.out.println("In A");
    }
    public A(int n){
        super();
        System.out.println("In A int");
    }
}
class B extends A{
    public B(){
        super(5);//we are now calling parameterized constructor of parent class, without super(para) java use default only, this is its use.
        System.out.println("In B");
    }
    public B(int n){
        super();//it is there even if i am not calling it.
        System.out.println("In B int");
    }
}
public class SuperKeyword {
    public static void main(String[] args) {
        A a = new A();
        B b = new B();//create object of parent class then child class as child belong to parent so it create parent obj first then itself.
        A a1 = new A(5);
        B b1 = new B(5);
    }
}