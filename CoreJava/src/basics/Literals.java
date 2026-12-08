package basics;

public class Literals {
    public static void main(String[] args) {
        int num = 555; //base 10
        int num1 = 0b101; //base 2
        int num2 = 0x7E; //base 6
        int num3 = 10_00_00_000;//helps in reading
        System.out.println(num +" "+ num1 +" "+ num2+" "+num3);

        char c = 'a';
        c++; //as we also can treat as a int as it base on ASCII
        System.out.println(c);
    }
}
