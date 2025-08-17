package com.gsium.examen;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class EntrevistaAdapter extends RecyclerView.Adapter<EntrevistaAdapter.EntrevistaViewHolder> {

    private List<Entrevista> entrevistas;

    public EntrevistaAdapter(ListaActivity listaActivity, List<Entrevista> entrevistas) {
        this.entrevistas = entrevistas;
    }

    @NonNull
    @Override
    public EntrevistaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_entrevista, parent, false);
        return new EntrevistaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntrevistaViewHolder holder, int position) {
        Entrevista entrevista = entrevistas.get(position);
        holder.bind(entrevista);
    }

    @Override
    public int getItemCount() {
        return entrevistas.size();
    }

    static class EntrevistaViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textViewDescripcion;
        TextView textViewPeriodista;

        public EntrevistaViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_view_item);
            textViewDescripcion = itemView.findViewById(R.id.text_view_descripcion);
            textViewPeriodista = itemView.findViewById(R.id.text_view_periodista);
        }

        public void bind(Entrevista entrevista) {
            textViewDescripcion.setText(entrevista.getDescripcion());
            textViewPeriodista.setText("Periodista: " + entrevista.getPeriodista());

            // Cargar imagen con Glide
            Glide.with(itemView)
                    .load(entrevista.getImagenUrl())
                    .placeholder(R.drawable.ic_person_48)
                    .error(R.drawable.ic_person_48)
                    .into(imageView);

            // ✅ Clic normal: abrir PlayerActivity para escuchar
            itemView.setOnClickListener(v -> {
                // Verificar que el audio exista
                if (entrevista.getAudioUrl() == null || entrevista.getAudioUrl().isEmpty()) {
                    Toast.makeText(itemView.getContext(), "Audio no disponible", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Abrir PlayerActivity
                Intent intent = new Intent(itemView.getContext(), PlayerActivity.class);
                intent.putExtra("AUDIO_URL", entrevista.getAudioUrl());
                intent.putExtra("DESCRIPCION", entrevista.getDescripcion());
                itemView.getContext().startActivity(intent);
            });

            // ✅ Clic largo: abrir para editar (modo edición)
            itemView.setOnLongClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), IngresoActivity.class);
                intent.putExtra("ENTREVISTA_ID", entrevista.getFirebaseId());
                itemView.getContext().startActivity(intent);
                return true; // consume el evento
            });
        }
    }
}