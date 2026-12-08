package project;


import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class CreateData {
    public static void main(String[] args) {
        Student student = new Student();

        student.setId(104);
        student.setName("xyz");
        student.setTech("orm");

        //hibernate save with student object

//        Configuration config = new Configuration();
//        config.addAnnotatedClass(project.Student.class);
//        config.configure();
//
//        SessionFactory sessionFactory = config.buildSessionFactory(); //it is an interface//       Session session = sessionFactory.openSession(); //it is an interface

        SessionFactory sessionFactory = new Configuration()
                .addAnnotatedClass(project.Student.class)
                .configure().buildSessionFactory();

        Session session = sessionFactory.openSession();

        Transaction transaction = session.beginTransaction();
        session.persist(student);//instead of save()

        transaction.commit();

        session.close();
        sessionFactory.close();
    }
}
