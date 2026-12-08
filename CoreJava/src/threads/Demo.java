package threads;

class A extends Thread{
    //    public void show(){
//        for (int i = 1; i <=10 ; i++) {
//            System.out.println("Hi");
//        }
//    }
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hi");
        }
    }
}
class B extends Thread{
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hello");
        }
    }
}
public class Demo {
    public static void main(String[] args) {
        A a = new A();
        B b = new B();
        a.start();//start  new thread
        b.start();
    }
}