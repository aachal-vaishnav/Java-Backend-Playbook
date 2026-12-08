package doa;

public class JunitCourse  implements Course {
    @Override
    public boolean coursePurchased() {
        System.out.println("JUnit Course Purchased");
        return true;

    }
}