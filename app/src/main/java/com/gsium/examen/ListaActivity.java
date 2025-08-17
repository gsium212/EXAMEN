package com.gsium.examen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ListaActivity extends AppCompatActivity {

    // === Vistas ===
    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private FloatingActionButton fabAdd;

    // === Firebase ===
    private DatabaseReference mDatabase;

    // === Adaptador y datos ===
    private EntrevistaAdapter adapter;
    private ArrayList<Entrevista> listaEntrevistas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);

        // === Enlazar vistas ===
        recyclerView = findViewById(R.id.recycler_view_entrevistas);
        textViewEmpty = findViewById(R.id.text_view_empty);
        fabAdd = findViewById(R.id.fab_add);

        // === Configurar RecyclerView ===
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true); // Mejora rendimiento

        // === Inicializar lista y adaptador ===
        listaEntrevistas = new ArrayList<>();
        adapter = new EntrevistaAdapter(this, listaEntrevistas);
        recyclerView.setAdapter(adapter);

        // === Inicializar Firebase ===
        mDatabase = FirebaseDatabase.getInstance().getReference("Entrevistas");

        // === Escuchar cambios en la base de datos ===
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaEntrevistas.clear(); // Limpiar antes de cargar

                // Recorrer cada nodo hijo en "Entrevistas"
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Entrevista entrevista = dataSnapshot.getValue(Entrevista.class);
                    if (entrevista != null) {
                        entrevista.setFirebaseId(dataSnapshot.getKey()); // Guardar el ID de Firebase
                        listaEntrevistas.add(entrevista);
                    }
                }

                // === Actualizar UI según el estado de la lista ===
                if (listaEntrevistas.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    textViewEmpty.setVisibility(View.VISIBLE);
                } else {
                    recyclerView.setVisibility(View.VISIBLE);
                    textViewEmpty.setVisibility(View.GONE);
                }

                // Notificar al adaptador que los datos han cambiado
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Ocurrió un error al leer desde Firebase
                Toast.makeText(ListaActivity.this, "Error al cargar datos: " + error.getMessage(), Toast.LENGTH_LONG).show();

                // Mostrar mensaje de error
                textViewEmpty.setText("No se pudo cargar\n" + error.getMessage());
                textViewEmpty.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.ic_outline_error_24, 0, 0);
                textViewEmpty.setGravity(android.view.Gravity.CENTER);

                recyclerView.setVisibility(View.GONE);
                textViewEmpty.setVisibility(View.VISIBLE);
            }
        });

        // === Botón flotante: agregar nueva entrevista ===
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, IngresoActivity.class);
            startActivity(intent);
        });
    }
}