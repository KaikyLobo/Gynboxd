package br.edu.pucgo.gynboxd.api;

import br.edu.pucgo.gynboxd.Evento;
import br.edu.pucgo.gynboxd.RespostaAtividades;
import br.edu.pucgo.gynboxd.RespostaDestaques;
import br.edu.pucgo.gynboxd.RespostaEventos;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("atividades")
    Call<RespostaAtividades> getAtividades(@Query("pagina") Integer pagina, @Query("tamanho") Integer tamanho);

    @GET("eventos/destaques")
    Call<RespostaDestaques> getDestaques(@Query("limite") Integer limite);

    @GET("eventos")
    Call<RespostaEventos> getEventos(@Query("categoria") String categoria, @Query("cidade") String cidade,
                                    @Query("data") String data, @Query("pagina") Integer pagina,
                                    @Query("tamanho") Integer tamanho);

    @GET("eventos/{id}")
    Call<Evento> getEvento(@Path("id") long id);
}
