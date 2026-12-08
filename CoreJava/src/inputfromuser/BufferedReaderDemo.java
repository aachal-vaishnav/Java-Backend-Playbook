package inputfromuser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class BufferedReaderDemo {
    public static void main(String[] args) throws IOException {   // readLine() throws a checked exception
        BufferedReader bf = new BufferedReader(new InputStreamReader(System.in));

        System.out.print("Enter a number: ");
        int n = Integer.parseInt(bf.readLine());   // readLine() gives a String, so parse it
        System.out.println("You entered: " + n);

        bf.close();                                // our responsibility
        // Input: 5    Output: You entered: 5
    }
}