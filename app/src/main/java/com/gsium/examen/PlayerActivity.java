package com.gsium.examen;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

public class PlayerActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private Button btnPlayPause, btnDetener;
    private TextView textViewDescripcion;

    private String audioUrl;
    private boolean isPlaying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        // === Enlazar vistas ===
        textViewDescripcion = findViewById(R.id.text_view_descripcion_player);
        btnPlayPause = findViewById(R.id.btn_play_pause);
        btnDetener = findViewById(R.id.btn_detener);

        // === Obtener datos del Intent ===
        audioUrl = getIntent().getStringExtra("AUDIO_URL");
        String descripcion = getIntent().getStringExtra("DESCRIPCION");

        if (descripcion != null) {
            textViewDescripcion.setText(descripcion);
        } else {
            textViewDescripcion.setText("Entrevista sin descripción");
        }

        if (audioUrl == null || audioUrl.isEmpty()) {
            Toast.makeText(this, "URL de audio no disponible", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === Inicializar MediaPlayer ===
        mediaPlayer = new MediaPlayer();

        try {
            mediaPlayer.setDataSource(audioUrl);
            mediaPlayer.prepareAsync(); // Carga en segundo plano
        } catch (IOException e) {
            Toast.makeText(this, "Error al cargar el audio: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // === Listeners ===

        // Cuando el audio esté listo para reproducir
        mediaPlayer.setOnPreparedListener(mp -> {
            btnPlayPause.setEnabled(true);
            btnPlayPause.setText("Play");
            Toast.makeText(this, "Audio listo para reproducir", Toast.LENGTH_SHORT).show();
        });

        // Cuando termine la reproducción
        mediaPlayer.setOnCompletionListener(mp -> {
            btnPlayPause.setText("Play");
            isPlaying = false;
        });

        // Botón Play/Pausa
        btnPlayPause.setOnClickListener(v -> {
            if (isPlaying) {
                mediaPlayer.pause();
                btnPlayPause.setText("Play");
            } else {
                mediaPlayer.start();
                btnPlayPause.setText("Pausa");
            }
            isPlaying = !isPlaying;
        });

        // Botón Detener
        btnDetener.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                mediaPlayer.seekTo(0); // Volver al inicio
            }
            btnPlayPause.setText("Play");
            isPlaying = false;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Liberar recursos del MediaPlayer
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Pausar si la app pasa a segundo plano
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
            btnPlayPause.post(() -> btnPlayPause.setText("Play"));
        }
    }
}