package transfer.services;

import accounts.BankAccount;
import accounts.SavingAccount;
import accounts.services.IBankAccountService;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import transfer.DepositTransferService;

import java.util.ArrayList;
import java.util.List;

public class IntrestsService {
@Inject
@Named("plain")
private IBankAccountService bankAccountService;
@Inject
private DepositTransferService depositTransferService;
@Inject
private IntrestCalculatorService intrestCalculatorService;
public List<SavingAccount> getSavingAccounts() {
    List<BankAccount> bankAccounts = bankAccountService.getBankAccounts();
    List<SavingAccount> savingAccounts = new ArrayList<>();
    for(BankAccount account: bankAccounts)
    {
        if (account instanceof SavingAccount savingAccount){
            savingAccounts.add(savingAccount);
        }
    }
    return savingAccounts;
}
public void addInterest ()
{
    List<SavingAccount> savingAccounts = getSavingAccounts();
    for (SavingAccount savingAccount: savingAccounts){
        depositTransferService.deposit(savingAccount,intrestCalculatorService.calculateInterest(savingAccount));
    }
}
}
