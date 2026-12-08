package basics;

public class TypeConversion {
    public static void main(String[] args) {
        byte b = 127;
        int a = 256;
        b = (byte)a;
        System.out.println(b);// output:0 ->data loss

        a = b;
        System.out.println(a);//output: 127, if we comment above type casting.

        byte n1 = 12;
        byte n2 = 70;

        int result = n1*n2; //type promotion
    }
}
