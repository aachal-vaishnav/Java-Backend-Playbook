package project;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class UpdateData {
    public static void main(String[] args) {
        Student student = new Student();

        student.setId(101);
        student.setName("Miss.Aachal Vaishnav ");
        student.setTech("Software engineer");

        SessionFactory sessionFactory = new Configuration()
                .addAnnotatedClass(project.Student.class)
                .configure()
                .buildSessionFactory();

        Session session = sessionFactory.openSession();

        Transaction transaction = session.beginTransaction();

        session.merge(student);

        transaction.commit();

        session.close();
        sessionFactory.close();
    }
}
