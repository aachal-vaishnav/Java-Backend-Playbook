package methodreference;

import java.util.Arrays;
import java.util.List;

class Student1{
    private String name;
    private int age;

    public Student1() {}

    public Student1(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return "Student{" +
                "age=" + age +
                ", name='" + name + '\'' +
                '}';
    }
}

public class ConstructorReference {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin","Hasrsh","John");
        List<Student1> stud;

        //list of student convert to string of object
        stud = names.stream()
                .map(name -> new Student1(name))
                .toList();
        System.out.println(stud);
        //constructor reference
        stud = names.stream()
                .map(Student1 :: new)
                .toList();
        System.out.println(stud);

    }
}
