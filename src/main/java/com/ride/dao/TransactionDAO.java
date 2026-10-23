package com.ride.dao;

import java.util.List;

import com.ride.entity.Transaction;
import com.ride.util.DatabaseConnection;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

public class TransactionDAO extends BaseDao {

	public static void saveTransaction(Transaction transaction) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.persist(transaction);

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

	public static List<Transaction> findAllTransactionsOfUser(int userId) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {

			return em.createQuery("SELECT t FROM Transaction t WHERE t.user.id = :userId", Transaction.class)
					.setParameter("userId", userId).getResultList();

		} catch (Exception e) {

			e.printStackTrace();

			return null;

		} finally {

			em.close();
		}
	}

	public static Transaction findTransactionById(int id) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {

			return em.find(Transaction.class, id);

		} catch (Exception e) {

			e.printStackTrace();

			return null;

		} finally {

			em.close();
		}
	}

	public static void updateTransaction(Transaction transaction) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.merge(transaction);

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

	public static void deleteTransaction(Transaction transaction) {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		EntityTransaction et = em.getTransaction();

		try {

			et.begin();

			em.remove(em.contains(transaction) ? transaction : em.merge(transaction));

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

	public static List<Transaction> findAllTransactions() {

		EntityManagerFactory emf = DatabaseConnection.getEntityManagerFactory();
		EntityManager em = emf.createEntityManager();
		try {

			return em.createQuery("SELECT t FROM Transaction t", Transaction.class).getResultList();

		} catch (Exception e) {

			e.printStackTrace();
			return null;

		} finally {

			em.close();
		}
	}
}