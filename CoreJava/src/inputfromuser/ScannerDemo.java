package inputfromuser;


import java.util.Scanner;

public class ScannerDemo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter age: ");
        int age = sc.nextInt();
        sc.nextLine();                       // consume the leftover Enter (see pitfall below)

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter marks: ");
        double marks = sc.nextDouble();

        System.out.println(name + " " + age + " " + marks);
        sc.close();
        // Input: 22, Aachal, 88.5    Output: Aachal 22 88.5
    }
}
