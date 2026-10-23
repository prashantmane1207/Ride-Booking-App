package com.ride.service;

import java.util.List;
import java.util.Scanner;

import com.ride.dao.DriverDAO;
import com.ride.dao.UserDAO;
import com.ride.dao.VehicleDAO;
import com.ride.entity.Driver;
import com.ride.entity.User;
import com.ride.entity.Vehicle;

public class AdminService {
	public static void adminMenu(Scanner sc) {
		while (true) {
			System.out.println("================================");
			System.out.println("       ADMIN PANEL           ");
			System.out.println("================================");

			System.out.println("1. View All Users");
			System.out.println("2. View All Drivers");
			System.out.println("3. View All Vechicles");
			System.out.println("4. View All Rides");
			System.out.println("5. View All Transactions");
			System.out.println("6. Delete User");
			System.out.println("7. Delete Driver");
			System.out.println("8. Delete Vehicle");
			System.out.println("9. Back");

			System.out.print("Enter choice: ");
			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

			    System.out.println("All Users:");
			    AdminService.findAllUsers();
			    break;


			case 2:

			    System.out.println("All Drivers:");
			    AdminService.findAllDrivers();
			    break;


			case 3:

			    System.out.println("All Vehicles:");
			    AdminService.findAllVehicles();
			    break;


			case 4:

			    System.out.println("All Rides:");
			     RideService.findAllRides();
			    break;


			case 5:

			    System.out.println("All Transactions:");
			    TransactionsService.findAllTransactions();
			    break;


			case 6:

			    UserService.deleteUser(sc);
			    break;


			case 7:

			    DriverService.deleteDriver(sc);
			    break;


			case 8:

			    VehicleService.deleteVehicle(sc);
			    break;

			case 9:

			    return;


			default:

			    System.out.println("Invalid choice.");
			
			}
		}
	}

	public static List<Driver> findAllDrivers() {

		List<Driver> drivers = DriverDAO.findAllDrivers();

		if (drivers.isEmpty()) {
			System.out.println("No Drivers Found.");
			return drivers;
		}

		for (Driver d : drivers) {
			System.out.println("-----------------------------");
			System.out.println("Driver ID: " + d.getId());
			System.out.println("Driver Name: " + d.getName());
			System.out.println("Driver Email: " + d.getEmail());
			System.out.println("Driver Contact: " + d.getContact_no());
			System.out.println("Driver Status: " + d.getDriverStatus());
		}

		return drivers;
	}

	public static List<Vehicle> findAllVehicles() {

		List<Vehicle> vehicles = VehicleDAO.findAllVehicles();

		if (vehicles.isEmpty()) {
			System.out.println("No Vehicles Found.");
			return vehicles;
		}

		for (Vehicle v : vehicles) {

			System.out.println("-----------------------------");
			System.out.println("Vehicle ID: " + v.getId());
			System.out.println("Vehicle Number: " + v.getVehicle_no());
			System.out.println("Vehicle Type: " + v.getVehicleType());

			if (v.getDriver() != null) {
				System.out.println("Driver ID: " + v.getDriver().getId());
				System.out.println("Driver Name: " + v.getDriver().getName());
			} else {
				System.out.println("Driver: Not Assigned");
			}
		}

		return vehicles;
	}

	public static List<User> findAllUsers() {

		List<User> users = UserDAO.findAllUsers();

		if (users.isEmpty()) {
			System.out.println("No Users Found.");
			return users;
		}

		for (User u : users) {
			System.out.println("User ID: " + u.getId());
			System.out.println("Name: " + u.getName());
			System.out.println("Email: " + u.getEmail());
			System.out.println("--------------------------------------");
		}

		return users;
	}
	
}
