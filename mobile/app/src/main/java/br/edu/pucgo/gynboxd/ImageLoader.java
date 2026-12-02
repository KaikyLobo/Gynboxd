package br.edu.pucgo.gynboxd;

import android.widget.ImageView;
import com.bumptech.glide.Glide;

/** Cada bind substitui a requisição anterior, inclusive quando a URL vem vazia. */
public final class ImageLoader {
    private ImageLoader() { }

    public static void poster(ImageView image, String url) {
        Glide.with(image).load(ImageUrlPolicy.normalize(url, BuildConfig.DEBUG))
                .placeholder(R.drawable.capa_padrao).fallback(R.drawable.capa_padrao)
                .error(R.drawable.ic_image_error).centerCrop().into(image);
    }

    public static void avatar(ImageView image, String url, String autor) {
        int[] colors = {R.drawable.bg_avatar_green, R.drawable.bg_avatar_orange, R.drawable.bg_avatar_blue};
        int fallback = colors[Math.floorMod(autor == null ? 0 : autor.hashCode(), colors.length)];
        Glide.with(image).load(ImageUrlPolicy.normalize(url, BuildConfig.DEBUG))
                .placeholder(fallback).fallback(fallback).error(fallback).circleCrop().into(image);
    }
}
