package recordclass;

record  Me (int id, String name){
    //record class and canonical constructor
    public  Me{
        if(id==0) throw new IllegalArgumentException("Id can not be 0");
    }
}
public class RecordClass {
    public static void main(String[] args) {
        Me me = new Me(1,"Aachal");
        System.out.println(me);

        Me mee = new Me(1,"Aachal");
        System.out.println(mee);

        System.out.println(me.equals(mee));
    }
}
/*
class Me{
//this class only holds data
private final int id;
private final String name;

    public Me(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Me{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if(this==o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Me me = (Me) o;
        return id == me.id && Objects.equals(name, me.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}*/