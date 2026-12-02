package br.edu.pucgo.gynboxd;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import br.edu.pucgo.gynboxd.databinding.ItemDestaqueBinding;
import java.util.ArrayList;
import java.util.List;

public class DestaqueAdapter extends RecyclerView.Adapter<DestaqueAdapter.VH> {
    public interface OnDestaqueClick { void onClick(Destaque destaque); }
    private final List<Destaque> itens = new ArrayList<>();
    private final OnDestaqueClick onClick;

    public DestaqueAdapter(List<Destaque> itens, OnDestaqueClick onClick) {
        this.itens.addAll(itens);
        this.onClick = onClick;
    }

    public void setItens(List<Destaque> novos) {
        if (itens.equals(novos)) return;
        itens.clear();
        itens.addAll(novos);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemDestaqueBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override public void onBindViewHolder(@NonNull VH holder, int position) {
        Destaque item = itens.get(position);
        ImageLoader.poster(holder.b.imgDestaque, item.imagemUrl);
        holder.b.imgDestaque.setContentDescription(holder.itemView.getContext().getString(R.string.evento_capa_de, item.nome));
        holder.b.txtNome.setText(item.nome);
        holder.b.txtAno.setText(String.valueOf(item.ano));
        holder.itemView.setOnClickListener(view -> onClick.onClick(item));
    }

    @Override public int getItemCount() { return itens.size(); }
    static class VH extends RecyclerView.ViewHolder {
        final ItemDestaqueBinding b;
        VH(ItemDestaqueBinding binding) { super(binding.getRoot()); b = binding; }
    }
}
