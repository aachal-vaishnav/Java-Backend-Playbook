package threads;
class A1 extends Thread{
    //    public void show(){
//        for (int i = 1; i <=10 ; i++) {
//            System.out.println("Hi");
//        }
//    }
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hi");
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
class B1 extends Thread{
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hello");
        }
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
public class OptimizeDemo{
    public static void main(String[] args) {
        A1 a = new A1();
        B1 b = new B1();
        System.out.println(a.getPriority());//5
        a.setPriority(Thread.MAX_PRIORITY);
        b.setPriority(1);
        a.start();//start  new thread
        b.start();
    }
}