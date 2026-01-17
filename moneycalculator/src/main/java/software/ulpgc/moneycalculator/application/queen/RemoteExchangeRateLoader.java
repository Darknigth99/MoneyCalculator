package software.ulpgc.moneycalculator.application.queen;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDate;

public class RemoteExchangeRateLoader implements software.ulpgc.moneycalculator.architecture.io.ExchangeRateLoader {
    private static final String ApiKey = "aeb1cd5ef6081142040d717f";
    private static final String ApiUrl = "https://v6.exchangerate-api.com/v6/API-KEY/".replace("API-KEY", ApiKey);

    @Override
    public ExchangeRate load(Currency from, Currency to) {
        try {
            return new ExchangeRate(
                    LocalDate.now(),
                    from,
                    to,
                    readConversionRate(new URL(ApiUrl + "pair/" + from.code() + "/" + to.code()))
            );
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private double readConversionRate(URL url) throws IOException {
        return readConversionRate(url.openConnection());
    }

    private double readConversionRate(URLConnection connection) throws IOException {
        try (InputStream inputStream = connection.getInputStream()) {
            return readConversionRate(new String(new BufferedInputStream(inputStream).readAllBytes()));
        }
    }

    private double readConversionRate(String json) {
        return readConversionRate(new Gson().fromJson(json, JsonObject.class));
    }

    private double readConversionRate(JsonObject object) {
        return object.get("conversion_rate").getAsDouble();
    }

}
