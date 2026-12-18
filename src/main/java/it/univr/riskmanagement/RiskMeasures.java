package it.univr.riskmanagement;

import java.time.LocalDate;
import java.util.Arrays;

import org.apache.commons.math3.distribution.NormalDistribution;

import utils.Utils;

/**
 * This class contains the main financial risk measures used in the project.
 *
 * It provides Historical VaR and ES, Normal VaR and ES, and Monte Carlo VaR and ES.
 * All methods are static and can be applied over rolling windows.
 */
public class RiskMeasures {

    /**
     * Computes the Historical Value at Risk.
     *
     * @param data the array of returns
     * @param alpha the confidence level
     * @return the Historical VaR
     */
    public static double computeHistoricalVaR(double[] data, double alpha) {
        // Copying and sorting returns
    	double[] sortedReturns = data.clone();
        Arrays.sort(sortedReturns);

        // Return −x⌊nα⌋+1:n
        // Index is not decremented because array index starts from 0.
        int n = sortedReturns.length;
        int index = (int) Math.floor(n * alpha);

        return -sortedReturns[index];
    }

    /**
     * Computes the Historical Expected Shortfall.
     *
     * @param data the array of returns
     * @param alpha the confidence level
     * @return the Historical ES
     */
    public static double computeHistoricalES(double[] data, double alpha) {
    	// Copying and sorting returns
    	double[] sortedReturns = data.clone();
        Arrays.sort(sortedReturns);
        
        
        int n = sortedReturns.length;
        int k = (int) Math.floor(n * alpha);
        
        // Sum of ⌊nα⌋ terms
        double sum = 0.0;
        for (int i = 0; i < k; i++) {
            sum += sortedReturns[i];
        }
        
        //Evaluate the two terms using the appropriate formula
        double term1 = (-1.0 / (n * alpha)) * sum;
        double term2 = -(1.0 / alpha) * (alpha - ((double) k / n)) * sortedReturns[k];
        
        // Sum two calculated terms
        return term1 + term2;
    }

    /**
     * Computes the rolling Historical VaR series.
     *
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @return the Historical VaR series
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static double[] iterateHistoricalVaR(double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Check if windowLength is appropriate
    	// Throw IllegalArgumentException otherwise.
    	checkWindow(data.length, windowLength);
    	
    	// Calculate numEstimets as number of iterations 
        int numEstimates = data.length - windowLength + 1;
        double[] varSeries = new double[numEstimates];
        
        // For each window compute its historicalVaR
        for (int i = 0; i < numEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            varSeries[i] = computeHistoricalVaR(window, alpha);
        }
        
        // Return computed historicalVar array
        return varSeries;
    }

    /**
     * Computes the rolling Historical ES series.
     *
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @return the Historical ES series
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static double[] iterateHistoricalES(double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Check if windowLength is appropriate
    	// Throw IllegalArgumentException otherwise.
    	checkWindow(data.length, windowLength);
    	
    	// Calculate numEstimate as number of iterations 
        int numEstimates = data.length - windowLength + 1;
        double[] esSeries = new double[numEstimates];
        
        // For each window compute its historicalES
        for (int i = 0; i < numEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            esSeries[i] = computeHistoricalES(window, alpha);
        }

        return esSeries;
    }

    /**
     * Plots the rolling Historical VaR series.
     *
     * @param dates the observation dates
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static void plotIterateHistoricalVaR(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Generate the historicalVaR array
        double[] varSeries = iterateHistoricalVaR(data, alpha, windowLength);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        
        // Use given function to plot data
        DataCollectionAndPlotting.plotData(datesToPlot, varSeries, "Historical VaR");
    }

    /**
     * Plots the rolling Historical ES series.
     *
     * @param dates the observation dates
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static void plotIterateHistoricalES(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Generate the historicalES array
        double[] esSeries = iterateHistoricalES(data, alpha, windowLength);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        
        // Use given function to plot data
        DataCollectionAndPlotting.plotData(datesToPlot, esSeries, "Historical ES");
    }

    /**
     * Computes the Normal Value at Risk.
     *
     * @param data the array of returns
     * @param alpha the confidence level
     * @return the Normal VaR
     */
    public static double computeNormalVaR(double[] data, double alpha) {
        // Use Utils function to get mean and standard deviation
    	double mean = Utils.getMean(data);
        double stdDev = Utils.getDevStd(data);

        // Generate normal distribution
        NormalDistribution nd = new NormalDistribution();
        double quantile = nd.inverseCumulativeProbability(alpha);
        
        // Get normalVaR using −µ−ϕ^(-1)*(α)σ	
        return -mean - quantile * stdDev;
    }

    /**
     * Computes the Normal Expected Shortfall.
     *
     * @param data the array of returns
     * @param alpha the confidence level
     * @return the Normal ES
     */
    public static double computeNormalES(double[] data, double alpha) {
        // Use Utils function to get mean and standard deviation
        double mean = Utils.getMean(data);
        double stdDev = Utils.getDevStd(data);
        
        // Generate normal distribution
        NormalDistribution nd = new NormalDistribution();
        double quantile = nd.inverseCumulativeProbability(alpha);
        double pdf = nd.density(quantile);
        
        // GET ESα(X) using the formula 
        return -mean + (pdf / alpha) * stdDev;
    }

    /**
     * Computes the rolling Normal VaR series.
     *
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @return the Normal VaR series
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static double[] iterateNormalVaR(double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Check if windowLength is appropriate
    	// Throw IllegalArgumentException otherwise.
    	checkWindow(data.length, windowLength);
    	
    	// Calculate numEstimate as number of iterations 
        int numEstimates = data.length - windowLength + 1;
        double[] varSeries = new double[numEstimates];
        
        // For each window compute its NormalVaR
        for (int i = 0; i < numEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            varSeries[i] = computeNormalVaR(window, alpha);
        }

        return varSeries;
    }

    /**
     * Computes the rolling Normal ES series.
     *
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @return the Normal ES series
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static double[] iterateNormalES(double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Check if windowLength is appropriate
    	// Throw IllegalArgumentException otherwise.
    	checkWindow(data.length, windowLength);
    	
    	// Calculate numEstimate as number of iterations 
    	int numEstimates = data.length - windowLength + 1;
        double[] esSeries = new double[numEstimates];

        // For each window compute its NormalES
        for (int i = 0; i < numEstimates; i++) {
            double[] window = Arrays.copyOfRange(data, i, i + windowLength);
            esSeries[i] = computeNormalES(window, alpha);
        }

        return esSeries;
    }

    /**
     * Plots the rolling Normal VaR series.
     *
     * @param dates the observation dates
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static void plotIterateNormalVaR(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Generate the normalVaR array
        double[] varSeries = iterateNormalVaR(data, alpha, windowLength);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        
        // Use given function to plot data
        DataCollectionAndPlotting.plotData(datesToPlot, varSeries, "Normal VaR");
    }

    /**
     * Plots the rolling Normal ES series.
     *
     * @param dates the observation dates
     * @param data the return series
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if the window length is invalid
     */
    public static void plotIterateNormalES(LocalDate[] dates, double[] data, double alpha, int windowLength) throws IllegalArgumentException {
    	// Generate the normalES array
        double[] esSeries = iterateNormalES(data, alpha, windowLength);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        
        // Use given function to plot data
        DataCollectionAndPlotting.plotData(datesToPlot, esSeries, "Normal ES");
    }

    /**
     * Simulates portfolio returns using a Monte Carlo approach.
     *
     * The logarithmic returns of the two assets are assumed to be normally distributed
     * and independent. The parameters are estimated from the historical price window.
     *
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param budget1 the investment in asset 1
     * @param budget2 the investment in asset 2
     * @param simulations the number of simulations
     * @return the simulated portfolio returns
     */
    private static double[] simulateMonteCarloReturns( double[] pricesA1, double[] pricesA2, double budget1, double budget2, int simulations) {
    	
    	
        int n = pricesA1.length;
        
        double[] logReturns1 = new double[n - 1];
        double[] logReturns2 = new double[n - 1];
        
        // Evaluate logReturns
        for (int i = 0; i < n - 1; i++) {
            logReturns1[i] = Math.log(pricesA1[i + 1] / pricesA1[i]);
            logReturns2[i] = Math.log(pricesA2[i + 1] / pricesA2[i]);
        }
        
        // Get mean and standard deviation for both logReturns
        double avg1 = Utils.getMean(logReturns1);
        double avg2 = Utils.getMean(logReturns2);

        double std1 = Utils.getDevStd(logReturns1);
        double std2 = Utils.getDevStd(logReturns2);

        // Generate two NormalDistributions 
        NormalDistribution nd1 = new NormalDistribution(avg1, std1);
        NormalDistribution nd2 = new NormalDistribution(avg2, std2);

        double[] simulatedPortfolioReturns = new double[simulations];
        
        // Defining simZ1 and simZ2 as simulations of log-returns of the assets
        // For each simulation, take a simZ1 and simZ2 from the normal distribution
        /* and use those to calculate pnl1 and pnl2. Defining them as conversion from log-return 
         to simplified percentage return */
        // once pnl1 and pnl2 are filled, copy them into simulatedPortfolioReturns array
        for (int i = 0; i < simulations; i++) {
            double simZ1 = nd1.sample();
            double simZ2 = nd2.sample();

            double pnl1 = budget1 * (Math.exp(simZ1) - 1);
            double pnl2 = budget2 * (Math.exp(simZ2) - 1);

            simulatedPortfolioReturns[i] = pnl1 + pnl2;
        }

        return simulatedPortfolioReturns;
    }

    /**
     * Computes the rolling Monte Carlo VaR series.
     *
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param budget1 the investment in asset 1
     * @param budget2 the investment in asset 2
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @param simulations the number of simulations
     * @return the Monte Carlo VaR series
     * @throws IllegalArgumentException if inputs are invalid
     */
    public static double[] iterateMonteCarloVaR(double[] pricesA1, double[] pricesA2, double budget1, double budget2, double alpha, int windowLength, int simulations) throws IllegalArgumentException {
    	
    	// Check if pricesA1 and pricesA2 have same length and if windowLength is valid
    	// Throw IllegalArgumentException otherwise
        checkMonteCarloInputs(pricesA1, pricesA2, windowLength);
        
        // Calculate numEstimates as number of iterations
        int numEstimates = pricesA1.length - windowLength;
        double[] varSeries = new double[numEstimates];
        
        // For each window of pricesA1 and pricesA2, use the simulateMonteCarloReturns function
        // Once one gets the simulated returns, compute the historicalVaR and append it to varSeries
        for (int i = 0; i < numEstimates; i++) {
            double[] windowP1 = Arrays.copyOfRange(pricesA1, i, i + windowLength + 1);
            double[] windowP2 = Arrays.copyOfRange(pricesA2, i, i + windowLength + 1);

            double[] simulatedReturns = simulateMonteCarloReturns(windowP1, windowP2, budget1, budget2, simulations);
            varSeries[i] = computeHistoricalVaR(simulatedReturns, alpha);
        }

        return varSeries;
    }

    /**
     * Computes the rolling Monte Carlo ES series.
     *
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param budget1 the investment in asset 1
     * @param budget2 the investment in asset 2
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @param simulations the number of simulations
     * @return the Monte Carlo ES series
     * @throws IllegalArgumentException if inputs are invalid
     */
    public static double[] iterateMonteCarloES(double[] pricesA1, double[] pricesA2, double budget1, double budget2, double alpha, int windowLength, int simulations) throws IllegalArgumentException {
    	
    	// Check if pricesA1 and pricesA2 have same length and if windowLength is valid
    	// Throw IllegalArgumentException otherwise
        checkMonteCarloInputs(pricesA1, pricesA2, windowLength);
        
        // Calculate numEstimets as number of iterations
        int numEstimates = pricesA1.length - windowLength;
        double[] esSeries = new double[numEstimates];
        
        // For each window of pricesA1 and pricesA2, use the simulateMonteCarloReturns function
        // Once one gets the simulated returns, compute the historicalES and append it to esSeries
        for (int i = 0; i < numEstimates; i++) {
            double[] windowP1 = Arrays.copyOfRange(pricesA1, i, i + windowLength + 1);
            double[] windowP2 = Arrays.copyOfRange(pricesA2, i, i + windowLength + 1);

            double[] simulatedReturns = simulateMonteCarloReturns(windowP1, windowP2, budget1, budget2, simulations);
            esSeries[i] = computeHistoricalES(simulatedReturns, alpha);
        }

        return esSeries;
    }

    /**
     * Plots the rolling Monte Carlo VaR series.
     *
     * @param dates the observation dates
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param budget1 the investment in asset 1
     * @param budget2 the investment in asset 2
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @param simulations the number of simulations
     * @throws IllegalArgumentException if inputs are invalid
     */
    public static void plotIterateMonteCarloVaR( LocalDate[] dates, double[] pricesA1, double[] pricesA2, double budget1, double budget2, double alpha, int windowLength, int simulations) throws IllegalArgumentException {
    	// Generate the varSeries array of MonteCarlo's computed VaRs
        double[] varSeries = iterateMonteCarloVaR(pricesA1, pricesA2, budget1, budget2, alpha, windowLength, simulations);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);
        
        // Use the given function to plot
        DataCollectionAndPlotting.plotData(datesToPlot, varSeries, "Monte Carlo VaR");
        
    }

    /**
     * Plots the rolling Monte Carlo ES series.
     *
     * @param dates the observation dates
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param budget1 the investment in asset 1
     * @param budget2 the investment in asset 2
     * @param alpha the confidence level
     * @param windowLength the rolling window length
     * @param simulations the number of simulations
     * @throws IllegalArgumentException if inputs are invalid
     */
    public static void plotIterateMonteCarloES( LocalDate[] dates, double[] pricesA1, double[] pricesA2, double budget1, double budget2, double alpha, int windowLength, int simulations) throws IllegalArgumentException {
    	// Generate the esSeries array of MonteCarlo's computed ESs
        double[] esSeries = iterateMonteCarloES(pricesA1, pricesA2, budget1, budget2, alpha, windowLength, simulations);
        
        // Align dates
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, windowLength, dates.length);

        // Use the given function to plot
        DataCollectionAndPlotting.plotData(datesToPlot, esSeries, "Monte Carlo ES");
    }


    /**
     * Checks whether the rolling window length is valid.
     *
     * The window length must be positive and cannot be greater than
     * the number of available observations.
     *
     * @param dataLength the number of observations in the dataset
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if the window length is not valid
     */
    private static void checkWindow(int dataLength, int windowLength) {
    	// Check if window is positive and smaller than dataLength
    	// Throw IllegalArgumentException otherwise
        if (windowLength <= 0 || windowLength > dataLength) {
            throw new IllegalArgumentException("Invalid window length.");
        }
    }

    /**
     * Checks the validity of Monte Carlo inputs.
     *
     * @param pricesA1 the prices of asset 1
     * @param pricesA2 the prices of asset 2
     * @param windowLength the rolling window length
     * @throws IllegalArgumentException if inputs are invalid
     */
    private static void checkMonteCarloInputs(double[] pricesA1, double[] pricesA2, int windowLength) {
        // Check if pricesA1.length is equal to pricesA2.length
    	// Throw IllegalArgumentException otherwise
    	if (pricesA1.length != pricesA2.length) {
            throw new IllegalArgumentException("Price arrays must have the same length.");
        }
        
    	// Check if window is positive and smaller than dataLength
    	// Throw IllegalArgumentException otherwise
        if (windowLength <= 0 || windowLength >= pricesA1.length) {
            throw new IllegalArgumentException("Invalid window length.");
        }
    }
}