package methodreference;

import java.util.Arrays;
import java.util.List;

public class MethodReferenceDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin","Hasrs","John");
//        List<String> uNames = names.stream()
//                .map(name -> name.toUpperCase())
//                .toList();
        List<String> uNames = names.stream()
                .map(String::toUpperCase)
                .toList();

        uNames.forEach(System.out :: println);
    }
}