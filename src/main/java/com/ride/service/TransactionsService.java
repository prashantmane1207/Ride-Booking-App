package com.ride.service;

import java.util.List;

import com.ride.dao.TransactionDAO;
import com.ride.entity.Transaction;
import com.ride.entity.User;
import com.ride.enums.TransactionType;

public class TransactionsService {

	public static void createTransaction(User user, TransactionType type) {

		Transaction transaction = new Transaction();

		transaction.setTransactionType(type);
		transaction.setUser(user);

		TransactionDAO.saveTransaction(transaction);

		System.out.println("Transaction Saved Successfully.");
	}

	public static void viewTransactionHistory(User user) {

		List<Transaction> transactions = TransactionDAO.findAllTransactionsOfUser(user.getId());

		if (transactions == null || transactions.isEmpty()) {

			System.out.println("--------------------------------");
			System.out.println("No transactions found.");
			System.out.println("--------------------------------");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("      TRANSACTION HISTORY");
		System.out.println("--------------------------------");

		for (Transaction transaction : transactions) {

			System.out.println("Transaction ID: " + transaction.getId());
			System.out.println("Transaction Type: " + transaction.getTransactionType());

			System.out.println("--------------------------------");
		}
	}

	public static Transaction getTransactionById(int id) {

		return TransactionDAO.findTransactionById(id);
	}

	public static List<Transaction> findAllTransactions() {

		List<Transaction> transactions = TransactionDAO.findAllTransactions();

		if (transactions == null || transactions.isEmpty()) {

			System.out.println("No Transactions Found.");

			return transactions;
		}

		for (Transaction t : transactions) {

			System.out.println("-----------------------------");

			System.out.println("Transaction ID: " + t.getId());

			System.out.println("Transaction Type: " + t.getTransactionType());

			if (t.getUser() != null) {

				System.out.println("User ID: " + t.getUser().getId());

				System.out.println("User Name: " + t.getUser().getName());

				System.out.println("User Email: " + t.getUser().getEmail());

			} else {

				System.out.println("User: Not Assigned");
			}
		}

		return transactions;
	}

	public static void findUserTransactions(User user) {

		List<Transaction> transactions = TransactionDAO.findAllTransactionsOfUser(user.getId());

		if (transactions == null || transactions.isEmpty()) {

			System.out.println("--------------------------------");
			System.out.println("No Transactions Found.");
			System.out.println("--------------------------------");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("       MY TRANSACTION HISTORY");
		System.out.println("--------------------------------");

		for (Transaction t : transactions) {

			System.out.println("Transaction ID: " + t.getId());

			System.out.println("Transaction Type: " + t.getTransactionType());

			System.out.println("User ID: " + t.getUser().getId());

			System.out.println("User Name: " + t.getUser().getName());

			System.out.println("--------------------------------");
		}
	}
}
