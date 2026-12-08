package collectiontopic;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

public class MapDemo {
    public static void main(String[] args) {
        Map<String,Integer> stud = new HashMap<>();
        stud.put("Sushil",56);
        stud.put("Navin",23);
        stud.put("Harsh",67);
        stud.put("Kiran",92);

        //new value
        stud.put("Harsh",45);
        System.out.println(stud);

        System.out.println(stud.keySet());

        for(String key: stud.keySet()){
            System.out.println(key+":"+stud.get(key));
        }

        Map<String,Integer> stud2 = new Hashtable<>();
        stud2.put("Sushil",56);
        stud2.put("Navin",23);
        stud2.put("Harsh",67);
        stud2.put("Kiran",92);

        //new value
        stud2.put("Harsh",45);
        System.out.println(stud2);

        System.out.println(stud2.keySet());

        for(String key: stud2.keySet()){
            System.out.println(key+":"+stud2.get(key));
        }
    }
}
