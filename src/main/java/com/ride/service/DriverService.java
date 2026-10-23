package com.ride.service;

import java.util.Scanner;

import com.ride.dao.DriverDAO;
import com.ride.dao.RideDAO;
import com.ride.dao.UserDAO;
import com.ride.entity.Driver;
import com.ride.entity.Ride;
import com.ride.entity.User;
import com.ride.enums.DriverStatus;

public class DriverService {

	public static void driverMenu(Scanner sc) {

		while (true) {

			System.out.println("================================");
			System.out.println("          DRIVER PANEL");
			System.out.println("================================");

			System.out.println("1. Register Driver");
			System.out.println("2. Login Driver");
			System.out.println("3. Back");

			System.out.print("Enter choice: ");

			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				registerDriver(sc);

				break;

			case 2:

				Driver driver = loginDriver(sc);

				if (driver != null) {
					driverLoginMenu(sc, driver);
				}

				break;

			case 3:

				return;

			default:

				System.out.println("Invalid Choice.");
			}
		}
	}

	public static void registerDriver(Scanner sc) {

		Driver driver = new Driver();

		System.out.println("--------------------------------");
		System.out.println("        DRIVER REGISTRATION");
		System.out.println("--------------------------------");

		System.out.print("Enter Driver Name: ");
		driver.setName(sc.nextLine());

		System.out.print("Enter Email Id: ");
		driver.setEmail(sc.nextLine());

		System.out.print("Enter Contact Number: ");
		String contact = sc.nextLine();

		while (!contact.matches("[0-9]{10}")) {

			System.out.println("Wrong! Enter 10 digit contact number.");

			System.out.print("Enter Contact Number: ");
			contact = sc.nextLine();
		}

		driver.setContact_no(contact);

		driver.setDriverStatus(DriverStatus.OFFLINE);

		DriverDAO.saveDriver(driver);

		System.out.println("Driver Registered Successfully.");
		System.out.println("Your Driver ID is: " + driver.getId());
	}

	public static Driver loginDriver(Scanner sc) {

		System.out.println("--------------------------------");
		System.out.println("          DRIVER LOGIN");
		System.out.println("--------------------------------");

		while (true) {

			System.out.print("Enter Driver ID: ");
			int id = sc.nextInt();
			sc.nextLine();

			Driver driver = DriverDAO.findDriverById(id);

			if (driver == null) {

				System.out.println("Driver Not Found.");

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

			System.out.println("Driver Found.");
			System.out.println("Welcome " + driver.getName() + "!");

			return driver;
		}
	}

	public static void driverLoginMenu(Scanner sc, Driver driver) {

		while (true) {

			System.out.println();
			System.out.println("================================");
			System.out.println("          DRIVER MENU");
			System.out.println("================================");

			System.out.println("Driver Name: " + driver.getName());
			System.out.println("Driver ID: " + driver.getId());
			System.out.println("Driver Status: " + driver.getDriverStatus());

			System.out.println("--------------------------------");

			System.out.println("1. Manage My Vehicle");
			System.out.println("2. View My Rides");
			System.out.println("3. Accept Ride");
			System.out.println("4. Reject Ride");
			System.out.println("5. Start Ride");
			System.out.println("6. Complete Ride");
			System.out.println("7. Update Driver");
			System.out.println("8. Logout");

			System.out.print("Enter choice: ");

			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				VehicleService.vehicleMenu(sc, driver);

				driver = DriverDAO.findDriverById(driver.getId());

				break;

			case 2:

				RideService.viewDriverRides(driver);

				break;

			case 3:

				System.out.print("Enter Ride ID: ");
				int acceptRideId = sc.nextInt();
				sc.nextLine();

				RideService.acceptRide(acceptRideId, driver.getId());

				break;

			case 4:

				System.out.print("Enter Ride ID: ");
				int rejectRideId = sc.nextInt();
				sc.nextLine();

				RideService.rejectRide(rejectRideId, driver.getId());

				break;

			case 5:

				System.out.print("Enter Ride ID: ");
				int startRideId = sc.nextInt();
				sc.nextLine();

				RideService.startRide(startRideId, driver.getId());

				break;

			case 6:

				System.out.print("Enter Ride ID: ");
				int completeRideId = sc.nextInt();
				sc.nextLine();

				RideService.completeRide(completeRideId, driver.getId());

				break;

			case 7:

				updateDriver(driver.getId(), sc);

				driver = DriverDAO.findDriverById(driver.getId());

				break;

			case 8:

				System.out.println("Driver Logged Out Successfully.");

				return;

			default:

				System.out.println("Invalid Choice.");
			}
		}
	}

	public static void updateDriver(int id, Scanner sc) {

		Driver driver = DriverDAO.findDriverById(id);

		if (driver == null) {

			System.out.println("Driver Not Found.");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("        UPDATE DRIVER");
		System.out.println("--------------------------------");

		System.out.println("1. Driver Name");
		System.out.println("2. Email Id");
		System.out.println("3. Contact Number");
		System.out.println("4. Driver Status");
		System.out.println("5. Back");

		System.out.print("Enter choice: ");

		int choice = sc.nextInt();
		sc.nextLine();

		switch (choice) {

		case 1:

			System.out.print("Enter New Driver Name: ");

			driver.setName(sc.nextLine());

			break;

		case 2:

			System.out.print("Enter New Email Id: ");

			driver.setEmail(sc.nextLine());

			break;

		case 3:

			System.out.print("Enter New Contact Number: ");

			String contact = sc.nextLine();

			while (!contact.matches("[0-9]{10}")) {

				System.out.println("Wrong! Enter 10 digit contact number.");

				System.out.print("Enter Contact Number: ");

				contact = sc.nextLine();
			}

			driver.setContact_no(contact);

			break;

		case 4:

			System.out.print("Enter Driver Status (BUSY, AVAILABLE, OFFLINE): ");

			String status = sc.nextLine();

			try {

				driver.setDriverStatus(DriverStatus.valueOf(status.toUpperCase()));

			} catch (IllegalArgumentException e) {

				System.out.println("Invalid Driver Status.");

				return;
			}

			break;

		case 5:

			return;

		default:

			System.out.println("Invalid Choice.");

			return;
		}

		DriverDAO.updateDriver(driver);

		System.out.println("Driver Data Updated Successfully.");
	}
	
	public static void deleteDriver(Scanner sc) {

		System.out.print("Enter Driver ID to delete: ");
		int id = sc.nextInt();
		sc.nextLine();

		Driver driver = DriverDAO.findDriverById(id);

		if (driver == null) {

			System.out.println("Driver Not Found.");
			return;
		}

		System.out.println("--------------------------------");
		System.out.println("Driver ID: " + driver.getId());
		System.out.println("Name: " + driver.getName());
		System.out.println("Email: " + driver.getEmail());
		System.out.println("--------------------------------");

		System.out.print("Are you sure you want to delete this driver? (yes/no): ");
		String choice = sc.nextLine();

		if (!choice.equalsIgnoreCase("yes")) {

			System.out.println("Delete Operation Cancelled.");
			return;
		}

		DriverDAO.deleteDriver(id);

		System.out.println("driver Deleted Successfully.");
	}
}