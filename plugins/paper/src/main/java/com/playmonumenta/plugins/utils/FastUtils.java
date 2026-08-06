package com.playmonumenta.plugins.utils;

import it.unimi.dsi.util.XoRoShiRo128PlusRandom;
import java.math.BigInteger;
import java.util.List;

public class FastUtils {
	public static final XoRoShiRo128PlusRandom RANDOM = new XoRoShiRo128PlusRandom();

	private static final int SIN_BITS = 12;
	private static final int SIN_MASK = ~(-1 << SIN_BITS);
	private static final int SIN_COUNT = SIN_MASK + 1;
	private static final double radFull = Math.PI * 2.0;
	private static final double radToIndex = SIN_COUNT / radFull;
	private static final double degFull = 360.0;
	private static final double degToIndex = SIN_COUNT / degFull;
	private static final double[] sin;
	private static final double[] cos;
	private static final BigInteger[] fact = new BigInteger[300];

	static {
		sin = new double[SIN_COUNT];
		cos = new double[SIN_COUNT];

		for (int i = 0; i < SIN_COUNT; i++) {
			sin[i] = Math.sin((i + 0.5f) / SIN_COUNT * radFull);
			cos[i] = Math.cos((i + 0.5f) / SIN_COUNT * radFull);
		}

		// Four cardinal directions
		for (int i = 0; i < 360; i += 90) {
			sin[(int) (i * degToIndex) & SIN_MASK] = Math.sin(i * Math.PI / 180.0);
			cos[(int) (i * degToIndex) & SIN_MASK] = Math.cos(i * Math.PI / 180.0);
		}

		fact[0] = BigInteger.ONE;
		fact[1] = BigInteger.ONE;
		for (int i = 2; i < 300; i++) {
			fact[i] = fact[i - 1].multiply(BigInteger.valueOf(i));
		}
	}

	/**
	 * Generates random int from given range, min AND max INCLUSIVE.
	 */
	public static int randomIntInRange(int min, int max) {
		return min == max ? min : RANDOM.nextInt(1 + max - min) + min;
	}

	public static double randomDoubleInRange(double min, double max) {
		return min == max ? min : (RANDOM.nextDouble() * (max - min)) + min;
	}

	public static float randomFloatInRange(float min, float max) {
		return min == max ? min : (RANDOM.nextFloat() * (max - min)) + min;
	}

	/**
	 * Turns a double value into an integer, rounding randomly, but weighted towards the closer integer.
	 * For example, 1.2 will result in 1 80% of the time, and 2 20% of the time.
	 */
	public static int roundRandomly(double value) {
		double fraction = ((value % 1) + 1) % 1;
		if (fraction == 0) {
			return (int) value;
		}
		return (int) Math.floor(value) + (RANDOM.nextDouble() <= fraction ? 1 : 0);
	}

	/**
	 * Generates a random boolean.
	 */
	public static boolean randomBoolean() {
		return RANDOM.nextBoolean();
	}

	/**
	 * Fast, reduced-accuracy sin implementation
	 *
	 * @param rad Angle measure in radians
	 * @return Opposite length divided by hypotenuse
	 */

	public static double sin(double rad) {
		return sin[(int) (rad * radToIndex) & SIN_MASK];
	}

	/**
	 * Fast, reduced-accuracy sin implementation
	 *
	 * @param deg Angle measure in degrees
	 * @return Opposite length divided by hypotenuse
	 */

	public static double sinDeg(double deg) {
		return sin[(int) (deg * degToIndex) & SIN_MASK];
	}

	/**
	 * Fast, reduced-accuracy cos implementation
	 *
	 * @param rad Angle measure in radians
	 * @return Adjacent length divided by hypotenuse
	 */
	public static double cos(double rad) {
		return cos[(int) (rad * radToIndex) & SIN_MASK];
	}

	/**
	 * Fast, reduced-accuracy cos implementation
	 *
	 * @param deg Angle measure in degrees
	 * @return Adjacent length divided by hypotenuse
	 */
	public static double cosDeg(double deg) {
		return cos[(int) (deg * degToIndex) & SIN_MASK];
	}

	public static BigInteger bigFact(int num) throws RuntimeException {
		return fact[num];
	}

	public static <U> U getRandomElement(List<U> list) {
		return list.get(randomIntInRange(0, list.size() - 1));
	}

	public static int randomSign() {
		return RANDOM.nextBoolean() ? 1 : -1;
	}

	/**
	 * Like {@code Math.floorMod()} but for doubles
	 * @param value number
	 * @param stop  modulo this
	 * @return number modulo stop
	 */
	public static double wrapMod(double value, double stop) {
		double result = (value - Math.floor(value / stop) * stop);
		return result == stop ? 0 : result;
	}

	/**
	 * Approximation to the principal branch of the <a href="https://en.wikipedia.org/wiki/Lambert_W_function">Lambert W</a>function. Dynamically uses the worst approximation it can get away with.
	 * Always underestimates, error bound is <1% when below 235243 and <2.06% when above, decreasing as the input increases. <p>
	 * Reference <a href="https://analyticphysics.com/Special%20Functions/Analytic%20Approximations%20to%20the%20Lambert%20W%20Function.htm">this website</a>for mathematical details.
	 *
	 * @return The positive real solution for W, where W * exp[W] = z (for real z)
	 */
	public static double adaptiveLambertW(double z) {
		if (z <= 0) {
			return 0;
		} else if (z <= 0.168397) {
			return z * recursiveLambertW(z, 1);
		} else if (z <= 2.02973) {
			return z * recursiveLambertW(z, 2);
		} else if (z <= 10.6897) {
			return z * recursiveLambertW(z, 3);
		} else if (z <= 45.3447) {
			return z * recursiveLambertW(z, 4);
		} else if (z <= 173.444) {
			return z * recursiveLambertW(z, 5);
		} else if (z <= 623.068) {
			return z * recursiveLambertW(z, 6);
		} else if (z <= 2144.72) {
			return z * recursiveLambertW(z, 7);
		} else if (z <= 7156.92) {
			return z * recursiveLambertW(z, 8);
		} else if (z <= 23326.1) {
			return z * recursiveLambertW(z, 9);
		} else if (z <= 74630.7) {
			return z * recursiveLambertW(z, 10);
		} else if (z <= 235243) {
			return z * recursiveLambertW(z, 11);
		} else {
			return Math.log(z) - Math.log(Math.log(z));
		}
	}

	/**
	 * Functional approximation to the Lambert W function (multiply by value afterwards).
	 * @param approxOrder Order of approximation. <bold>Do not exceed 16!</bold> Significantly overkill and computationally intensive.
	 */
	private static double recursiveLambertW(double value, int approxOrder) {
		if (approxOrder <= 0) {
			return 0;
		} else if (approxOrder == 1) {
			return 1 / (1 + value);
		} else {
			return recursiveLambertW(value, approxOrder - 1);
		}
	}
}
