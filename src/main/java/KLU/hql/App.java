package KLU.hql;
import org.hibernate.Session;

import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.List;

public class App {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        try {

            /*--------------------------------------------------
             1. INSERT 5–8 PRODUCTS
            --------------------------------------------------*/
            Product p1 = new Product();
            p1.setName("Laptop");
            p1.setDescription("Electronics");
            p1.setPrice(55000);
            p1.setQuantity(10);

            Product p2 = new Product();
            p2.setName("Mobile");
            p2.setDescription("Electronics");
            p2.setPrice(25000);
            p2.setQuantity(20);

            Product p3 = new Product();
            p3.setName("Chair");
            p3.setDescription("Furniture");
            p3.setPrice(3000);
            p3.setQuantity(15);

            Product p4 = new Product();
            p4.setName("Table");
            p4.setDescription("Furniture");
            p4.setPrice(7000);
            p4.setQuantity(5);

            Product p5 = new Product();
            p5.setName("Pen");
            p5.setDescription("Stationery");
            p5.setPrice(20);
            p5.setQuantity(100);

            session.persist(p1);
            session.persist(p2);
            session.persist(p3);
            session.persist(p4);
            session.persist(p5);

            /*--------------------------------------------------
             3a. SORT BY PRICE ASCENDING
            --------------------------------------------------*/
            Query<Product> q1 =
                    session.createQuery("from Product p order by p.price asc", Product.class);
            List<Product> ascPrice = q1.list();

            /*--------------------------------------------------
             3b. SORT BY PRICE DESCENDING
            --------------------------------------------------*/
            Query<Product> q2 =
                    session.createQuery("from Product p order by p.price desc", Product.class);
            List<Product> descPrice = q2.list();

            /*--------------------------------------------------
             4. SORT BY QUANTITY (HIGHEST FIRST)
            --------------------------------------------------*/
            Query<Product> q3 =
                    session.createQuery("from Product p order by p.quantity desc", Product.class);
            List<Product> qtySorted = q3.list();

            /*--------------------------------------------------
             5a. PAGINATION – FIRST 3 PRODUCTS
            --------------------------------------------------*/
            Query<Product> q4 =
                    session.createQuery("from Product", Product.class);
            q4.setFirstResult(0);
            q4.setMaxResults(3);
            List<Product> firstThree = q4.list();

            /*--------------------------------------------------
             5b. PAGINATION – NEXT 3 PRODUCTS
            --------------------------------------------------*/
            Query<Product> q5 =
                    session.createQuery("from Product", Product.class);
            q5.setFirstResult(3);
            q5.setMaxResults(3);
            List<Product> nextThree = q5.list();

            /*--------------------------------------------------
             6a. COUNT TOTAL PRODUCTS
            --------------------------------------------------*/
            Long totalCount =
                    session.createQuery("select count(p) from Product p", Long.class)
                           .uniqueResult();

            /*--------------------------------------------------
             6b. COUNT PRODUCTS WHERE QUANTITY > 0
            --------------------------------------------------*/
            Long availableCount =
                    session.createQuery(
                            "select count(p) from Product p where p.quantity > 0", Long.class)
                           .uniqueResult();

            /*--------------------------------------------------
             6c. COUNT PRODUCTS GROUPED BY DESCRIPTION
            --------------------------------------------------*/
            List<Object[]> countByDesc =
                    session.createQuery(
                            "select p.description, count(p) from Product p group by p.description",
                            Object[].class).list();

            /*--------------------------------------------------
             6d. MIN AND MAX PRICE
            --------------------------------------------------*/
            Object[] minMax =
                    session.createQuery(
                            "select min(p.price), max(p.price) from Product p",
                            Object[].class).uniqueResult();

            /*--------------------------------------------------
             7. GROUP BY DESCRIPTION
            --------------------------------------------------*/
            List<Object[]> groupByDesc =
                    session.createQuery(
                            "select p.description, sum(p.quantity) from Product p group by p.description",
                            Object[].class).list();

            /*--------------------------------------------------
             8. FILTER PRODUCTS BY PRICE RANGE
            --------------------------------------------------*/
            Query<Product> priceRange =
                    session.createQuery(
                            "from Product p where p.price between :min and :max",
                            Product.class);
            priceRange.setParameter("min", 1000.0);
            priceRange.setParameter("max", 30000.0);
            List<Product> rangeResult = priceRange.list();

            /*--------------------------------------------------
             9a. LIKE – NAMES STARTING WITH LETTER
            --------------------------------------------------*/
            Query<Product> likeStart =
                    session.createQuery(
                            "from Product p where p.name like 'L%'", Product.class);

            /*--------------------------------------------------
             9b. LIKE – NAMES ENDING WITH LETTER
            --------------------------------------------------*/
            Query<Product> likeEnd =
                    session.createQuery(
                            "from Product p where p.name like '%r'", Product.class);

            /*--------------------------------------------------
             9c. LIKE – NAMES CONTAINING SUBSTRING
            --------------------------------------------------*/
            Query<Product> likeContain =
                    session.createQuery(
                            "from Product p where p.name like '%tab%'", Product.class);

            /*--------------------------------------------------
             9d. EXACT CHARACTER LENGTH
            --------------------------------------------------*/
            Query<Product> exactLength =
                    session.createQuery(
                            "from Product p where length(p.name) = 5", Product.class);

            tx.commit();
            System.out.println("All HQL operations executed successfully");

        } catch (Exception e) {
            tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
            factory.close();
        }
    }
}
