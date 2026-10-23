package com.ride.dao;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import com.ride.entity.Ride;
import com.ride.entity.User;
import com.ride.util.DatabaseConnection;

public class UserDAO extends DriverDAO {
	public static void saveUser(User user) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {
			et.begin();

			em.persist(user);

			et.commit();

		} catch (Exception e) {

			if (et.isActive()) {
				et.rollback();
			}

			e.printStackTrace();

		} finally {
			em.close();
		}
	}

	public static User findUserByEmailId(String email) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<User> query = em.createQuery("SELECT s FROM User s WHERE email=:emailId", User.class);
			query.setParameter("emailId", email);

			return query.getSingleResult();

		} catch (Exception e) {
			return null;
		} finally {
			em.close();
		}
	}

	public static User findUserById(int id) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {
			return em.find(User.class, id);

		} finally {
			em.close();
		}
	}

	public static List<Ride> findAllRidesOfUser(int userid) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {
			TypedQuery<Ride> query = em.createQuery("SELECT s FROM Ride s WHERE s.user.id=:userId", Ride.class);
			query.setParameter("userId", userid);

			return query.getResultList();
		} catch (Exception e) {
			return null;
		} finally {
			em.close();
		}
	}

	public static List<User> findAllUsers() {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();

		try {
			CriteriaBuilder cb = em.getCriteriaBuilder();

			CriteriaQuery<User> query = cb.createQuery(User.class);

			Root<User> root = query.from(User.class);

			query.select(root);

			TypedQuery<User> typedQuery = em.createQuery(query);

			return typedQuery.getResultList();

		} finally {
			em.close();
		}
	}

	public static void updateUser(User user) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {
			et.begin();

			em.merge(user);

			et.commit();

		} catch (Exception e) {

			if (et.isActive()) {
				et.rollback();
			}

			e.printStackTrace();

		} finally {
			em.close();
		}
	}

	public static void deleteUser(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			User user = em.find(User.class, id);

			if (user != null) {
				em.remove(user);
			}

			et.commit();

		} catch (Exception e) {

			if (et.isActive()) {
				et.rollback();
			}

			e.printStackTrace();

		} finally {

			em.close();
		}
	}
}
