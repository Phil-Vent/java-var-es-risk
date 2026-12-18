package utils;

/**
 * Utility class containing basic statistical methods.
 */
public class Utils {

    /**
     * Computes the arithmetic mean of an array.
     *
     * @param array the input data
     * @return the arithmetic mean
     */
    public static double getMean(double[] array) {

        double mean = 0.0;

        for (int i = 0; i < array.length; i++) {
            mean += array[i];
        }

        return mean / array.length;
    }

    /**
     * Computes the historical standard deviation of an array.
     *
     * @param array the input data
     * @return the standard deviation
     */
    public static double getDevStd(double[] array) {

        double mean = getMean(array);
        double stdDev = 0.0;

        for (int i = 0; i < array.length; i++) {
            stdDev += Math.pow(array[i] - mean, 2);
        }

        return Math.sqrt(stdDev / (array.length - 1));
    }
}