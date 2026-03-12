package skill2.HibernateCRUDD;

//package com.inventory.HibernateCRUD;
//
//import org.hibernate.Session;
//import org.hibernate.Transaction;
//
//import com.inventory.HibernateCRUD.entity.Product;
//import com.inventory.HibernateCRUD.util.HibernateUtil;
//
//public class App {
//    public static void main(String[] args) {
//
//        Session session = HibernateUtil.getSessionFactory().openSession();
//        Transaction tx = session.beginTransaction();
//
//        Product p = new Product("Keyboard", "Mechanical Keyboard", 2500, 20);
//        session.save(p);
//
//        tx.commit();
//        session.close();
//
//        System.out.println("Product inserted successfully");
//    }
//}
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.SessionFactory;

import javax.persistence.*;

@Entity
@Table(name = "product")
class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;
    private double price;
    private int quantity;

    public Product() {}  // Hibernate needs no-arg constructor

    public Product(String name, String description, double price, int quantity) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

public class App {

    private static SessionFactory factory;

    public static void main(String[] args) {

        // Setup Hibernate
        try {
            factory = new Configuration()
                    .configure("hibernate.cfg.xml")
                    .addAnnotatedClass(Product.class)
                    .buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Failed to create sessionFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }

        // --- CREATE products ---
        int prodId1 = addProduct("Laptop", "Gaming Laptop", 75000, 5);
        int prodId2 = addProduct("Mouse", "Wireless Mouse", 1200, 20);

        // --- READ product ---
        Product p = getProduct(prodId1);
        if (p != null) {
            System.out.println("Retrieved: " + p.getName() + " - Price: " + p.getPrice());
        }

        // --- UPDATE product ---
        updateProductPrice(prodId1, 78000);
        updateProductQuantity(prodId2, 25);

        // --- DELETE product ---
        deleteProduct(prodId2);

        factory.close();
    }

    // CREATE
    public static int addProduct(String name, String desc, double price, int qty) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Product product = new Product(name, desc, price, qty);
        int id = (int) session.save(product);
        tx.commit();
        session.close();
        System.out.println("Inserted: " + name + " with ID: " + id);
        return id;
    }

    // READ
    public static Product getProduct(int id) {
        Session session = factory.openSession();
        Product product = session.get(Product.class, id);
        session.close();
        return product;
    }

    // UPDATE PRICE
    public static void updateProductPrice(int id, double newPrice) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Product product = session.get(Product.class, id);
        if (product != null) {
            product.setPrice(newPrice);
            session.update(product);
            System.out.println("Updated price for ID " + id + " to " + newPrice);
        }
        tx.commit();
        session.close();
    }

    // UPDATE QUANTITY
    public static void updateProductQuantity(int id, int newQty) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Product product = session.get(Product.class, id);
        if (product != null) {
            product.setQuantity(newQty);
            session.update(product);
            System.out.println("Updated quantity for ID " + id + " to " + newQty);
        }
        tx.commit();
        session.close();
    }

    // DELETE
    public static void deleteProduct(int id) {
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();
        Product product = session.get(Product.class, id);
        if (product != null) {
            session.delete(product);
            System.out.println("Deleted product ID " + id);
        }
        tx.commit();
        session.close();
    }
}

