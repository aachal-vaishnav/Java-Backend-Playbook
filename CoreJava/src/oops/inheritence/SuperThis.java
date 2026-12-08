package oops.inheritence;

class A1{
    public A1(){
        super();//here why super even if no class extends(parent), so every class in java extends Object class, it is parent class to every other class in java
        System.out.println("In A");
    }
    public A1(int n){
        super();
        System.out.println("In A int");
    }
}
class B1 extends A1{
    public B1(){
        //super(5);//we are now calling parameterized constructor of parent class, without super(para) java use default only, this is its use.
        this(4);//we can not use super() and this() both.
        System.out.println("In B");
    }
    public B1(int n){
        super();//it is there even if i am not calling it.
        System.out.println("In B int");
    }
}
public class SuperThis {
    public static void main(String[] args) {
        A1 a = new A1();
        B1 b = new B1();//create object of parent class then child class as child belong to parent so it create parent obj first then itself.
        A1 a1 = new A1(5);
        B1 b1 = new B1(5);
    }
}