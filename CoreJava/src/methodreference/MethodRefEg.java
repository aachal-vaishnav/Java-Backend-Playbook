package methodreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Student{
    private String name;
    private int age;

    public Student() {}

    public Student(String name) {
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

public class MethodRefEg {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin","Hasrsh","John");
        List<Student> stud = new ArrayList<>();
//        for(String name : names){
//            stud.add(new Student(name));
//        }

        //list of student convert to string of object
        stud = names.stream()
                .map(name-> new Student(name))
                .toList();
        System.out.println(stud);

    }
}

