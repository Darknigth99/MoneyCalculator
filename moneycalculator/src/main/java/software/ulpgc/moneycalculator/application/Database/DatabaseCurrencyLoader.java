package software.ulpgc.moneycalculator.application.Database;

import software.ulpgc.moneycalculator.architecture.io.CurrencyLoader;
import software.ulpgc.moneycalculator.architecture.model.Currency;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class DatabaseCurrencyLoader implements CurrencyLoader {
    private final Connection connection;

    public DatabaseCurrencyLoader(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Stream<Currency> loadAll() {
        try {
            return currenciesIn(query());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Currency> currenciesIn(ResultSet query) {
        return Stream.generate(() -> currencyIn(query)).takeWhile(Objects::nonNull);
    }

    private Currency currencyIn(ResultSet query) {
        try {
            return query.next() ? readCurrencyFrom(query) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Currency readCurrencyFrom(ResultSet query) throws SQLException {
        return new Currency(
                query.getString(1),
                query.getString(2)
        );
    }

    private ResultSet query() throws SQLException {
        return connection.createStatement().executeQuery("SELECT * FROM currencies");
    }

    public Currency loadOneCurrencyFromCode(String code) {
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT * FROM currencies WHERE code = ? LIMIT 1")) {
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? new Currency(rs.getString(1), rs.getString(2)) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
