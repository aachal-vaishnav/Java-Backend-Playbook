package inputfromuser;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TryWithResources {
    public static void main(String[] args) {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(System.in))) {
            int n = Integer.parseInt(bf.readLine());
            System.out.println(n);
        } catch (IOException e) {                     // readLine() and close() may throw this
            System.out.println("Input problem: " + e.getMessage());
        }
        // bf is closed automatically here, no finally needed
    }
}