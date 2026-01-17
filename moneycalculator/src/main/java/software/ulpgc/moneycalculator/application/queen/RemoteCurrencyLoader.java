package software.ulpgc.moneycalculator.application.queen;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import software.ulpgc.moneycalculator.architecture.model.Currency;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

public class RemoteCurrencyLoader implements software.ulpgc.moneycalculator.architecture.io.CurrencyLoader {
    private static final String ApiKey = "aeb1cd5ef6081142040d717f";
    private static final String ApiUrl = "https://v6.exchangerate-api.com/v6/API-KEY/".replace("API-KEY", ApiKey);

    @Override
    public Stream<Currency> loadAll() {
        try {
            return readCurrencies().stream();
        } catch (IOException e) {
            return Stream.of();
        }
    }

    private List<Currency> readCurrencies() throws IOException {
        try (InputStream is = openInputStream(createConnection())) {
            return readCurrenciesWith(jsonIn(is));
        }
    }

    private List<Currency> readCurrenciesWith(String json) {
        return readCurrenciesWith(jsonObjectIn(json));
    }

    private List<Currency> readCurrenciesWith(JsonObject jsonObject) {
        return readCurrenciesWith(jsonObject.get("supported_codes").getAsJsonArray());
    }

    private List<Currency> readCurrenciesWith(JsonArray jsonArray) {

        return jsonArray.asList().stream()
                .map(JsonElement::getAsJsonArray)
                .map(this::readCurrencyWith)
                .toList();
    }

    private Currency readCurrencyWith(JsonArray tuple) {
        return new Currency(
                tuple.get(0).getAsString(),
                tuple.get(1).getAsString()
        );
    }

    private static String jsonIn(InputStream is) throws IOException {
        return new String(is.readAllBytes());
    }

    private static JsonObject jsonObjectIn(String json) {
        return new Gson().fromJson(json, JsonObject.class);
    }

    private InputStream openInputStream(URLConnection connection) throws IOException {
        return connection.getInputStream();
    }

    private static URLConnection createConnection() throws IOException {
        return new URL(ApiUrl + "codes").openConnection();
    }
}
