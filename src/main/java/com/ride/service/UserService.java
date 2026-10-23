package com.ride.service;

import java.util.List;
import java.util.Scanner;

import com.ride.dao.RideDAO;
import com.ride.dao.UserDAO;
import com.ride.entity.Ride;
import com.ride.entity.User;

public class UserService {

	public static void userMenu(Scanner sc) {

		while (true) {

			System.out.println("================================");
			System.out.println("          USER PANEL");
			System.out.println("================================");

			System.out.println("1. Register User");
			System.out.println("2. Login User");
			System.out.println("3. Back");

			System.out.print("Enter choice: ");
			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				registerUser(sc);

				break;

			case 2:

				User loggedInUser = loginUser(sc);

				if (loggedInUser != null) {
					userLoginMenu(sc, loggedInUser);
				}

				break;

			case 3:

				return;

			default:

				System.out.println("Invalid choice.");
			}
		}
	}

	public static void registerUser(Scanner sc) {

		User user = new User();

		System.out.println("--------------------------------");
		System.out.println("       USER REGISTRATION");
		System.out.println("--------------------------------");

		System.out.print("Enter Name: ");
		String name = sc.nextLine();
		user.setName(name);

		System.out.print("Enter Email: ");
		String email = sc.nextLine();

		User existingUser = UserDAO.findUserByEmailId(email);

		if (existingUser != null) {
			System.out.println("This Email Id is already registered.");
			return;
		}

		user.setEmail(email);

		System.out.print("Enter Password: ");
		String password = sc.nextLine();
		user.setPassword(password);

		UserService.saveUser(user);
	}

	public static User loginUser(Scanner sc) {

		System.out.println("--------------------------------");
		System.out.println("          USER LOGIN");
		System.out.println("--------------------------------");

		while (true) {

			System.out.print("Enter Email Id: ");
			String emailId = sc.nextLine();

			User user = UserDAO.findUserByEmailId(emailId);

			if (user == null) {

				System.out.println("User EmailId Not Found. Please check EmailId or Register First.");

				System.out.println("1. Try Again");
				System.out.println("2. Back");

				System.out.print("Enter choice: ");
				int choice = sc.nextInt();
				sc.nextLine();

				if (choice == 2) {
					return null;
				}

				continue;
			}

			System.out.println("User EmailId Found.");

			System.out.print("Enter Password: ");
			String password = sc.nextLine();

			if (password.equals(user.getPassword())) {

				System.out.println("Successfully Login Completed.");
				System.out.println("Welcome " + user.getName() + "!");

				return user;

			} else {

				System.out.println("Wrong Password.");

				System.out.println("1. Try Again");
				System.out.println("2. Back");

				System.out.print("Enter choice: ");
				int choice = sc.nextInt();
				sc.nextLine();

				if (choice == 2) {
					return null;
				}
			}
		}
	}

	public static void userLoginMenu(Scanner sc, User user) {

		while (true) {

			System.out.println();
			System.out.println("================================");
			System.out.println("          USER MENU");
			System.out.println("================================");

			System.out.println("Logged in User: " + user.getName());
			System.out.println("User ID: " + user.getId());

			System.out.println("--------------------------------");

			System.out.println("1. Book Ride");
			System.out.println("2. View My Ride History");
			System.out.println("3. Update My Data");
			System.out.println("4. Logout");

			System.out.print("Enter choice: ");

			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				RideService.bookRide(sc, user);

				break;

			case 2:

				checkRideHistory(user.getId());

				break;

			case 3:

				updateUser(user.getId(), sc);

				user = UserDAO.findUserById(user.getId());

				break;

			case 4:

				System.out.println("User Logged Out Successfully.");

				return;

			default:

				System.out.println("Invalid choice.");
			}
		}
	}

	public static void saveUser(User user) {

		UserDAO.saveUser(user);

		System.out.println("User Successfully Saved.");
	}

	public static void checkRideHistory(int id) {

		List<Ride> allRidesOfUser = UserDAO.findAllRidesOfUser(id);

		if (allRidesOfUser == null || allRidesOfUser.isEmpty()) {

			System.out.println("--------------------------------");
			System.out.println("No rides found for this user.");
			System.out.println("--------------------------------");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("         MY RIDE HISTORY");
		System.out.println("--------------------------------");

		for (Ride ride : allRidesOfUser) {

			System.out.println("Ride ID: " + ride.getId());
			System.out.println("Source: " + ride.getSource());
			System.out.println("Destination: " + ride.getDestination());
			System.out.println("Fare: " + ride.getFare());
			System.out.println("Ride Status: " + ride.getRideStatus());

			System.out.println("--------------------------------");
		}
	}

	public static void updateUser(int id, Scanner sc) {

		User user = UserDAO.findUserById(id);

		if (user == null) {

			System.out.println("User Not Found.");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("       UPDATE MY DATA");
		System.out.println("--------------------------------");

		System.out.println("1. Name");
		System.out.println("2. Email Id");
		System.out.println("3. Password");
		System.out.println("4. Back");

		System.out.print("Enter choice: ");

		int choice = sc.nextInt();
		sc.nextLine();

		switch (choice) {

		case 1:

			System.out.print("Enter New Name: ");

			String name = sc.nextLine();

			user.setName(name);

			break;

		case 2:

			System.out.print("Enter New Email Id: ");

			String newEmail = sc.nextLine();

			User existingUser = UserDAO.findUserByEmailId(newEmail);

			if (existingUser != null && existingUser.getId() != user.getId()) {

				System.out.println("This Email Id is already used.");

				return;
			}

			user.setEmail(newEmail);

			break;

		case 3:

			System.out.print("Enter New Password: ");

			String password = sc.nextLine();

			user.setPassword(password);

			break;

		case 4:

			return;

		default:

			System.out.println("Invalid choice.");

			return;
		}

		UserDAO.updateUser(user);

		System.out.println("User Data Updated Successfully.");
	}

	public static void deleteUser(Scanner sc) {

		System.out.print("Enter User ID to delete: ");
		int id = sc.nextInt();
		sc.nextLine();

		User user = UserDAO.findUserById(id);

		if (user == null) {

			System.out.println("User Not Found.");
			return;
		}

		System.out.println("--------------------------------");
		System.out.println("User ID: " + user.getId());
		System.out.println("Name: " + user.getName());
		System.out.println("Email: " + user.getEmail());
		System.out.println("--------------------------------");

		System.out.print("Are you sure you want to delete this user? (yes/no): ");
		String choice = sc.nextLine();

		if (!choice.equalsIgnoreCase("yes")) {

			System.out.println("Delete Operation Cancelled.");
			return;
		}

		UserDAO.deleteUser(id);

		System.out.println("User Deleted Successfully.");
	}
}