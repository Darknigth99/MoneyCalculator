package software.ulpgc.moneycalculator.application.queen;

import software.ulpgc.moneycalculator.application.Database.DatabaseCurrencyLoader;
import software.ulpgc.moneycalculator.application.Database.DatabaseCurrencyRecorder;
import software.ulpgc.moneycalculator.application.Database.DatabaseExchangeRateLoader;
import software.ulpgc.moneycalculator.application.Database.DatabaseExchangeRateRecorder;
import software.ulpgc.moneycalculator.architecture.control.ExchangeMoneyCommand;
import software.ulpgc.moneycalculator.architecture.model.Currency;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

import static java.sql.DriverManager.*;

public class Main {

    private static final File currenciesDatabse = new File("currencies.db");
    private static final File exchangeRatesDatabase = new File("exchangeRates.db");

    public static void main(String[] args) {

        try (Connection currencyConnection = getConnection("jdbc:sqlite:" + currenciesDatabse.getAbsolutePath());
        Connection exchangeRatesConnection = getConnection("jdbc:sqlite:" + exchangeRatesDatabase.getAbsolutePath())) {

            setConnections(currencyConnection, exchangeRatesConnection);

            Desktop desktop = new Desktop(getCurrencies(currencyConnection));
            desktop.addCommand("exchange", new ExchangeMoneyCommand(
                    desktop.moneyDialog(),
                    desktop.currencyDialog(),
                    getExchangesRates(exchangeRatesConnection, currencyConnection),
                    desktop.moneyDisplay()
            ));
            desktop.setVisible(true);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void setConnections(Connection currencyConnection, Connection exchangeRatesConnection) throws SQLException {
        importDatabasesIfRequiered(currencyConnection, exchangeRatesConnection);
        currencyConnection.setAutoCommit(false);
        exchangeRatesConnection.setAutoCommit(false);
    }

    private static void importDatabasesIfRequiered(Connection currencyConnection, Connection exchangeRatesConnection) {
        importCurrencyDatabaseIfRequiered(currencyConnection);
        importExchangeRateDatabaseIfRequiered(currencyConnection, exchangeRatesConnection);
    }

    private static void importExchangeRateDatabaseIfRequiered(Connection currencyConnection, Connection exchangeRatesConnection) {
        if (exchangeRatesDatabase.length() > 0) return;
        loadAllExchangesRates(
                exchangeRatesConnection,
                new DatabaseCurrencyLoader(currencyConnection).loadAll().toList(),
                new RemoteExchangeRateLoader());
    }

    private static void loadAllExchangesRates(Connection exchangeRatesConnection, List<Currency> currencies, RemoteExchangeRateLoader loader) {
        new DatabaseExchangeRateRecorder(exchangeRatesConnection).record(
            currencies.stream().flatMap(
                    from ->
                            currencies.stream()
                                    .filter(to -> !to.code().equals(from.code()))
                                    .map(to -> loader.load(from, to))
                            )
        );
    }

    private static void importCurrencyDatabaseIfRequiered(Connection currencyConnection) {
        if (currenciesDatabse.length() > 0) return;
        new DatabaseCurrencyRecorder(currencyConnection).record(new RemoteCurrencyLoader().loadAll());
    }

    private static DatabaseExchangeRateLoader getExchangesRates(Connection exchangeRatesConnection, Connection currencyConnection) {
        return new DatabaseExchangeRateLoader(exchangeRatesConnection, new DatabaseCurrencyLoader(currencyConnection));
    }

    private static List<Currency> getCurrencies(Connection currencyConnection) {
        return new DatabaseCurrencyLoader(currencyConnection).loadAll().toList();
    }
}
