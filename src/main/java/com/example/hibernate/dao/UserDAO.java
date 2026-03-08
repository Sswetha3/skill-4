package com.example.hibernate.dao;

import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaQuery;
import org.hibernate.query.criteria.JpaPredicate;
import org.hibernate.query.criteria.JpaRoot;

import com.example.hibernate.model.User;
import com.example.hibernate.util.HibernateUtil;

public class UserDAO {

    // ==================== CREATE OPERATIONS ====================

    /** Insert a single user */
    public void saveUser(User user) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            System.out.println("✓ User saved: " + user);
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("✗ Error saving user: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    /** Insert multiple users (batch insert) */
    public void saveUsers(List<User> users) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            for (int i = 0; i < users.size(); i++) {
                session.persist(users.get(i));
                // Batch processing every 20 inserts
                if (i % 20 == 0) {
                    session.flush();
                    session.clear();
                }
            }
            transaction.commit();
            System.out.println("✓ " + users.size() + " users saved successfully!");
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("✗ Error saving users: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    // ==================== READ OPERATIONS (Criteria API) ====================

    /** Get user by ID using Criteria API */
    public User getUserById(int rollno) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<User> cq = cb.createQuery(User.class);
            JpaRoot<User> root = cq.from(User.class);
            cq.select(root).where(cb.equal(root.get("rollno"), rollno));
            return session.createQuery(cq).uniqueResult();
        } catch (Exception e) {
            System.err.println("✗ Error getting user by ID: " + e.getMessage());
            return null;
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    /** Get ALL users using Criteria API */
    public List<User> getAllUsers() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<User> cq = cb.createQuery(User.class);
            JpaRoot<User> root = cq.from(User.class);
            cq.select(root);
            return session.createQuery(cq).getResultList();
        } catch (Exception e) {
            System.err.println("✗ Error getting all users: " + e.getMessage());
            return null;
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    /** Fetch users with rollno >= 10 AND name starting with "P" */
    public List<User> getUsersWithCriteria() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<User> cq = cb.createQuery(User.class);
            JpaRoot<User> root = cq.from(User.class);

            JpaPredicate rollnoCondition = cb.ge(root.get("rollno"), 10);
            JpaPredicate nameCondition = cb.like(root.get("name"), "P%");
            JpaPredicate finalCondition = cb.and(rollnoCondition, nameCondition);

            cq.select(root).where(finalCondition).orderBy(cb.asc(root.get("rollno")));

            List<User> result = session.createQuery(cq).getResultList();
            System.out.println("✓ HCQL Query executed successfully");
            System.out.println(" Criteria: rollno >= 10 AND name LIKE 'P%'");
            return result;
        } catch (Exception e) {
            System.err.println("✗ Error in HCQL query: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    /** Dynamic Criteria Query */
    public List<User> getUsersWithCriteriaDynamic(int minRollno, String namePattern) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<User> cq = cb.createQuery(User.class);
            JpaRoot<User> root = cq.from(User.class);

            JpaPredicate rollnoCondition = cb.ge(root.get("rollno"), minRollno);
            JpaPredicate nameCondition = cb.like(root.get("name"), namePattern);

            cq.select(root).where(cb.and(rollnoCondition, nameCondition));
            return session.createQuery(cq).getResultList();
        } catch (Exception e) {
            System.err.println("✗ Error in dynamic HCQL: " + e.getMessage());
            return null;
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    // ==================== UPDATE OPERATIONS ====================

    public void updateUser(User user) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(user);
            transaction.commit();
            System.out.println("✓ User updated: " + user);
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("✗ Error updating user: " + e.getMessage());
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    // ==================== DELETE OPERATIONS ====================

    public void deleteUser(int rollno) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            User user = session.get(User.class, rollno);
            if (user != null) {
                session.remove(user);
                System.out.println("✓ User deleted: " + rollno);
            } else {
                System.out.println("✗ User not found with rollno: " + rollno);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("✗ Error deleting user: " + e.getMessage());
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    // ==================== UTILITY METHODS ====================

    public void verifyDataInDatabase() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
            JpaRoot<User> root = countQuery.from(User.class);
            countQuery.select(cb.count(root));
            Long count = session.createQuery(countQuery).uniqueResult();
            System.out.println("✓ Total users in database: " + count);

            List<User> users = getAllUsers();
            if (users == null || users.isEmpty()) {
                System.out.println("✗ Database is empty!");
            } else {
                System.out.println("✓ Retrieved " + users.size() + " users:");
                for (User user : users) {
                    System.out.println(" - " + user);
                }
            }
        } catch (Exception e) {
            System.err.println("✗ Error verifying database: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }

    public Long countUsers() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            HibernateCriteriaBuilder cb = session.getCriteriaBuilder();
            JpaCriteriaQuery<Long> cq = cb.createQuery(Long.class);
            JpaRoot<User> root = cq.from(User.class);
            cq.select(cb.count(root));
            return session.createQuery(cq).uniqueResult();
        } catch (Exception e) {
            System.err.println("✗ Error counting users: " + e.getMessage());
            return 0L;
        } finally {
            if (session != null && session.isOpen()) session.close();
        }
    }
}