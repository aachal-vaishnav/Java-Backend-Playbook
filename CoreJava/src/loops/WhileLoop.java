package loops;

public class WhileLoop {
    public static void main(String[] args) {
        int i = 10;
        while (i > 0) {
            System.out.print(i + " ");
            i--;
        }
        System.out.println();
        // Output: 10 9 8 7 6 5 4 3 2 1

        i = 1;
        while (i <= 10) {
            System.out.print(i + " ");
            int j = 1;
            while (j <= 5) {
                System.out.print(j + " ");
                j++;
            }
            System.out.println();
            i++;
        }
        // Output (10 lines):
        // 1 1 2 3 4 5
        // 2 1 2 3 4 5
        // ...
        // 10 1 2 3 4 5
    }
}
