class Economy {
        // static variables for the economy
    public static double gdp;
    public static double unemployment;
    public static double inflation;
    public static double startingInflation;
    public static double startingUnemployment;
}

public class EconomyManager {
        // manages monetary policy
    protected double interestRate;

    public EconomyManager(double interestRate, double gdp, double unemployment, double inflation) {
            // constructor for EconomyManager
        this.interestRate = interestRate;
        Economy.gdp = gdp;
        Economy.unemployment = unemployment;
        Economy.inflation = inflation;
        Economy.startingInflation = inflation;
        Economy.startingUnemployment = unemployment;
    }

    public void setInflation(double newInterestRate, double timelag, double flexibility) {
            // sets inflation based on new interest rate
        double oldInterestRate = interestRate;
        Economy.inflation = Economy.inflation - flexibility * (newInterestRate - oldInterestRate);
        interestRate = newInterestRate;
    }

    public void setUnemployment(double newInterestRate, double flexibility) {
            // sets unemployment based on new interest rate
        double oldInterestRate = interestRate;
        Economy.unemployment = Economy.unemployment + flexibility * (newInterestRate - oldInterestRate);
        interestRate = newInterestRate;
    }

    public void setGDP(double newInterestRate, double flexibility) {
            // sets GDP based on new interest rate
        double oldInterestRate = interestRate;
        Economy.gdp = Economy.gdp - flexibility * (newInterestRate - oldInterestRate);
        interestRate = newInterestRate;
    }
}

class EconomyManagerFiscal extends EconomyManager {
        // manages fiscal policy
    private double spending;

    public EconomyManagerFiscal(double interestRate, double gdp, double unemployment, double inflation,
            double spending) {
        // constructor for EconomyManagerFiscal
        super(interestRate, gdp, unemployment, inflation);
        this.spending = spending;
    }

    public void setInflation(double newSpending, double timelag, double flexibility) {
            // sets inflation based on new spending
        Economy.inflation = Economy.inflation + flexibility * (newSpending - spending);
    }

    public void setUnemployment(double newSpending, double flexibility) {
            // sets unemployment based on new spending
        Economy.unemployment = Economy.unemployment - flexibility * (newSpending - spending);
    }

    public void setGDP(double newSpending, double flexibility) {
            // sets GDP based on new spending
        Economy.gdp = Economy.gdp + flexibility * (newSpending - spending);
    }
}
