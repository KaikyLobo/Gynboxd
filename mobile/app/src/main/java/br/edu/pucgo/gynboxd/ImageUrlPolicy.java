package br.edu.pucgo.gynboxd;

import java.net.URI;
import java.net.URISyntaxException;

/** Somente URLs de rede; valores locais ou malformados usam o fallback do app. */
public final class ImageUrlPolicy {
    private ImageUrlPolicy() { }

    public static String normalize(String value) {
        return normalize(value, true);
    }

    public static String normalize(String value, boolean allowHttp) {
        if (value == null || value.trim().isEmpty()) return null;
        String url = value.trim();
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            boolean local = "localhost".equalsIgnoreCase(uri.getHost()) || "127.0.0.1".equals(uri.getHost())
                    || "10.0.2.2".equals(uri.getHost());
            return (("https".equalsIgnoreCase(scheme) || (allowHttp && local && "http".equalsIgnoreCase(scheme)))
                    && uri.getHost() != null && uri.getRawUserInfo() == null
                    && (uri.getPort() == -1 || (uri.getPort() >= 1 && uri.getPort() <= 65535))) ? url : null;
        } catch (URISyntaxException exception) {
            return null;
        }
    }
}
