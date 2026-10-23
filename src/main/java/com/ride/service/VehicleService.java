package com.ride.service;

import java.util.Scanner;

import com.ride.dao.UserDAO;
import com.ride.dao.VehicleDAO;
import com.ride.entity.Driver;
import com.ride.entity.User;
import com.ride.entity.Vehicle;
import com.ride.enums.VehicleType;

public class VehicleService {

	public static void vehicleMenu(Scanner sc, Driver driver) {

		while (true) {

			System.out.println("================================");
			System.out.println("       VEHICLE MANAGEMENT");
			System.out.println("================================");

			System.out.println("Driver: " + driver.getName());
			System.out.println("Driver ID: " + driver.getId());

			System.out.println("--------------------------------");

			System.out.println("1. Add Vehicle");
			System.out.println("2. View Vehicle");
			System.out.println("3. Update Vehicle");
			System.out.println("4. Back");

			System.out.print("Enter choice: ");
			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				if (driver.getVehicle() != null) {
					System.out.println("You already have a vehicle.");
					break;
				}

				addVehicle(sc, driver);

				break;

			case 2:

				viewVehicle(driver);

				break;

			case 3:

				updateVehicle(sc, driver);

				break;

			case 4:

				return;

			default:

				System.out.println("Invalid Choice.");
			}
		}
	}

	public static void addVehicle(Scanner sc, Driver driver) {

		Vehicle vehicle = new Vehicle();

		String vehicleNumber;

		while (true) {

			System.out.print("Enter Vehicle Number: ");

			vehicleNumber = sc.nextLine().toUpperCase();

			if (!vehicleNumber.matches("^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$")) {
				System.out.println("Wrong! Enter vehicle number like MH12AB1234.");
				continue;
			}

			Vehicle existingVehicle = VehicleDAO.findVehicleByNumber(vehicleNumber);

			if (existingVehicle != null) {
				System.out.println("Vehicle with this number already exists.");
				continue;
			}

			break;
		}

		vehicle.setVehicle_no(vehicleNumber);

		VehicleType type = selectVehicleType(sc);

		if (type == null) {
			return;
		}

		vehicle.setVehicleType(type);

		vehicle.setDriver(driver);
		driver.setVehicle(vehicle);

		VehicleDAO.saveVehicle(vehicle);

		System.out.println("Vehicle Added Successfully.");
	}

	public static Vehicle viewVehicle(Driver driver) {

		Vehicle vehicle = driver.getVehicle();

		if (vehicle == null) {
			vehicle = VehicleDAO.findVehicleByDriverId(driver.getId());
		}

		if (vehicle == null) {
			System.out.println("No Vehicle Assigned.");
			return null;
		}

		System.out.println("--------------------------------");
		System.out.println("Vehicle ID: " + vehicle.getId());
		System.out.println("Vehicle Number: " + vehicle.getVehicle_no());
		System.out.println("Vehicle Type: " + vehicle.getVehicleType());
		System.out.println("Driver ID: " + driver.getId());
		System.out.println("Driver Name: " + driver.getName());
		System.out.println("--------------------------------");

		return vehicle;
	}

	public static void updateVehicle(Scanner sc, Driver driver) {

		Vehicle vehicle = driver.getVehicle();

		if (vehicle == null) {
			System.out.println("No Vehicle Assigned.");
			return;
		}

		System.out.println("--------------------------------");
		System.out.println("Current Vehicle Number: " + vehicle.getVehicle_no());
		System.out.println("Current Vehicle Type: " + vehicle.getVehicleType());
		System.out.println("--------------------------------");

		System.out.println("1. Update Vehicle Number");
		System.out.println("2. Update Vehicle Type");
		System.out.println("3. Back");

		System.out.print("Enter choice: ");
		int choice = sc.nextInt();
		sc.nextLine();

		switch (choice) {

		case 1:

			String newNumber;

			while (true) {

				System.out.print("Enter New Vehicle Number: ");

				newNumber = sc.nextLine().toUpperCase();

				if (!newNumber.matches("^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$")) {

					System.out.println("Wrong! Enter vehicle number like MH12AB1234.");

					continue;
				}

				Vehicle existingVehicle = VehicleDAO.findVehicleByNumber(newNumber);

				if (existingVehicle != null && existingVehicle.getId() != vehicle.getId()) {

					System.out.println("This Vehicle Number Already Exists.");

					continue;
				}

				break;
			}

			vehicle.setVehicle_no(newNumber);

			break;

		case 2:

			VehicleType type = selectVehicleType(sc);

			if (type == null) {
				return;
			}

			vehicle.setVehicleType(type);

			break;

		case 3:

			return;

		default:

			System.out.println("Invalid Choice.");
			return;
		}

		vehicle.setDriver(driver);
		driver.setVehicle(vehicle);

		VehicleDAO.updateVehicle(vehicle);

		System.out.println("Vehicle Updated Successfully.");
	}

	public static VehicleType selectVehicleType(Scanner sc) {

		System.out.println("Select Vehicle Type:");
		System.out.println("1. Bike");
		System.out.println("2. Auto");
		System.out.println("3. Car");

		System.out.print("Enter choice: ");
		int choice = sc.nextInt();
		sc.nextLine();

		switch (choice) {

		case 1:
			return VehicleType.BIKE;

		case 2:
			return VehicleType.AUTO;

		case 3:
			return VehicleType.CAR;

		default:
			System.out.println("Invalid Vehicle Type.");
			return null;
		}
	}
	public static void deleteVehicle(Scanner sc) {

		System.out.print("Enter vehicle ID to delete: ");
		int id = sc.nextInt();
		sc.nextLine();

		Vehicle vehicle= VehicleDAO.findVehicleById(id);

		if (vehicle == null) {

			System.out.println("vehicle Not Found.");
			return;
		}

		System.out.println("--------------------------------");
		System.out.println("vehicle ID: " +vehicle.getId());
		System.out.println("Number: " + vehicle.getVehicle_no());
		System.out.println("Type: " + vehicle.getVehicleType());
		System.out.println("--------------------------------");

		System.out.print("Are you sure you want to delete this vehicle? (yes/no): ");
		String choice = sc.nextLine();

		if (!choice.equalsIgnoreCase("yes")) {

			System.out.println("Delete Operation Cancelled.");
			return;
		}
		
		VehicleDAO.deleteVehicle(id);

		System.out.println("vehicle Deleted Successfully.");
	}
}