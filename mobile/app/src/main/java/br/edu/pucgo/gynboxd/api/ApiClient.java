package br.edu.pucgo.gynboxd.api;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import br.edu.pucgo.gynboxd.data.ApiJson;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {
    private ApiClient() {}

    public static ApiService create(String baseUrl, boolean allowHttp) {
        if (baseUrl == null) throw new IllegalArgumentException("Endereço base da API ausente");
        URI uri = URI.create(baseUrl);
        boolean https = "https".equalsIgnoreCase(uri.getScheme());
        boolean http = "http".equalsIgnoreCase(uri.getScheme());
        boolean local = "localhost".equalsIgnoreCase(uri.getHost()) || "127.0.0.1".equals(uri.getHost())
                || "10.0.2.2".equals(uri.getHost());
        if ((!https && !(allowHttp && http && local)) || uri.getHost() == null || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null || uri.getRawFragment() != null
                || (uri.getPort() != -1 && (uri.getPort() < 1 || uri.getPort() > 65535))) {
            throw new IllegalArgumentException("Endereço base da API inválido");
        }
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .followSslRedirects(allowHttp)
                .build();
        return new Retrofit.Builder()
                .baseUrl(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(ApiJson.GSON))
                .callbackExecutor(Runnable::run)
                .build()
                .create(ApiService.class);
    }
}
