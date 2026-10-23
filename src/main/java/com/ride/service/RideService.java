package com.ride.service;

import java.util.List;
import java.util.Scanner;

import com.ride.dao.DriverDAO;
import com.ride.dao.RideDAO;
import com.ride.entity.Driver;
import com.ride.entity.Ride;
import com.ride.entity.User;
import com.ride.entity.Vehicle;
import com.ride.enums.DriverStatus;
import com.ride.enums.RideStatus;

public class RideService {

	public static void bookRide(Scanner sc, User user) {

		System.out.println("--------------------------------");
		System.out.println("          BOOK RIDE");
		System.out.println("--------------------------------");

		System.out.print("Enter Source: ");
		String source = sc.nextLine();

		System.out.print("Enter Destination: ");
		String destination = sc.nextLine();

		List<Driver> drivers = DriverDAO.findAvailableDrivers();

		if (drivers == null || drivers.isEmpty()) {
			System.out.println("No drivers are currently available.");
			return;
		}

		Driver driver = drivers.get(0);

		System.out.println("--------------------------------");
		System.out.println("Driver Found");
		System.out.println("--------------------------------");

		System.out.println("Driver ID: " + driver.getId());
		System.out.println("Driver Name: " + driver.getName());
		System.out.println("Driver Contact: " + driver.getContact_no());

		Vehicle vehicle = driver.getVehicle();

		if (vehicle != null) {
			System.out.println("Vehicle Number: " + vehicle.getVehicle_no());
			System.out.println("Vehicle Type: " + vehicle.getVehicleType());
		} else {
			System.out.println("Vehicle: Not Assigned");
		}

		System.out.print("Enter Fare: ");
		double fare = sc.nextDouble();
		sc.nextLine();

		Ride ride = new Ride();

		ride.setSource(source);
		ride.setDestination(destination);
		ride.setFare(fare);
		ride.setRideStatus(RideStatus.BOOKED);

		ride.setUser(user);
		ride.setDriver(driver);

		RideDAO.saveRide(ride);

		driver.setDriverStatus(DriverStatus.BUSY);
		DriverDAO.updateDriver(driver);

		System.out.println("--------------------------------");
		System.out.println("Ride Booked Successfully.");
		System.out.println("Ride Status: " + ride.getRideStatus());
		System.out.println("Driver: " + driver.getName());
		System.out.println("--------------------------------");
	}

	public static void viewUserRides(User user) {

		List<Ride> rides = RideDAO.findRidesByUserId(user.getId());

		if (rides == null || rides.isEmpty()) {

			System.out.println("No rides found.");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("          MY RIDES");
		System.out.println("--------------------------------");

		for (Ride ride : rides) {

			System.out.println("Ride ID: " + ride.getId());
			System.out.println("Source: " + ride.getSource());
			System.out.println("Destination: " + ride.getDestination());
			System.out.println("Fare: " + ride.getFare());
			System.out.println("Status: " + ride.getRideStatus());

			if (ride.getDriver() != null) {

				System.out.println("Driver: " + ride.getDriver().getName());

			} else {

				System.out.println("Driver: Not Assigned");
			}

			System.out.println("--------------------------------");
		}
	}

	public static void viewDriverRides(Driver driver) {

		List<Ride> rides = RideDAO.findRidesByDriverId(driver.getId());

		if (rides == null || rides.isEmpty()) {

			System.out.println("No rides found.");

			return;
		}

		System.out.println("--------------------------------");
		System.out.println("          MY RIDES");
		System.out.println("--------------------------------");

		for (Ride ride : rides) {

			System.out.println("Ride ID: " + ride.getId());
			System.out.println("Source: " + ride.getSource());
			System.out.println("Destination: " + ride.getDestination());
			System.out.println("Fare: " + ride.getFare());
			System.out.println("Status: " + ride.getRideStatus());

			if (ride.getUser() != null) {

				System.out.println("User: " + ride.getUser().getName());
			}

			System.out.println("--------------------------------");
		}
	}

	public static void updateRideStatus(int rideId, RideStatus status) {

		Ride ride = RideDAO.findRideById(rideId);

		if (ride == null) {

			System.out.println("Ride Not Found.");

			return;
		}

		ride.setRideStatus(status);

		if (status == RideStatus.COMPLETED || status == RideStatus.CANCELLED || status == RideStatus.REJECTED) {

			Driver driver = ride.getDriver();

			if (driver != null) {

				driver.setDriverStatus(DriverStatus.AVAILABLE);

				DriverDAO.updateDriver(driver);
			}
		}

		RideDAO.updateRide(ride);

		System.out.println("Ride Status Updated Successfully.");
	}

	public static List<Ride> findAllRides() {

		List<Ride> rides = RideDAO.findAllRides();

		if (rides == null || rides.isEmpty()) {

			System.out.println("No Rides Found.");

			return rides;
		}

		for (Ride ride : rides) {

			System.out.println("--------------------------------");

			System.out.println("Ride ID: " + ride.getId());
			System.out.println("Source: " + ride.getSource());
			System.out.println("Destination: " + ride.getDestination());
			System.out.println("Fare: " + ride.getFare());
			System.out.println("Status: " + ride.getRideStatus());

			if (ride.getUser() != null) {
				System.out.println("User ID: " + ride.getUser().getId());
			}

			if (ride.getDriver() != null) {
				System.out.println("Driver ID: " + ride.getDriver().getId());
			}
		}

		System.out.println("--------------------------------");

		return rides;
	}

	public static void acceptRide(int rideId, int driverId) {

		Ride ride = RideDAO.findRideById(rideId);

		if (ride == null) {
			System.out.println("Ride Not Found.");
			return;
		}

		if (ride.getDriver() == null || ride.getDriver().getId() != driverId) {

			System.out.println("This Ride is not assigned to this Driver.");
			return;
		}

		if (ride.getRideStatus() != RideStatus.BOOKED) {
			System.out.println("Ride cannot be accepted. Current Status: " + ride.getRideStatus());
			return;
		}

		ride.setRideStatus(RideStatus.ACCEPTED);

		RideDAO.updateRide(ride);

		System.out.println("Ride Accepted Successfully.");
	}

	public static void rejectRide(int rideId, int driverId) {

		Ride ride = RideDAO.findRideById(rideId);

		if (ride == null) {
			System.out.println("Ride Not Found.");
			return;
		}

		if (ride.getDriver() == null || ride.getDriver().getId() != driverId) {

			System.out.println("This Ride is not assigned to this Driver.");
			return;
		}

		if (ride.getRideStatus() != RideStatus.BOOKED) {
			System.out.println("Ride cannot be rejected. Current Status: " + ride.getRideStatus());
			return;
		}

		ride.setRideStatus(RideStatus.REJECTED);

		RideDAO.updateRide(ride);

		Driver driver = ride.getDriver();
		driver.setDriverStatus(DriverStatus.AVAILABLE);

		DriverDAO.updateDriver(driver);

		System.out.println("Ride Rejected Successfully.");
	}
	
	public static void startRide(int rideId, int driverId) {

	    Ride ride = RideDAO.findRideById(rideId);

	    if (ride == null) {
	        System.out.println("Ride Not Found.");
	        return;
	    }

	    if (ride.getDriver() == null ||
	            ride.getDriver().getId() != driverId) {

	        System.out.println("This Ride is not assigned to you.");
	        return;
	    }

	    if (ride.getRideStatus() != RideStatus.ACCEPTED) {
	        System.out.println("Ride cannot be started.");
	        System.out.println("Ride must be ACCEPTED first.");
	        return;
	    }

	    ride.setRideStatus(RideStatus.STARTED);

	    RideDAO.updateRide(ride);

	    System.out.println("Ride Started Successfully.");
	}
	
	public static void completeRide(int rideId, int driverId) {

	    Ride ride = RideDAO.findRideById(rideId);

	    if (ride == null) {
	        System.out.println("Ride Not Found.");
	        return;
	    }

	    if (ride.getDriver() == null ||
	            ride.getDriver().getId() != driverId) {

	        System.out.println("This Ride is not assigned to you.");
	        return;
	    }

	    if (ride.getRideStatus() != RideStatus.STARTED) {
	        System.out.println("Ride cannot be completed.");
	        System.out.println("Ride must be STARTED first.");
	        return;
	    }

	    ride.setRideStatus(RideStatus.COMPLETED);

	    RideDAO.updateRide(ride);

	    Driver driver = ride.getDriver();

	    driver.setDriverStatus(DriverStatus.AVAILABLE);

	    DriverDAO.updateDriver(driver);

	    System.out.println("Ride Completed Successfully.");
	}
}
