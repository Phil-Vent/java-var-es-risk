package it.univr.riskmanagement;

import java.io.IOException;

public class Tests {

    public static void main(String[] args) throws IOException {
    	/*We chose these assets because they belong to two distinct markets: 
    	one is the American automotive market and the other is the pharmaceutical market.
    	So they are independent. We chose stocks that are listed on the same exchange, 
    	the New York Stock Exchange. This is because, initially, we had chosen stocks 
    	listed on different exchanges and encountered data volume issues, which were 
    	resolved by choosing the same exchange*/
    	
    	// Defining budgets variables
        double budget1 = 500000;
        double budget2 = 500000;
        
        // Defining insturmental variables
        int windowLength = 250;
        double alphaVaR = 0.01;
        double alphaES = 0.025;
        int simulations = 100000;

        System.out.println("Importing data and elaborating returns...");
        
        // Initializing DataManagement class
        DataManagement dm = new DataManagement();
        
        // Getting prices and returns
        double[] pricesA1 = dm.getPricesAsset1();
        double[] pricesA2 = dm.getPricesAsset2();
        double[] portfolioReturns = dm.getPortfolioReturns(budget1, budget2);

        System.out.println("\nStarting computing risk measures on Rolling Window...");

        // Evaluating historical VaR and ES using RiskMeasures static methods
        System.out.print("    -> Computing Historical VaR and ES ... ");
        double[] histVaR = RiskMeasures.iterateHistoricalVaR(portfolioReturns, alphaVaR, windowLength);
        double[] histES = RiskMeasures.iterateHistoricalES(portfolioReturns, alphaES, windowLength);
        System.out.println("Done.");

        // Evaluating normal VaR and ES using RiskMeasures static methods
        System.out.print("    -> Computing Normal VaR and ES ... ");
        double[] normVaR = RiskMeasures.iterateNormalVaR(portfolioReturns, alphaVaR, windowLength);
        double[] normES = RiskMeasures.iterateNormalES(portfolioReturns, alphaES, windowLength);
        System.out.println("Done.");

        // Evaluating monteCarlo VaR and ES using RiskMeasures static methods
        System.out.print("    -> Computing MonteCarlo VaR and ES (" + simulations + " simulations)... ");
        double[] mcVaR = RiskMeasures.iterateMonteCarloVaR(pricesA1, pricesA2, budget1, budget2, alphaVaR, windowLength, simulations);
        double[] mcES = RiskMeasures.iterateMonteCarloES(pricesA1, pricesA2, budget1, budget2, alphaES, windowLength, simulations);
        System.out.println("Done.");

        System.out.println("\n------------------------------------------------");
        System.out.println("EXECUTION COMPLETED");
        System.out.println("------------------------------------------------");

        System.out.println("\nResults of the last available trading day");
        System.out.println("--------------------------------------------------");
        System.out.printf(" %-15s | %-12s | %-12s \n", "Method", "VaR (1.0%)", "ES (2.5%)");
        System.out.println("--------------------------------------------------");
        System.out.printf(" %-15s | %-12.2f | %-12.2f \n", "Historical", histVaR[histVaR.length - 1], histES[histES.length - 1]);
        System.out.printf(" %-15s | %-12.2f | %-12.2f \n", "Normal", normVaR[normVaR.length - 1], normES[normES.length - 1]);
        System.out.printf(" %-15s | %-12.2f | %-12.2f \n", "Monte Carlo", mcVaR[mcVaR.length - 1], mcES[mcES.length - 1]);
        System.out.println("--------------------------------------------------");
        
        // Plotting functions
        dm.plotPricesAsset1();
        dm.plotPricesAsset2();
        dm.plotPortfolioReturns(budget1, budget2);
        
        // Using RiskMeasures class to plot relative graph
        RiskMeasures.plotIterateHistoricalVaR(dm.getDates(), portfolioReturns, alphaVaR, windowLength);
        RiskMeasures.plotIterateHistoricalES(dm.getDates(), portfolioReturns, alphaES, windowLength);

        RiskMeasures.plotIterateNormalVaR(dm.getDates(), portfolioReturns, alphaVaR, windowLength);
        RiskMeasures.plotIterateNormalES(dm.getDates(), portfolioReturns, alphaES, windowLength);

        RiskMeasures.plotIterateMonteCarloVaR(dm.getDates(), pricesA1, pricesA2, budget1, budget2, alphaVaR, windowLength, simulations);
        RiskMeasures.plotIterateMonteCarloES(dm.getDates(), pricesA1, pricesA2, budget1, budget2, alphaES, windowLength, simulations);
    }
}