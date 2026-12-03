package di;

import accounts.services.BankAccountService;
import accounts.services.IBankAccountService;
import accounts.services.decorators.BankAccountWithLoggerService;
import accounts.services.decorators.BankAccountWithLoggerWithTimeService;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import currency.Currency;
import currency.CurrencyConverterService;
import currency.MoneyFormatterService;
import notifier.EmailNotifierService;
import notifier.NotifierService;

public class BankModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(NotifierService.class).to(EmailNotifierService.class);

        bindConstant().annotatedWith(Names.named("bankCode")).to("0800");

        bind(IBankAccountService.class).annotatedWith(Names.named("plain"))
                .to(BankAccountService.class);
    }

    @Provides
    @Named("logger")
    IBankAccountService bankAccountWithLoggerService(@Named("plain") IBankAccountService plain) {
        return new BankAccountWithLoggerService(plain);
    }

    @Provides
    @Named("time")
    IBankAccountService bankAccountWithTimeLoggerService(@Named("plain") IBankAccountService plain) {
        return new BankAccountWithLoggerWithTimeService(plain);
    }

    @Provides
    @Named("loggerAndTime")
    IBankAccountService bankAccountWithLoggerAndTimeLoggerService(@Named("time") IBankAccountService time) {
        return new BankAccountWithLoggerService(time);
    }

    @Provides
    @Singleton
    MoneyFormatterService moneyFormatterService(CurrencyConverterService currencyConverterService) {
        return new MoneyFormatterService(currencyConverterService, Currency.EUR);
    }
}
