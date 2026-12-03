package accounts;

import person.AccountOwner;

public class SavingAccount extends BankAccount {

    public SavingAccount(AccountOwner accountOwner, double balance) {
        super(accountOwner, balance);
    }
}
