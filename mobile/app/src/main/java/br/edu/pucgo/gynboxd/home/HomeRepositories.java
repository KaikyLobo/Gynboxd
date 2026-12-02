package br.edu.pucgo.gynboxd.home;

import android.content.Context;
import androidx.core.content.ContextCompat;
import br.edu.pucgo.gynboxd.BuildConfig;
import br.edu.pucgo.gynboxd.api.ApiClient;
import br.edu.pucgo.gynboxd.data.HomeRepository;
import br.edu.pucgo.gynboxd.data.MockHomeRepository;
import br.edu.pucgo.gynboxd.data.RemoteHomeRepository;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class HomeRepositories {
    private static final Executor IO = Executors.newFixedThreadPool(2);
    private HomeRepositories() { }

    public static HomeRepository create(Context context) {
        Context app = context.getApplicationContext();
        Executor main = ContextCompat.getMainExecutor(app);
        if (BuildConfig.USE_MOCK_DATA) {
            return new MockHomeRepository(name -> new InputStreamReader(
                    app.getAssets().open(name), StandardCharsets.UTF_8), IO, main);
        }
        return new RemoteHomeRepository(ApiClient.create(BuildConfig.API_BASE_URL, BuildConfig.DEBUG), main);
    }
}
