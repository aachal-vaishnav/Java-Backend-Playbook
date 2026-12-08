package oops.inheritence;

public class Demo {
    public static void main(String[] args) {
        VAdvCal c = new VAdvCal();
        int r1 = c.add(12,2);
        System.out.println(r1);
        int r2 = c.sub(12,2);
        System.out.println(r2);
        int r3 = c.mul(12,2);
        System.out.println(r3);
        int r4 = c.div(12,2);
        System.out.println(r4);
        int r5 = c.div(12,2);
        System.out.println(r5);
    }
}