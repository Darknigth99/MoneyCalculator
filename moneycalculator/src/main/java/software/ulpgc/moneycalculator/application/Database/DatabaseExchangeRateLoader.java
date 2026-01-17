package software.ulpgc.moneycalculator.application.Database;

import software.ulpgc.moneycalculator.architecture.io.ExchangeRateLoader;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class DatabaseExchangeRateLoader implements ExchangeRateLoader  {
    private final Connection connection;
    private final PreparedStatement statement;
    private final DatabaseCurrencyLoader currencyLoader;

    public DatabaseExchangeRateLoader(Connection connection, DatabaseCurrencyLoader currencyLoader) {
        try {
            this.connection = connection;
            this.currencyLoader = currencyLoader;
            this.statement = connection.prepareStatement("SELECT * FROM exchangeRates WHERE toCode = ? AND fromCode = ? LIMIT 1");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public ExchangeRate load(Currency from, Currency to) {
        try {
            return readExchangeRateFrom(query(from, to));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private ExchangeRate readExchangeRateFrom(ResultSet query) {
        try {
            return query.next() ? readExchangeRateIn(query) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private ExchangeRate readExchangeRateIn(ResultSet query) throws SQLException {
        return new ExchangeRate(
                getLocalDate(query),
                loadCurrency(query, 2),
                loadCurrency(query, 4),
                query.getDouble(6)
        );
    }

    private static LocalDate getLocalDate(ResultSet query) throws SQLException {
        return query.getTimestamp(1).toLocalDateTime().toLocalDate();
    }

    private Currency loadCurrency(ResultSet query, int position) throws SQLException {
        return currencyLoader.loadOneCurrencyFromCode(query.getString(position));
    }

    private ResultSet query(Currency from, Currency to) throws SQLException {
        statement.setString(1, to.code());
        statement.setString(2, from.code());
        return statement.executeQuery();
    }
}
