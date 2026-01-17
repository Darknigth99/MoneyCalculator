package software.ulpgc.moneycalculator.application.Database;

import software.ulpgc.moneycalculator.architecture.io.CurrencyRecorder;
import software.ulpgc.moneycalculator.architecture.model.Currency;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

public class DatabaseCurrencyRecorder implements CurrencyRecorder {
    private final Connection connection;
    private final PreparedStatement statement;

    public DatabaseCurrencyRecorder(Connection connection) {
        try {
            this.connection = connection;
            createCurrencyTableIfNotExists();
            statement = connection.prepareStatement("INSERT INTO currencies (code, country) VALUES (?, ?)");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void createCurrencyTableIfNotExists() throws SQLException {
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS currencies(code TEXT, country TEXT)");
    }

    @Override
    public void record(Stream<Currency> currency) {
        try {
            currency.forEach(this::record);
            flushBatch();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void record(Currency currency) {
        try {
            write(currency);
            flushBatchIfRequired();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private int counter = 0;
    private void flushBatchIfRequired() throws SQLException {
        if (++counter % 10_000 != 0) return;
        flushBatch();
    }

    private void flushBatch() throws SQLException {
        statement.executeBatch();
    }

    private void write(Currency currency) throws SQLException {
        statement.setString(1, currency.code());
        statement.setString(2, currency.country());
        statement.addBatch();
    }

}
