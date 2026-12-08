package oops;

public class WrapperClasses {
    public static void main(String[] args) {
        int num = 7;
        System.out.println(num);

        //Integer num1 = new Integer(num);//deprecated

        //autoboxing
        Integer num1 = num;
        System.out.println(num1);

        //auto- unboxing
        int num2 = num1;
        System.out.println(num2);

        String str = "12";
        int n = Integer.parseInt(str);
        System.out.println(n*4);
    }
}