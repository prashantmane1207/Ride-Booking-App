package com.ride.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.ride.dao.DriverDAO;
import com.ride.dao.RideDAO;
import com.ride.dao.TransactionDAO;
import com.ride.dao.UserDAO;
import com.ride.dao.VehicleDAO;
import com.ride.entity.Driver;
import com.ride.entity.Ride;
import com.ride.entity.Transaction;
import com.ride.entity.User;
import com.ride.entity.Vehicle;
import com.ride.enums.DriverStatus;
import com.ride.enums.RideStatus;
import com.ride.enums.TransactionType;
import com.ride.enums.VehicleType;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/** All /api/... routes. Business rules mirror the console services. */
public class Api implements HttpHandler {

	private static final String ADMIN_PASSWORD = System.getenv("RIDE_ADMIN_PASSWORD") != null
			? System.getenv("RIDE_ADMIN_PASSWORD") : "admin123";

	private static final String PASS_RE = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[*&%$#@!+=])[A-Za-z\\d*&%$#@!+=]{8,20}$";
	private static final String EMAIL_RE = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
	private static final String VEH_RE = "^[A-Z]{2}[0-9]{2}[A-Z]{2}[0-9]{4}$";

	private static class Session {
		final String role;
		final int id;
		Session(String role, int id) { this.role = role; this.id = id; }
	}

	private static class ApiException extends RuntimeException {
		private static final long serialVersionUID = 1L;
		final int code;
		ApiException(int code, String msg) { super(msg); this.code = code; }
	}

	private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();
	private static final Object BOOKING_LOCK = new Object();

	// ---------------------------------------------------------------- entry

	@Override
	public void handle(HttpExchange ex) throws IOException {
		int code = 200;
		Object out;
		try {
			String path = ex.getRequestURI().getPath().substring(4); // strip "/api"
			String method = ex.getRequestMethod();
			Map<String, String> p = params(ex);
			String[] seg = path.replaceAll("^/|/$", "").split("/");
			Session s = SESSIONS.get(String.valueOf(ex.getRequestHeaders().getFirst("X-Token")));
			out = route(method, seg, p, s);
		} catch (ApiException e) {
			code = e.code;
			out = err(e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			code = 500;
			out = err("Something went wrong on the server. " + e.getClass().getSimpleName());
		}
		byte[] data = Json.write(out).getBytes(StandardCharsets.UTF_8);
		ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
		ex.sendResponseHeaders(code, data.length);
		ex.getResponseBody().write(data);
		ex.close();
	}

	private Object route(String m, String[] seg, Map<String, String> p, Session s) {
		String a = seg[0];
		String b = seg.length > 1 ? seg[1] : "";

		// ---- public
		if (a.equals("availability")) return availability();
		if (a.equals("register") && b.equals("user")) return registerUser(p);
		if (a.equals("register") && b.equals("driver")) return registerDriver(p);
		if (a.equals("login")) return login(b, p);
		if (a.equals("logout")) { return ok(); }

		// ---- rider
		if (a.equals("user")) {
			User u = needUser(s);
			if (b.equals("me") && m.equals("GET")) return userDto(u);
			if (b.equals("me") && m.equals("PUT")) return updateUser(u, p);
			if (b.equals("rides") && seg.length == 2 && m.equals("GET")) return userRides(u);
			if (b.equals("rides") && seg.length == 2 && m.equals("POST")) return bookRide(u, p);
			if (b.equals("rides") && seg.length == 4 && seg[3].equals("cancel")) return cancelRide(u, num(seg[2]));
			if (b.equals("payments")) return payments(u);
		}

		// ---- driver
		if (a.equals("driver")) {
			Driver d = needDriver(s);
			if (b.equals("me") && m.equals("GET")) return driverDto(d);
			if (b.equals("me") && m.equals("PUT")) return updateDriver(d, p);
			if (b.equals("status")) return setStatus(d, p);
			if (b.equals("vehicle")) return saveVehicle(d, p);
			if (b.equals("rides") && seg.length == 2) return driverRides(d);
			if (b.equals("rides") && seg.length == 4) return rideAction(d, num(seg[2]), seg[3]);
		}

		// ---- admin
		if (a.equals("admin")) {
			needAdmin(s);
			if (m.equals("GET")) return adminList(b);
			if (m.equals("DELETE") && seg.length == 3) return adminDelete(b, num(seg[2]));
		}
		throw new ApiException(404, "No such endpoint.");
	}

	// ---------------------------------------------------------------- auth

	private Object login(String who, Map<String, String> p) {
		String token = UUID.randomUUID().toString();
		Map<String, Object> r = new LinkedHashMap<>();
		if (who.equals("user")) {
			User u = UserDAO.findUserByEmailId(req(p, "email").toLowerCase());
			if (u == null) throw new ApiException(404, "No account with that email. Please sign up first.");
			if (!u.getPassword().equals(req(p, "password"))) throw new ApiException(401, "Wrong password.");
			SESSIONS.put(token, new Session("user", u.getId()));
			r.put("user", userDto(u));
		} else if (who.equals("driver")) {
			Driver d = DriverDAO.findDriverById((int) num(req(p, "id")));
			if (d == null || !d.getContact_no().equals(req(p, "contact")))
				throw new ApiException(401, "Driver ID and mobile number don't match.");
			SESSIONS.put(token, new Session("driver", d.getId()));
			r.put("driver", driverDto(d));
		} else if (who.equals("admin")) {
			if (!ADMIN_PASSWORD.equals(req(p, "password"))) throw new ApiException(401, "Wrong admin password.");
			SESSIONS.put(token, new Session("admin", 0));
		} else {
			throw new ApiException(404, "Unknown login type.");
		}
		r.put("token", token);
		return r;
	}

	private User needUser(Session s) {
		if (s == null || !s.role.equals("user")) throw new ApiException(401, "Please log in as a rider.");
		User u = UserDAO.findUserById(s.id);
		if (u == null) throw new ApiException(401, "Your account no longer exists.");
		return u;
	}

	private Driver needDriver(Session s) {
		if (s == null || !s.role.equals("driver")) throw new ApiException(401, "Please log in as a driver.");
		Driver d = DriverDAO.findDriverById(s.id);
		if (d == null) throw new ApiException(401, "Your driver account no longer exists.");
		return d;
	}

	private void needAdmin(Session s) {
		if (s == null || !s.role.equals("admin")) throw new ApiException(401, "Admin login required.");
	}

	// ---------------------------------------------------------------- registration / profile

	private Object registerUser(Map<String, String> p) {
		String name = req(p, "name");
		String email = req(p, "email").toLowerCase();
		String pass = req(p, "password");
		if (!email.matches(EMAIL_RE)) throw new ApiException(400, "That email doesn't look right.");
		if (!pass.matches(PASS_RE)) throw new ApiException(400,
				"Password must be 8-20 characters with an uppercase letter, a lowercase letter, a number and one of * & % $ # @ ! + =");
		if (UserDAO.findUserByEmailId(email) != null) throw new ApiException(409, "This email is already registered.");
		User u = new User();
		u.setName(name);
		u.setEmail(email);
		u.setPassword(pass);
		UserDAO.saveUser(u);
		if (u.getId() == 0 || UserDAO.findUserById(u.getId()) == null)
			throw new ApiException(500, "Could not save the account to the database.");
		return ok();
	}

	private Object updateUser(User u, Map<String, String> p) {
		if (has(p, "name")) u.setName(p.get("name").trim());
		if (has(p, "email")) {
			String e = p.get("email").trim().toLowerCase();
			if (!e.matches(EMAIL_RE)) throw new ApiException(400, "That email doesn't look right.");
			User other = UserDAO.findUserByEmailId(e);
			if (other != null && other.getId() != u.getId()) throw new ApiException(409, "That email is already used.");
			u.setEmail(e);
		}
		if (has(p, "password")) {
			if (!p.get("password").matches(PASS_RE)) throw new ApiException(400, "New password is too weak (same rules as sign up).");
			u.setPassword(p.get("password"));
		}
		UserDAO.updateUser(u);
		return userDto(UserDAO.findUserById(u.getId()));
	}

	private Object registerDriver(Map<String, String> p) {
		String name = req(p, "name");
		String email = req(p, "email").toLowerCase();
		String contact = req(p, "contact");
		if (!email.matches(EMAIL_RE)) throw new ApiException(400, "That email doesn't look right.");
		if (!contact.matches("[0-9]{10}")) throw new ApiException(400, "Mobile number must be 10 digits.");
		if (DriverDAO.findDriverByEmail(email) != null) throw new ApiException(409, "A driver with this email already exists.");
		Driver d = new Driver();
		d.setName(name);
		d.setEmail(email);
		d.setContact_no(contact);
		d.setDriverStatus(DriverStatus.OFFLINE);
		if (has(p, "vehicleNo")) {
			Vehicle v = buildVehicle(p, null);
			v.setDriver(d);
			d.setVehicle(v); // cascade saves both in one transaction
		}
		DriverDAO.saveDriver(d);
		if (d.getId() == 0 || DriverDAO.findDriverById(d.getId()) == null)
			throw new ApiException(500, "Could not save the driver to the database.");
		Map<String, Object> r = ok();
		r.put("driverId", d.getId());
		return r;
	}

	private Object updateDriver(Driver d, Map<String, String> p) {
		if (has(p, "name")) d.setName(p.get("name").trim());
		if (has(p, "email")) {
			String e = p.get("email").trim().toLowerCase();
			if (!e.matches(EMAIL_RE)) throw new ApiException(400, "That email doesn't look right.");
			Driver other = DriverDAO.findDriverByEmail(e);
			if (other != null && other.getId() != d.getId()) throw new ApiException(409, "That email is already used.");
			d.setEmail(e);
		}
		if (has(p, "contact")) {
			if (!p.get("contact").matches("[0-9]{10}")) throw new ApiException(400, "Mobile number must be 10 digits.");
			d.setContact_no(p.get("contact"));
		}
		DriverDAO.updateDriver(d);
		return driverDto(DriverDAO.findDriverById(d.getId()));
	}

	private Object setStatus(Driver d, Map<String, String> p) {
		DriverStatus st;
		try {
			st = DriverStatus.valueOf(req(p, "status").toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, "Unknown status.");
		}
		if (st == DriverStatus.BUSY) throw new ApiException(400, "Status turns BUSY automatically when a rider books you.");
		if (d.getDriverStatus() == DriverStatus.BUSY) throw new ApiException(409, "Finish your current ride first.");
		if (st == DriverStatus.AVAILABLE && d.getVehicle() == null)
			throw new ApiException(409, "Add your vehicle before going online.");
		d.setDriverStatus(st);
		DriverDAO.updateDriver(d);
		return driverDto(DriverDAO.findDriverById(d.getId()));
	}

	private Vehicle buildVehicle(Map<String, String> p, Vehicle existing) {
		String no = req(p, "vehicleNo").toUpperCase().replace(" ", "");
		if (!no.matches(VEH_RE)) throw new ApiException(400, "Vehicle number should look like MH12AB1234.");
		Vehicle other = VehicleDAO.findVehicleByNumber(no);
		if (other != null && (existing == null || other.getId() != existing.getId()))
			throw new ApiException(409, "That vehicle number is already registered.");
		VehicleType t = vtype(req(p, "vehicleType"));
		Vehicle v = existing != null ? existing : new Vehicle();
		v.setVehicle_no(no);
		v.setVehicleType(t);
		return v;
	}

	private Object saveVehicle(Driver d, Map<String, String> p) {
		if (d.getVehicle() == null) {
			Vehicle v = buildVehicle(p, null);
			v.setDriver(d);
			VehicleDAO.saveVehicle(v);
			if (v.getId() == 0 || VehicleDAO.findVehicleById(v.getId()) == null)
				throw new ApiException(500, "Could not save the vehicle.");
		} else {
			if (d.getDriverStatus() == DriverStatus.BUSY) throw new ApiException(409, "You can't change the vehicle during a ride.");
			Vehicle v = buildVehicle(p, d.getVehicle());
			v.setDriver(d);
			VehicleDAO.updateVehicle(v);
		}
		return driverDto(DriverDAO.findDriverById(d.getId()));
	}

	// ---------------------------------------------------------------- rides

	private Object availability() {
		Map<String, Object> r = new LinkedHashMap<>();
		int bike = 0, auto = 0, car = 0;
		for (Driver d : DriverDAO.findAvailableDrivers()) {
			if (d.getVehicle() == null) continue;
			switch (d.getVehicle().getVehicleType()) {
			case BIKE: bike++; break;
			case AUTO: auto++; break;
			default: car++;
			}
		}
		r.put("BIKE", bike);
		r.put("AUTO", auto);
		r.put("CAR", car);
		return r;
	}

	private Object bookRide(User u, Map<String, String> p) {
		String src = req(p, "source");
		String dst = req(p, "destination");
		if (src.equalsIgnoreCase(dst)) throw new ApiException(400, "Pickup and drop can't be the same place.");
		VehicleType type = vtype(req(p, "vehicleType"));
		TransactionType pay;
		try {
			pay = TransactionType.valueOf(req(p, "payment").toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, "Choose a payment method.");
		}
		double fare;
		try {
			fare = Double.parseDouble(req(p, "fare"));
		} catch (NumberFormatException e) {
			throw new ApiException(400, "Fare must be a number.");
		}
		if (!(fare > 0)) throw new ApiException(400, "Fare must be more than zero.");

		synchronized (BOOKING_LOCK) {
			for (Ride r : RideDAO.findRidesByUserId(u.getId())) {
				RideStatus st = r.getRideStatus();
				if (st == RideStatus.BOOKED || st == RideStatus.ACCEPTED || st == RideStatus.STARTED)
					throw new ApiException(409, "You already have a ride in progress (#" + r.getId() + ").");
			}
			Driver d = DriverDAO.findAvailableDriverByVehicleType(type);
			if (d == null) throw new ApiException(409, "No " + type.name().toLowerCase() + " is free right now. Try another vehicle type.");
			Ride ride = new Ride();
			ride.setSource(src);
			ride.setDestination(dst);
			ride.setFare(fare);
			ride.setRideStatus(RideStatus.BOOKED);
			ride.setUser(u);
			ride.setDriver(d);
			RideDAO.saveRide(ride);
			if (ride.getId() == 0 || RideDAO.findRideById(ride.getId()) == null)
				throw new ApiException(500, "Could not save the ride.");
			d.setDriverStatus(DriverStatus.BUSY);
			DriverDAO.updateDriver(d);
			Transaction t = new Transaction();
			t.setTransactionType(pay);
			t.setUser(u);
			TransactionDAO.saveTransaction(t);
			return rideDto(RideDAO.findRideById(ride.getId()), false);
		}
	}

	private Object cancelRide(User u, int id) {
		Ride r = RideDAO.findRideById(id);
		if (r == null || r.getUser() == null || r.getUser().getId() != u.getId()) throw new ApiException(404, "Ride not found.");
		if (r.getRideStatus() != RideStatus.BOOKED && r.getRideStatus() != RideStatus.ACCEPTED)
			throw new ApiException(409, "A ride can only be cancelled before it starts.");
		r.setRideStatus(RideStatus.CANCELLED);
		RideDAO.updateRide(r);
		freeDriver(r.getDriver());
		return ok();
	}

	private Object userRides(User u) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (Ride r : sorted(RideDAO.findRidesByUserId(u.getId()))) out.add(rideDto(r, false));
		return out;
	}

	private Object payments(User u) {
		List<Map<String, Object>> out = new ArrayList<>();
		List<Transaction> l = TransactionDAO.findAllTransactionsOfUser(u.getId());
		if (l != null) {
			Collections.sort(l, new Comparator<Transaction>() {
				public int compare(Transaction x, Transaction y) { return y.getId() - x.getId(); }
			});
			for (Transaction t : l) out.add(txDto(t, false));
		}
		return out;
	}

	private Object driverRides(Driver d) {
		List<Map<String, Object>> out = new ArrayList<>();
		for (Ride r : sorted(RideDAO.findRidesByDriverId(d.getId()))) out.add(rideDto(r, false));
		return out;
	}

	private Object rideAction(Driver d, int id, String action) {
		Ride r = RideDAO.findRideById(id);
		if (r == null || r.getDriver() == null || r.getDriver().getId() != d.getId())
			throw new ApiException(404, "That ride isn't assigned to you.");
		RideStatus cur = r.getRideStatus();
		switch (action) {
		case "accept":
			if (cur != RideStatus.BOOKED) throw new ApiException(409, "Ride is " + cur + ", can't accept.");
			r.setRideStatus(RideStatus.ACCEPTED);
			RideDAO.updateRide(r);
			break;
		case "reject":
			if (cur != RideStatus.BOOKED) throw new ApiException(409, "Ride is " + cur + ", can't reject.");
			r.setRideStatus(RideStatus.REJECTED);
			RideDAO.updateRide(r);
			freeDriver(r.getDriver());
			break;
		case "start":
			if (cur != RideStatus.ACCEPTED) throw new ApiException(409, "Accept the ride before starting it.");
			r.setRideStatus(RideStatus.STARTED);
			RideDAO.updateRide(r);
			break;
		case "complete":
			if (cur != RideStatus.STARTED) throw new ApiException(409, "Start the ride before completing it.");
			r.setRideStatus(RideStatus.COMPLETED);
			RideDAO.updateRide(r);
			freeDriver(r.getDriver());
			break;
		default:
			throw new ApiException(404, "Unknown action.");
		}
		return rideDto(RideDAO.findRideById(id), false);
	}

	private void freeDriver(Driver d) {
		if (d == null) return;
		Driver fresh = DriverDAO.findDriverById(d.getId());
		if (fresh != null && fresh.getDriverStatus() == DriverStatus.BUSY) {
			fresh.setDriverStatus(DriverStatus.AVAILABLE);
			DriverDAO.updateDriver(fresh);
		}
	}

	// ---------------------------------------------------------------- admin

	private Object adminList(String what) {
		List<Map<String, Object>> out = new ArrayList<>();
		switch (what) {
		case "stats": {
			Map<String, Object> r = new LinkedHashMap<>();
			List<Ride> rides = RideDAO.findAllRides();
			double revenue = 0;
			int done = 0, active = 0;
			for (Ride x : rides) {
				if (x.getRideStatus() == RideStatus.COMPLETED) { done++; revenue += x.getFare(); }
				if (x.getRideStatus() == RideStatus.BOOKED || x.getRideStatus() == RideStatus.ACCEPTED
						|| x.getRideStatus() == RideStatus.STARTED) active++;
			}
			r.put("users", UserDAO.findAllUsers().size());
			r.put("drivers", DriverDAO.findAllDrivers().size());
			r.put("vehicles", VehicleDAO.findAllVehicles().size());
			r.put("rides", rides.size());
			r.put("completed", done);
			r.put("active", active);
			r.put("revenue", revenue);
			r.put("online", DriverDAO.findAvailableDrivers().size());
			return r;
		}
		case "users":
			for (User u : UserDAO.findAllUsers()) out.add(userDto(u));
			break;
		case "drivers":
			for (Driver d : DriverDAO.findAllDrivers()) out.add(driverDto(d));
			break;
		case "vehicles":
			for (Vehicle v : VehicleDAO.findAllVehicles()) out.add(vehicleDto(v, true));
			break;
		case "rides":
			for (Ride r : sorted(RideDAO.findAllRides())) out.add(rideDto(r, true));
			break;
		case "transactions":
			List<Transaction> l = TransactionDAO.findAllTransactions();
			if (l != null) for (Transaction t : l) out.add(txDto(t, true));
			break;
		default:
			throw new ApiException(404, "Unknown list.");
		}
		return out;
	}

	private Object adminDelete(String what, int id) {
		switch (what) {
		case "users": {
			if (UserDAO.findUserById(id) == null) throw new ApiException(404, "User not found.");
			List<Ride> rides = UserDAO.findAllRidesOfUser(id);
			if (rides != null) for (Ride r : rides) {
				RideStatus st = r.getRideStatus();
				if (st == RideStatus.BOOKED || st == RideStatus.ACCEPTED || st == RideStatus.STARTED) freeDriver(r.getDriver());
			}
			UserDAO.deleteUser(id);
			if (UserDAO.findUserById(id) != null) throw new ApiException(500, "Delete failed, see server log.");
			break;
		}
		case "drivers":
			if (DriverDAO.findDriverById(id) == null) throw new ApiException(404, "Driver not found.");
			DriverDAO.deleteDriver(id);
			if (DriverDAO.findDriverById(id) != null) throw new ApiException(500, "Delete failed, see server log.");
			break;
		case "vehicles": {
			Vehicle v = VehicleDAO.findVehicleById(id);
			if (v == null) throw new ApiException(404, "Vehicle not found.");
			if (v.getDriver() != null && v.getDriver().getDriverStatus() == DriverStatus.BUSY)
				throw new ApiException(409, "That driver is on a ride right now.");
			VehicleDAO.deleteVehicleSafely(id);
			if (VehicleDAO.findVehicleById(id) != null) throw new ApiException(500, "Delete failed, see server log.");
			break;
		}
		default:
			throw new ApiException(404, "Unknown type.");
		}
		return ok();
	}

	// ---------------------------------------------------------------- DTOs (never serialise entities: they loop)

	private static Map<String, Object> userDto(User u) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", u.getId());
		m.put("name", u.getName());
		m.put("email", u.getEmail());
		return m;
	}

	private static Map<String, Object> vehicleDto(Vehicle v, boolean withDriver) {
		if (v == null) return null;
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", v.getId());
		m.put("number", v.getVehicle_no());
		m.put("type", v.getVehicleType());
		if (withDriver) {
			m.put("driverId", v.getDriver() == null ? null : v.getDriver().getId());
			m.put("driverName", v.getDriver() == null ? null : v.getDriver().getName());
		}
		return m;
	}

	private static Map<String, Object> driverDto(Driver d) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", d.getId());
		m.put("name", d.getName());
		m.put("email", d.getEmail());
		m.put("contact", d.getContact_no());
		m.put("status", d.getDriverStatus());
		m.put("vehicle", vehicleDto(d.getVehicle(), false));
		return m;
	}

	private static Map<String, Object> rideDto(Ride r, boolean admin) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", r.getId());
		m.put("source", r.getSource());
		m.put("destination", r.getDestination());
		m.put("fare", r.getFare());
		m.put("status", r.getRideStatus());
		User u = r.getUser();
		Map<String, Object> um = new LinkedHashMap<>();
		if (u != null) {
			um.put("id", u.getId());
			um.put("name", u.getName());
			if (admin) um.put("email", u.getEmail());
		}
		m.put("user", u == null ? null : um);
		Driver d = r.getDriver();
		Map<String, Object> dm = new LinkedHashMap<>();
		if (d != null) {
			dm.put("id", d.getId());
			dm.put("name", d.getName());
			dm.put("contact", d.getContact_no());
			Vehicle v = d.getVehicle();
			dm.put("vehicleNo", v == null ? null : v.getVehicle_no());
			dm.put("vehicleType", v == null ? null : v.getVehicleType());
		}
		m.put("driver", d == null ? null : dm);
		return m;
	}

	private static Map<String, Object> txDto(Transaction t, boolean admin) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("id", t.getId());
		m.put("type", t.getTransactionType());
		if (admin && t.getUser() != null) {
			m.put("userId", t.getUser().getId());
			m.put("userName", t.getUser().getName());
			m.put("userEmail", t.getUser().getEmail());
		}
		return m;
	}

	// ---------------------------------------------------------------- helpers

	private static List<Ride> sorted(List<Ride> l) {
		List<Ride> c = new ArrayList<>(l == null ? new ArrayList<Ride>() : l);
		Collections.sort(c, new Comparator<Ride>() {
			public int compare(Ride x, Ride y) { return y.getId() - x.getId(); }
		});
		return c;
	}

	private static Map<String, Object> ok() {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("ok", true);
		return m;
	}

	private static Map<String, Object> err(String msg) {
		Map<String, Object> m = new LinkedHashMap<>();
		m.put("error", msg);
		return m;
	}

	private static boolean has(Map<String, String> p, String k) {
		return p.get(k) != null && !p.get(k).trim().isEmpty();
	}

	private static String req(Map<String, String> p, String k) {
		if (!has(p, k)) throw new ApiException(400, "Please fill in: " + k);
		return p.get(k).trim();
	}

	private static int num(String s) {
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			throw new ApiException(400, "Expected a number but got '" + s + "'.");
		}
	}

	private static VehicleType vtype(String s) {
		try {
			return VehicleType.valueOf(s.toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new ApiException(400, "Vehicle type must be BIKE, AUTO or CAR.");
		}
	}

	private static Map<String, String> params(HttpExchange ex) throws IOException {
		Map<String, String> m = new HashMap<>();
		parse(ex.getRequestURI().getRawQuery(), m);
		InputStream in = ex.getRequestBody();
		ByteArrayOutputStream buf = new ByteArrayOutputStream();
		byte[] chunk = new byte[2048];
		int n;
		while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
		parse(new String(buf.toByteArray(), StandardCharsets.UTF_8), m);
		return m;
	}

	private static void parse(String raw, Map<String, String> m) throws IOException {
		if (raw == null || raw.isEmpty()) return;
		for (String pair : raw.split("&")) {
			int i = pair.indexOf('=');
			String k = URLDecoder.decode(i < 0 ? pair : pair.substring(0, i), "UTF-8");
			String v = i < 0 ? "" : URLDecoder.decode(pair.substring(i + 1), "UTF-8");
			m.put(k, v);
		}
	}
}
