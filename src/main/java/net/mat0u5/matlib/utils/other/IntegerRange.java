package net.mat0u5.matlib.utils.other;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record IntegerRange(int min, int max) {
	private static final Pattern RANGE = Pattern.compile("(-?\\d+)\\s*(?:-|\\.\\.|to)\\s*(-?\\d+)");

	public IntegerRange {
		if (min > max) {
			throw new IllegalArgumentException("Range minimum " + min + " is larger than the maximum " + max);
		}
	}

	public static IntegerRange of(int min, int max) {
		return new IntegerRange(min, max);
	}

	// Valid formats: "3", "1-3", "1..3" and "1 to 3"
	public static IntegerRange parse(String raw) {
		String text = raw.trim();
		Matcher matcher = RANGE.matcher(text);
		if (matcher.matches()) {
			return new IntegerRange(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
		}
		int value = Integer.parseInt(text);
		return new IntegerRange(value, value);
	}

	public boolean contains(int value) {
		return value >= min && value <= max;
	}

	@Override
	public String toString() {
		return min + "-" + max;
	}
}
