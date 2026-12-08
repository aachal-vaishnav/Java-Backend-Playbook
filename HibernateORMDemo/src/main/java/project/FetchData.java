package project;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class FetchData {
    public static void main(String[] args) {
        //Configuration,SessionFactory
        SessionFactory sessionFactory = new Configuration()
                .addAnnotatedClass(project.Student.class)
                .configure().buildSessionFactory();

        //Session
        Session session = sessionFactory.openSession();

        Student student = session.find(Student.class, 103);
        System.out.println(student);

        //close resources
        session.close();
        sessionFactory.close();
    }
}
