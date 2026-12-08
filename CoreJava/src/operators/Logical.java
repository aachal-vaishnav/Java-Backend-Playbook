package operators;

public class Logical {
    public static void main(String[] args) {
        int x = 6;
        int y = 5;

        int a = 16;
        int b = 15;

        System.out.println(x>y && a>b);
        System.out.println(x<y || a>b);
        System.out.println(!(x>y));
    }
}
