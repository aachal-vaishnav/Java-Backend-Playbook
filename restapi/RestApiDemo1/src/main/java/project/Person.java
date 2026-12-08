package project;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class Person {
    private int id;
    private String name;
    private int points;

    public Person() {
        // Default constructor
    }

    public int getId() {
        return id;
    }

    public void setId(int id ) {
        this.id = id;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", points=" + points +
                '}';
    }
}
