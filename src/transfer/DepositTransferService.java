package transfer;

import accounts.BankAccount;
import accounts.StudentAccount;
import com.google.inject.Inject;
import transfer.services.TransferLoggerService;

public class DepositTransferService {

    private static final double STUDENT_ACCOUNT_DEPOSIT_BONUS = 0.005;

    @Inject
    private TransferLoggerService transferLoggerService;

    public void deposit(BankAccount bankAccount, double amount) {
        double newBalance = bankAccount.getBalance() + amount;

        if (bankAccount instanceof StudentAccount) {
            double depositBonus = amount * STUDENT_ACCOUNT_DEPOSIT_BONUS;

            newBalance += depositBonus;
        }

        bankAccount.setBalance(newBalance);
        transferLoggerService.logDeposit(bankAccount, amount);
    }

}
