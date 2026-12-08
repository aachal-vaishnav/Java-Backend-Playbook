package threads;

class A2 implements Runnable{
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Hi");
        }
    }
}

class B2 implements Runnable{
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Hello");
        }
    }
}

public class ThreadInterface {
    public static void main(String[] args) {
        Runnable a = new A2();//i use interface name to just understand concept here that Thread class constructor took Runnable object as an aruguement
        B2 b = new B2();

        Thread t1 = new Thread(a);
        Thread t2 = new Thread(b);

        t1.run();
        t2.run();
    }
}
