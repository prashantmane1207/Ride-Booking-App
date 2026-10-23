package com.ride.web;

import java.util.Collection;
import java.util.Map;


public class Json {

	public static String write(Object o) {
		StringBuilder sb = new StringBuilder();
		write(o, sb);
		return sb.toString();
	}

	private static void write(Object o, StringBuilder sb) {
		if (o == null) {
			sb.append("null");
		} else if (o instanceof Number || o instanceof Boolean) {
			sb.append(o);
		} else if (o instanceof Map) {
			sb.append('{');
			boolean first = true;
			for (Map.Entry<?, ?> e : ((Map<?, ?>) o).entrySet()) {
				if (!first) sb.append(',');
				first = false;
				str(String.valueOf(e.getKey()), sb);
				sb.append(':');
				write(e.getValue(), sb);
			}
			sb.append('}');
		} else if (o instanceof Collection) {
			sb.append('[');
			boolean first = true;
			for (Object x : (Collection<?>) o) {
				if (!first) sb.append(',');
				first = false;
				write(x, sb);
			}
			sb.append(']');
		} else {
			str(o.toString(), sb); // Strings and enums
		}
	}

	private static void str(String s, StringBuilder sb) {
		sb.append('"');
		for (char c : s.toCharArray()) {
			switch (c) {
			case '"': sb.append("\\\""); break;
			case '\\': sb.append("\\\\"); break;
			case '\n': sb.append("\\n"); break;
			case '\r': sb.append("\\r"); break;
			case '\t': sb.append("\\t"); break;
			default:
				if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
				else sb.append(c);
			}
		}
		sb.append('"');
	}
}
