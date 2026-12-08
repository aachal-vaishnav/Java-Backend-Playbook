package oops;

class A3{
    public void show1(){
        System.out.println("in A show");
    }
}
class B3 extends  A3{
    public void show2(){
        System.out.println("in B show");
    }
}

public class TypeCastOOPs {
    public static void main(String[] args) {
        //up cast
        A3 a = new B3();
        a.show1();

        //down cast
        B3 b = (B3) new A3(); //Casting 'new A3()' to 'B3' will produce 'ClassCastException' for any non-null value
        b.show2();
    }
}