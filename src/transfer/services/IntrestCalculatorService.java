package transfer.services;

import accounts.SavingAccount;

public class IntrestCalculatorService {
    private static final double INTEREST_RATE = 0.05;
    private static final double INTEREST_TAX_RATE = 0.15;

    public double calculateInterest(SavingAccount savingAccount) {
        double interest = savingAccount.getBalance() * INTEREST_RATE;
        double tax = interest * INTEREST_TAX_RATE;
        return interest-tax;
    }
}
