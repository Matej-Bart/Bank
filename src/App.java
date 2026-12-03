import accounts.BankAccount;
import accounts.StudentAccount;
import accounts.serialization.BankAccountGsonSerializer;
import accounts.serialization.BankAccountXmlSerializer;
import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import currency.Currency;
import currency.MoneyFormatterService;
import notifier.NotifierService;
import person.AccountOwner;
import person.services.AccountOwnerService;
import transfer.DepositTransferService;
import transfer.TransferTransferService;
import transfer.WithdrawTransferService;
import transfer.services.IntrestsService;
import transfer.services.TransferLoggerService;

import java.time.Duration;

public class App {
    @Inject
    private IntrestsService intrestsService;
    @Inject
    private AccountOwnerService accountOwnerService;

    @Inject
    @Named("plain")
    private IBankAccountService bankAccountService;

    @Inject
    @Named("logger")
    private IBankAccountService bankAccountWithLoggerService;

    @Inject
    @Named("time")
    private IBankAccountService bankAccountWithTimeLoggerService;

    @Inject
    @Named("loggerAndTime")
    private IBankAccountService bankAccountWithLoggerAndTimeLoggerService;

    @Inject
    private BankAccountXmlSerializer bankAccountXmlSerializer;

    @Inject
    private BankAccountGsonSerializer bankAccountGsonSerializer;

    @Inject
    private MoneyFormatterService moneyFormatterService;

    @Inject
    private DepositTransferService depositTransferService;

    @Inject
    private WithdrawTransferService withdrawTransferService;

    @Inject
    private TransferTransferService transferTransferService;

    @Inject
    private TransferLoggerService transferLoggerService;

    @Inject
    private NotifierService notifierService;

    public void run() {

        AccountOwner accountOwner = this.accountOwnerService.createAccountOwner("Matěj", "Bartoš");

        System.out.println("ORIGINAL");
        BankAccount bankAccount = bankAccountService.createCurrentBankAccount(accountOwner, 500);
        System.out.println("========");

        System.out.println("WITH LOGGER");
        BankAccount studentAccount = bankAccountWithLoggerService.createStudentBankAccount(accountOwner, 500, "Delta");
        System.out.println("========");

        System.out.println("WITH TIME LOGGER");
        BankAccount savingAccount = bankAccountWithTimeLoggerService.createSavingBankAccount(accountOwner, 500);
        System.out.println("========");

        System.out.println("WITH LOGGER AND TIME LOGGER");
        BankAccount businessAccount = bankAccountWithLoggerAndTimeLoggerService.createBusinessBankAccount(accountOwner, 500);
        System.out.println("========");

        String bankAccountXml = this.bankAccountXmlSerializer.serialize(bankAccount);
        String bankAccountXmlAll = this.bankAccountXmlSerializer.serializeAll(bankAccountService.getBankAccounts());

        String bankAccountJson = this.bankAccountGsonSerializer.serialize(bankAccount);
        String bankAccountJsonAll = this.bankAccountGsonSerializer.serializeAll(bankAccountService.getBankAccounts());

        System.out.println(bankAccountXml);
        System.out.println(bankAccountXmlAll);

        System.out.println(bankAccountJson);
        System.out.println(bankAccountJsonAll);


        for (BankAccount account: bankAccountService.getBankAccounts()){

            if (account instanceof StudentAccount) {
                StudentAccount stdAccount = (StudentAccount) account;
                System.out.println("school: " + stdAccount.getSchoolName());
            }

            System.out.println("balance: " + moneyFormatterService.format(account.getBalance(), account.getCurrency()));

        }

        printBalance(bankAccount);

        depositTransferService.deposit(bankAccount, 400);
        depositTransferService.deposit(bankAccount, 100);
        depositTransferService.deposit(bankAccount, 200);
        depositTransferService.deposit(bankAccount, 600);

        printBalance(bankAccount);

        withdrawTransferService.withdraw(bankAccount, 300);
        withdrawTransferService.withdraw(bankAccount, 300);

        withdrawTransferService.withdraw(bankAccount, 100);
        withdrawTransferService.withdraw(bankAccount, 50);
        withdrawTransferService.withdraw(bankAccount, 400);

        printBalance(bankAccount);

        System.out.println("TRANSFERS");
        BankAccount transferStudent = bankAccountService.createStudentBankAccount(accountOwner, 1000, "Delta");
        BankAccount transferBusiness = bankAccountService.createBusinessBankAccount(accountOwner, 5000);

        // 1) First transfer without any commission
        transferTransferService.transfer(transferStudent, transferBusiness, 200);
        System.out.println("Po převodu 1: " + moneyFormatterService.format(transferStudent.getBalance(), transferStudent.getCurrency())
                + " / " + moneyFormatterService.format(transferBusiness.getBalance(), transferBusiness.getCurrency()));
        // 800.0 / 5200.0

        // 2) Second transfer with a commission
        transferTransferService.transfer(transferBusiness, transferStudent, 1000);
        System.out.println("Po převodu 2: " + moneyFormatterService.format(transferStudent.getBalance(), transferStudent.getCurrency())
                + " / " + moneyFormatterService.format(transferBusiness.getBalance(), transferBusiness.getCurrency()));
        // 1800.0 / 4197.0

        System.out.println("CURRENCIES");
        BankAccount eurAccount = bankAccountService.createCurrentBankAccount(accountOwner, 100);
        eurAccount.setCurrency(Currency.EUR);
        BankAccount czkAccount = bankAccountService.createCurrentBankAccount(accountOwner, 1000);

        printBalance(eurAccount);
        printBalance(czkAccount);

        transferTransferService.transfer(eurAccount, czkAccount, 10);

        printBalance(eurAccount);
        printBalance(czkAccount);

        System.out.println("TRANSACTIONS");
        System.out.println(transferLoggerService.getAllTransactions());
        /*while(true){
            intrestsService.addIntrest();
            printBalance(savingAccount);
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }*/
        Scheduler scheduler = new Scheduler();

        scheduler.schedule(
                "Saving account interest",
                () -> {
                    intrestsService.addInterest();

                    notifierService.notify("Úrok byl připsán na účet.");

                    printBalance(savingAccount);
                },
                Schedules.afterInitialDelay(
                        Schedules.fixedDelaySchedule(Duration.ofSeconds(60)),
                        Duration.ZERO
                )
        );
    }

    private void printBalance(BankAccount bankAccount) {
        System.out.println("balance: " + moneyFormatterService.format(bankAccount.getBalance(), bankAccount.getCurrency()));
    }
}
