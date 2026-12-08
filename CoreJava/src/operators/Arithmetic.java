package operators;

public class Arithmetic {
    public static void main(String[] args) {
        int n1 = 7;
        int n2 = 5;

        int add = n1 + n2;
        int sub = n1 - n2;
        int mul = n1 * n2;
        int div = n1 / n2;
        int rem = n1 % n2;
        System.out.println(add+" "+sub+" "+mul+" "+div+" "+rem);

        add +=2;
        sub -=2;
        mul *= 2;
        div /= 2;
        rem %= 2;
        System.out.println(add+" "+sub+" "+mul+" "+div+" "+rem);

        add++; //post increment :use previous value then increment and then use for next fetching
        System.out.println(add);
        ++sub; //pre increment  :first increment then use updated value
        System.out.println(sub);
        --add; //pre decrement  :first decrement then use updated value
        System.out.println(add);
        sub--; //post decrement :use previous value then decrement and then use for next fetching
        System.out.println(sub);
    }
}
