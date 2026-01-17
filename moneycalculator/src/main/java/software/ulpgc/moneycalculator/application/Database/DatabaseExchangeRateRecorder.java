package software.ulpgc.moneycalculator.application.Database;

import software.ulpgc.moneycalculator.architecture.io.ExchangeRateRecorder;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.stream.Stream;

public class DatabaseExchangeRateRecorder implements ExchangeRateRecorder {
    private final Connection connection;
    private final PreparedStatement statement;

    public DatabaseExchangeRateRecorder(Connection connection) {
        try {
            this.connection = connection;
            createExchangeRateTableIfNotExists();
            statement = connection.prepareStatement("INSERT INTO exchangeRates " +
                    "(timestamp, fromCode, fromCountry, toCode, toCountry, rate) VALUES (?, ?, ?, ?, ?, ?)");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }


    private void createExchangeRateTableIfNotExists() throws SQLException {
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS exchangeRates " +
                "(timestamp DATETIME DEFAULT CURRENT_TIMESTAMP, fromCode TEXT, fromCountry TEXT, toCode TEXT, toCountry TEXT, rate REAL)");
    }

    @Override
    public void record(Stream<ExchangeRate> rates) {
        try {
            rates.forEach(this::record);
            flushBatch();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void record(ExchangeRate exchangeRate) {
        try {
            write(exchangeRate);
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
        System.out.println("Se ha ejecutado el flush batch");
        statement.executeBatch();
    }

    private void write(ExchangeRate exchangeRate) throws SQLException {
        statement.setTimestamp(1, Timestamp.from(Instant.now()));
        statement.setString(2, exchangeRate.from().code());
        statement.setString(3, exchangeRate.from().country());
        statement.setString(4, exchangeRate.to().code());
        statement.setString(5, exchangeRate.to().country());
        statement.setDouble(6, exchangeRate.rate());
        statement.addBatch();
    }
}
