package it.univr.riskmanagement;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;

/**
 * This class manages the financial data used in the project.
 * 
 * It retrieves asset prices and dates from the DataCollectionAndPlotting class,
 * computes portfolio returns, and provides plotting methods for prices and returns.
 */
public class DataManagement {

    /**
     * Daily prices of the first asset.
     */
    private double[] pricesAsset1;

    /**
     * Daily prices of the second asset.
     */
    private double[] pricesAsset2;

    /**
     * Dates associated with the price observations.
     */
    private LocalDate[] dates;

    /**
     * Builds a DataManagement object by importing prices and dates.
     *
     * @throws IOException if an error occurs while reading the data files
     */
    public DataManagement() throws IOException {
        pricesAsset1 = DataCollectionAndPlotting.getHistoricalPricesStock1();
        pricesAsset2 = DataCollectionAndPlotting.getHistoricalPricesStock2();
        dates = DataCollectionAndPlotting.getDates();
    }

    /**
     * Computes the daily portfolio absolute returns.
     * 
     * The portfolio is built by investing fixed initial amounts in the two assets.
     * The number of shares is kept constant over the entire investment horizon.
     *
     * @param budget1 the capital invested in the first asset
     * @param budget2 the capital invested in the second asset
     * @return the time series of portfolio returns
     */
    public double[] getPortfolioReturns(double budget1, double budget2) {

        int n = pricesAsset1.length;
        double[] returns = new double[n - 1];

        double sharesAsset1 = budget1 / pricesAsset1[0];
        double sharesAsset2 = budget2 / pricesAsset2[0];

        for (int i = 1; i < n; i++) {
        	double portfolioValueToday = (sharesAsset1 * pricesAsset1[i]) + (sharesAsset2 * pricesAsset2[i]);
            double portfolioValueYesterday = (sharesAsset1 * pricesAsset1[i - 1]) + (sharesAsset2 * pricesAsset2[i - 1]);
            returns[i - 1] = portfolioValueToday - portfolioValueYesterday;
        }

        return returns;
    }

    /**
     * Returns the price series of the first asset.
     *
     * @return the prices of asset 1
     */
    public double[] getPricesAsset1() {
        return pricesAsset1;
    }

    /**
     * Sets the price series of the first asset.
     *
     * @param pricesAsset1 the new prices of asset 1
     */
    public void setPricesAsset1(double[] pricesAsset1) {
        this.pricesAsset1 = pricesAsset1;
    }

    /**
     * Returns the price series of the second asset.
     *
     * @return the prices of asset 2
     */
    public double[] getPricesAsset2() {
        return pricesAsset2;
    }

    /**
     * Sets the price series of the second asset.
     *
     * @param pricesAsset2 the new prices of asset 2
     */
    public void setPricesAsset2(double[] pricesAsset2) {
        this.pricesAsset2 = pricesAsset2;
    }

    /**
     * Returns the dates associated with the observations.
     *
     * @return the dates array
     */
    public LocalDate[] getDates() {
        return dates;
    }

    /**
     * Sets the dates associated with the observations.
     *
     * @param dates the new dates array
     */
    public void setDates(LocalDate[] dates) {
        this.dates = dates;
    }

    /**
     * Plots the price series of the first asset.
     *
     * @throws IOException if an error occurs during plotting
     */
    public void plotPricesAsset1() throws IOException {
        DataCollectionAndPlotting.plotData(dates, pricesAsset1, "Prices Asset 1");
    }

    /**
     * Plots the price series of the second asset.
     *
     * @throws IOException if an error occurs during plotting
     */
    public void plotPricesAsset2() throws IOException {
        DataCollectionAndPlotting.plotData(dates, pricesAsset2, "Prices Asset 2");
    }

    /**
     * Plots the portfolio returns time series.
     *
     * @param budget1 the capital invested in the first asset
     * @param budget2 the capital invested in the second asset
     * @throws IOException if an error occurs during plotting
     */
    public void plotPortfolioReturns(double budget1, double budget2) throws IOException {
    	double[] returns = getPortfolioReturns(budget1, budget2);
        LocalDate[] datesToPlot = Arrays.copyOfRange(dates, 1, dates.length);
        DataCollectionAndPlotting.plotData(datesToPlot, returns, "Portfolio Returns");
    }
}