package oops;

class Calculator{
    public int add(int n1, int n2, int n3){
        return  n1+n2+n3;
    }
    public int add(int n1, int n2){
        return  n1+n2;
    }
    public double add(double n1, int n2){
        return  n1+n2;
    }

}
public class MethodOverloading {
    public static void main(String[] args) {
        Calculator ca = new Calculator();
        int a = ca.add(12, 23, 13);
        int b = ca.add(12, 32);
        double c = ca.add(12.223, 12);
        System.out.println(a);
        System.out.println(b);
        System.out.println(c);
    }
}
