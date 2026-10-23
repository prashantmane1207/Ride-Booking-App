package com.ride.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;


public class WebApp {

	private static final Map<String, String> TYPES = new HashMap<>();
	static {
		TYPES.put("html", "text/html; charset=utf-8");
		TYPES.put("css", "text/css; charset=utf-8");
		TYPES.put("js", "application/javascript; charset=utf-8");
		TYPES.put("svg", "image/svg+xml");
		TYPES.put("png", "image/png");
		TYPES.put("ico", "image/x-icon");
	}

	public static void main(String[] args) throws Exception {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
		Class.forName("com.ride.util.DatabaseConnection"); // static init = connect to Postgres + create tables

		HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
		server.createContext("/api/", new Api());
		server.createContext("/", WebApp::serveStatic);
		server.setExecutor(Executors.newFixedThreadPool(8));
		server.start();
		System.out.println("Ride app is running ->  http://localhost:" + port);
	}

	private static void serveStatic(HttpExchange ex) throws IOException {
		try {
			String path = ex.getRequestURI().getPath();
			if (path.equals("/")) path = "/index.html";
			if (path.contains("..")) {
				ex.sendResponseHeaders(400, -1);
				return;
			}
			InputStream in = WebApp.class.getResourceAsStream("/web" + path);
			if (in == null) {
				byte[] msg = "Not found".getBytes(StandardCharsets.UTF_8);
				ex.sendResponseHeaders(404, msg.length);
				ex.getResponseBody().write(msg);
				return;
			}
			ByteArrayOutputStream buf = new ByteArrayOutputStream();
			byte[] chunk = new byte[4096];
			int n;
			while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
			in.close();
			String ext = path.substring(path.lastIndexOf('.') + 1);
			ex.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(ext, "application/octet-stream"));
			ex.getResponseHeaders().set("Cache-Control", "no-cache");
			byte[] data = buf.toByteArray();
			ex.sendResponseHeaders(200, data.length);
			OutputStream os = ex.getResponseBody();
			os.write(data);
		} finally {
			ex.close();
		}
	}
}
