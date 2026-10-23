package com.ride.main;

import java.util.Scanner;

import com.ride.service.AdminService;
import com.ride.service.DriverService;
import com.ride.service.UserService;

public class RideBookingAppDriver {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		while (true) {

			System.out.println();
			System.out.println("================================");
			System.out.println("       RIDE BOOKING APP");
			System.out.println("================================");

			System.out.println("1. ADMIN PANEL");
			System.out.println("2. USER PANEL");
			System.out.println("3. DRIVER PANEL");
			System.out.println("4. EXIT");

			System.out.print("Enter choice: ");

			int choice = sc.nextInt();
			sc.nextLine();

			switch (choice) {

			case 1:

				AdminService.adminMenu(sc);

				break;

			case 2:

				UserService.userMenu(sc);

				break;

			case 3:

				DriverService.driverMenu(sc);

				break;

			case 4:

				System.out.println("Thank You for using Ride Booking App.");

				sc.close();

				return;

			default:

				System.out.println("Invalid choice.");
			}
		}
	}
}