package com.ride.dao;

import java.util.List;

import com.ride.entity.Ride;
import com.ride.util.DatabaseConnection;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

public class RideDAO extends BaseDao {

	public static void saveRide(Ride ride) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.persist(ride);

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

	public static Ride findRideById(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();

		try {

			return em.find(Ride.class, id);

		} finally {

			em.close();
		}
	}

	public static void updateRide(Ride ride) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.merge(ride);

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

	public static List<Ride> findRidesByUserId(int userId) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Ride> query = em.createQuery("SELECT r FROM Ride r WHERE r.user.id = :userId", Ride.class);

			query.setParameter("userId", userId);

			return query.getResultList();

		} finally {

			em.close();
		}
	}

	public static List<Ride> findRidesByDriverId(int driverId) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Ride> query = em.createQuery("SELECT r FROM Ride r WHERE r.driver.id = :driverId", Ride.class);

			query.setParameter("driverId", driverId);

			return query.getResultList();

		} finally {

			em.close();
		}
	}

	public static List<Ride> findAllRides() {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Ride> query = em.createQuery("SELECT r FROM Ride r", Ride.class);

			return query.getResultList();

		} finally {

			em.close();
		}
	}
}