package com.ride.dao;

import java.util.List;

import com.ride.entity.User;
import com.ride.entity.Vehicle;
import com.ride.util.DatabaseConnection;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class VehicleDAO extends BaseDao {

	public static void saveVehicle(Vehicle vehicle) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.persist(vehicle);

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

	public static Vehicle findVehicleByNumber(String number) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Vehicle> query = em.createQuery("SELECT v FROM Vehicle v WHERE v.vehicle_no = :number",
					Vehicle.class);

			query.setParameter("number", number);

			try {

				return query.getSingleResult();

			} catch (NoResultException e) {

				return null;
			}

		} finally {

			em.close();
		}
	}

	public static Vehicle findVehicleByDriverId(int driverId) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Vehicle> query = em.createQuery("SELECT v FROM Vehicle v WHERE v.driver.id = :driverId",
					Vehicle.class);

			query.setParameter("driverId", driverId);

			try {

				return query.getSingleResult();

			} catch (NoResultException e) {

				return null;
			}

		} finally {

			em.close();
		}
	}

	public static void updateVehicle(Vehicle vehicle) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.merge(vehicle);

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

	public static List<Vehicle> findAllVehicles() {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();

		EntityManager em = emf.createEntityManager();

		try {

			TypedQuery<Vehicle> query = em.createQuery("SELECT v FROM Vehicle v", Vehicle.class);

			return query.getResultList();

		} finally {

			em.close();
		}
	}
	
	public static void deleteVehicle(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			Vehicle vehicle = em.find(Vehicle.class, id);

			if (vehicle != null) {
				em.remove(vehicle);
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
	
	public static Vehicle findVehicleById(int id) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {
			return em.find(Vehicle.class, id);

		} finally {
			em.close();
		}
	}

	public static void deleteVehicleSafely(int id) {
		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();
		try {
			et.begin();
			Vehicle v = em.find(Vehicle.class, id);
			if (v != null) {
				if (v.getDriver() != null) {
					v.getDriver().setVehicle(null);
					v.getDriver().setDriverStatus(com.ride.enums.DriverStatus.OFFLINE);
				}
				em.remove(v);
			}
			et.commit();
		} catch (Exception e) {
			if (et.isActive()) et.rollback();
			e.printStackTrace();
		} finally {
			em.close();
		}
	}
}
