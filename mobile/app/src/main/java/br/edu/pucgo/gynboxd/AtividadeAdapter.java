package br.edu.pucgo.gynboxd;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import br.edu.pucgo.gynboxd.databinding.ItemAtividadeBinding;
import java.util.ArrayList;
import java.util.List;

public class AtividadeAdapter extends RecyclerView.Adapter<AtividadeAdapter.VH> {
    public interface OnAtividadeClick { void onClick(Atividade atividade); }
    private final List<Atividade> itens = new ArrayList<>();
    private final OnAtividadeClick onClick;

    public AtividadeAdapter(List<Atividade> itens, OnAtividadeClick onClick) {
        this.itens.addAll(itens);
        this.onClick = onClick;
    }

    public void setItens(List<Atividade> novos) {
        if (itens.equals(novos)) return;
        itens.clear();
        itens.addAll(novos);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemAtividadeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH holder, int position) {
        Atividade item = itens.get(position);
        Context context = holder.itemView.getContext();
        ImageLoader.avatar(holder.b.vAvatar, item.avatarUrl, item.autor);
        ImageLoader.poster(holder.b.imgPoster, item.imagemUrl);
        holder.b.vAvatar.setContentDescription(context.getString(R.string.home_avatar, item.autor));
        holder.b.imgPoster.setContentDescription(context.getString(R.string.evento_capa_de, item.titulo));

        String acao;
        switch (item.tipo) {
            case "adicionou_lista": acao = context.getString(R.string.home_acao_lista, item.itemCitado); break;
            case "curtiu": acao = context.getString(R.string.home_acao_curtiu, item.itemCitado); break;
            default: acao = context.getString(R.string.home_acao_avaliou);
        }
        SpannableStringBuilder texto = new SpannableStringBuilder(item.autor + " " + acao);
        int branco = ContextCompat.getColor(context, R.color.text_primary);
        destacar(texto, 0, item.autor.length(), branco);
        if (item.itemCitado != null) {
            int inicio = texto.toString().indexOf(item.itemCitado, item.autor.length());
            destacar(texto, inicio, inicio + item.itemCitado.length(), branco);
        }
        holder.b.txtAcao.setText(texto);
        SpannableStringBuilder titulo = new SpannableStringBuilder(item.titulo + " " + item.ano);
        destacar(titulo, 0, item.titulo.length(), branco);
        holder.b.txtTitulo.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        holder.b.txtTitulo.setText(titulo);
        holder.b.ratingNota.setVisibility(item.nota == null ? View.GONE : View.VISIBLE);
        holder.b.ratingNota.setRating(item.nota == null ? 0f : item.nota);
        holder.b.ratingNota.setContentDescription(item.nota == null ? null : context.getString(R.string.home_nota, item.nota));
        holder.itemView.setOnClickListener(view -> onClick.onClick(item));
    }

    private static void destacar(SpannableStringBuilder texto, int inicio, int fim, int cor) {
        if (inicio < 0 || inicio >= fim || fim > texto.length()) return;
        texto.setSpan(new StyleSpan(Typeface.BOLD), inicio, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        texto.setSpan(new ForegroundColorSpan(cor), inicio, fim, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    @Override public int getItemCount() { return itens.size(); }
    static class VH extends RecyclerView.ViewHolder {
        final ItemAtividadeBinding b;
        VH(ItemAtividadeBinding binding) { super(binding.getRoot()); b = binding; }
    }
}
