package com.ride.dao;

import java.util.List;

import com.ride.entity.Driver;
import com.ride.entity.User;
import com.ride.entity.Vehicle;
import com.ride.enums.DriverStatus;
import com.ride.enums.VehicleType;
import com.ride.enums.VehicleType;
import com.ride.util.DatabaseConnection;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class DriverDAO {

	public static void saveDriver(Driver driver) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.persist(driver);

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

	public static Driver findDriverById(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			return em.find(Driver.class, id);

		} finally {

			em.close();
		}
	}

	public static List<Driver> findAllDrivers() {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			CriteriaBuilder cb = em.getCriteriaBuilder();

			CriteriaQuery<Driver> query = cb.createQuery(Driver.class);

			Root<Driver> root = query.from(Driver.class);

			query.select(root);

			TypedQuery<Driver> tq = em.createQuery(query);

			return tq.getResultList();

		} finally {

			em.close();
		}
	}

	public static void updateDriver(Driver driver) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.merge(driver);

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

	public static Driver findAvailableDriverByVehicleType(VehicleType vehicleType) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Driver> query = em.createQuery("SELECT d FROM Driver d " + "WHERE d.driverStatus = :status "
					+ "AND d.vehicle.vehicleType = :vehicleType", Driver.class);

			query.setParameter("status", DriverStatus.AVAILABLE);
			query.setParameter("vehicleType", vehicleType);

			List<Driver> drivers = query.getResultList();

			if (drivers.isEmpty()) {
				return null;
			}

			return drivers.get(0);

		} finally {

			em.close();
		}
	}
	
	public static List<Driver> findAvailableDrivers() {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

	    EntityManager em = emf.createEntityManager();

	    try {

	        TypedQuery<Driver> query = em.createQuery(
	            "SELECT d FROM Driver d WHERE d.driverStatus = :status",
	            Driver.class
	        );

	        query.setParameter("status", DriverStatus.AVAILABLE);

	        return query.getResultList();

	    } finally {

	        em.close();
	    }
	}
	
	public static void deleteDriver(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			Driver driver= em.find(Driver.class, id);

			if (driver != null) {
				em.remove(driver);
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

	public static Driver findDriverByEmail(String email) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {
			List<Driver> l = em.createQuery("SELECT d FROM Driver d WHERE d.email = :e", Driver.class)
					.setParameter("e", email).getResultList();
			return l.isEmpty() ? null : l.get(0);
		} finally {
			em.close();
		}
	}
}
