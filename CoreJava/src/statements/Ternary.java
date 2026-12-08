package statements;

public class Ternary {
    public static void main(String[] args) {
        int n = 4;
        int res = 0;
        if(n%2==0) res = 10;
        else res = 20;
        System.out.println(res);

        int res1 = n%2==0 ? 10 : 20;
        System.out.println(res1);
    }
}
