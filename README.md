# Java VaR & ES Risk Engine

A Java-based quantitative risk management tool developed to estimate and visualize the 1-day **Value at Risk (VaR at 1%, Basel II)** and **Expected Shortfall (ES at 2.5%, Basel III)** of an equally weighted, two-asset portfolio.

## Key Features
* **Rolling Window Estimation:** Computes daily risk measure time series over a 250-day rolling window (2019–2025 daily market data).
* **Three Estimation Methodologies:**
  * **Historical Simulation** (Non-parametric)
  * **Normal / Variance-Covariance** (Parametric)
  * **Monte Carlo Simulation** (Semi-parametric, 100,000 simulations assuming independent normal log-returns)
* **Automated Visualization:** Generates time series plots for asset prices, portfolio returns, and risk metrics.

## Tech Stack
* **Core:** Java
* **Data Extraction:** R (`quantmod`, `openxlsx`) via Yahoo Finance
* **Libraries:** Apache Commons Math 3, Apache POI, JFreeChart
