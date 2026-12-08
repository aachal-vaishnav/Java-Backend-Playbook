package statements;

public class Conditional {
    public static void main(String[] args) {
        int x = 8;
        if(x>10){
            System.out.println("hello");
        }else{
            System.out.println("bye");
        }

        int a = 10, b=10;
        if(a>b){
            System.out.println(a);
        }else if(a<b){
            System.out.println(b);
        }else{
            System.out.println(a+b);
        }

        int n1 = 10, n2 = 20;
        if(n1<n2 && n2<=20){
            System.out.println("Hey");
        }else{
            System.out.println("Bye");
        }
    }
}
