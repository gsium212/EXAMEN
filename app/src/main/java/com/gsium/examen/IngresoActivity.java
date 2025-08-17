package com.gsium.examen;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class IngresoActivity extends AppCompatActivity {

    // === Firebase ===
    private DatabaseReference mDatabase;
    private StorageReference mStorage;

    // === Vistas ===
    private TextInputEditText editTextOrden, editTextDescripcion, editTextPeriodista;
    private Button buttonGuardarImagen, buttonGrabarAudio, buttonGuardarEntrevista, buttonEliminarEntrevista;
    private TextView textViewAudioStatus;
    private ImageView imageViewPreview;

    // === Archivos ===
    private Uri imagenUri = null;
    private Uri audioUri = null;

    // === Grabación de audio ===
    private android.media.MediaRecorder mediaRecorder;
    private String audioFilePath;
    private boolean grabando = false;

    // === Control de edición ===
    private String entrevistaId;

    // === Launchers ===
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imagenUri = result.getData().getData();
                    if (imagenUri != null) {
                        imageViewPreview.setImageURI(imagenUri);
                        Log.d("IngresoActivity", "Imagen seleccionada: " + imagenUri.toString());
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ingreso);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // === Inicializar Firebase ===
        mDatabase = FirebaseDatabase.getInstance().getReference("Entrevistas");
        mStorage = FirebaseStorage.getInstance().getReference();

        // === Enlazar vistas ===
        editTextOrden = findViewById(R.id.edit_text_orden);
        editTextDescripcion = findViewById(R.id.edit_text_descripcion);
        editTextPeriodista = findViewById(R.id.edit_text_periodista);
        imageViewPreview = findViewById(R.id.image_view);

        buttonGuardarImagen = findViewById(R.id.button_guardar_imagen);
        buttonGrabarAudio = findViewById(R.id.button_grabar_audio);
        buttonGuardarEntrevista = findViewById(R.id.button_guardar_entrevista);
        buttonEliminarEntrevista = findViewById(R.id.button_eliminar_entrevista);
        textViewAudioStatus = findViewById(R.id.text_view_audio_status);

        // === Configurar listeners ===
        setupClickListeners();

        // === Modo edición ===
        String id = getIntent().getStringExtra("ENTREVISTA_ID");
        if (id != null) {
            this.entrevistaId = id;
            buttonGuardarEntrevista.setText("Actualizar");
            buttonEliminarEntrevista.setVisibility(Button.VISIBLE);
            cargarDatosParaEdicion(id);
        } else {
            this.entrevistaId = null;
            buttonEliminarEntrevista.setVisibility(Button.GONE);
        }
    }

    private void setupClickListeners() {
        // === Seleccionar imagen con ACTION_OPEN_DOCUMENT ===
        buttonGuardarImagen.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/jpeg", "image/png"});
            galleryLauncher.launch(intent);
        });

        // === Grabar audio interno ===
        buttonGrabarAudio.setOnClickListener(v -> {
            if (grabando) {
                detenerGrabacion();
                buttonGrabarAudio.setText("Grabar Audio");
                buttonGrabarAudio.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE53935));
            } else {
                if (checkPermission()) {
                    iniciarGrabacion();
                    buttonGrabarAudio.setText("Detener Grabación");
                    buttonGrabarAudio.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF9C27B0));
                } else {
                    Toast.makeText(this, "Permiso de micrófono requerido", Toast.LENGTH_SHORT).show();
                }
            }
            grabando = !grabando;
        });

        // === Guardar o actualizar ===
        buttonGuardarEntrevista.setOnClickListener(v -> subirArchivosYGuardar());

        // === Eliminar entrevista ===
        buttonEliminarEntrevista.setOnClickListener(v -> {
            if (entrevistaId != null) {
                new AlertDialog.Builder(this)
                        .setTitle("Eliminar Entrevista")
                        .setMessage("¿Estás seguro? Esta acción no se puede deshacer.")
                        .setPositiveButton("Eliminar", (d, w) -> {
                            mDatabase.child(entrevistaId).removeValue()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "✅ Eliminada", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "❌ Error al eliminar", Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
    }

    private boolean checkPermission() {
        return android.Manifest.permission.RECORD_AUDIO != null &&
                getPackageManager().checkPermission(android.Manifest.permission.RECORD_AUDIO, getPackageName())
                        == getPackageManager().PERMISSION_GRANTED;
    }

    private void iniciarGrabacion() {
        audioFilePath = getExternalFilesDir(null) + "/grabacion_" + System.currentTimeMillis() + ".3gp";

        mediaRecorder = new android.media.MediaRecorder();
        mediaRecorder.setAudioSource(android.media.MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(android.media.MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(android.media.MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(audioFilePath);

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            textViewAudioStatus.setText("🔴 Grabando...");
            textViewAudioStatus.setTextColor(0xFFFF0000);
            Toast.makeText(this, "Grabando...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("IngresoActivity", "Error al preparar grabación", e);
            Toast.makeText(this, "Error al grabar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            detenerGrabacion();
        }
    }

    private void detenerGrabacion() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
                File file = new File(audioFilePath);
                audioUri = Uri.fromFile(file);
                textViewAudioStatus.setText("✅ Audio grabado listo");
                textViewAudioStatus.setTextColor(0xFF4CAF50);
                Toast.makeText(this, "Grabación finalizada", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e("IngresoActivity", "Error al detener grabación", e);
                Toast.makeText(this, "Error al detener: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cargarDatosParaEdicion(String id) {
        mDatabase.child(id).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                Entrevista entrevista = snapshot.getValue(Entrevista.class);
                if (entrevista != null) {
                    editTextOrden.setText(entrevista.getIdOrden());
                    editTextDescripcion.setText(entrevista.getDescripcion());
                    editTextPeriodista.setText(entrevista.getPeriodista());

                    if (entrevista.getImagenUrl() != null && !entrevista.getImagenUrl().isEmpty()) {
                        imagenUri = Uri.parse(entrevista.getImagenUrl());
                        imageViewPreview.setImageURI(imagenUri);
                    }

                    textViewAudioStatus.setText("Audio ya grabado");
                    textViewAudioStatus.setTextColor(0xFF2196F3);
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
        });
    }

    private void subirArchivosYGuardar() {
        String idOrden = editTextOrden.getText().toString().trim();
        String descripcion = editTextDescripcion.getText().toString().trim();
        String periodista = editTextPeriodista.getText().toString().trim();

        // Validaciones
        if (idOrden.isEmpty()) { editTextOrden.setError("Requerido"); editTextOrden.requestFocus(); return; }
        if (descripcion.isEmpty()) { editTextDescripcion.setError("Requerido"); editTextDescripcion.requestFocus(); return; }
        if (periodista.isEmpty()) { editTextPeriodista.setError("Requerido"); editTextPeriodista.requestFocus(); return; }
        if (imagenUri == null) { Toast.makeText(this, "Debe seleccionar una imagen", Toast.LENGTH_SHORT).show(); return; }
        if (audioUri == null) { Toast.makeText(this, "Debe grabar un audio", Toast.LENGTH_SHORT).show(); return; }

        if (entrevistaId == null) {
            subirImagenYAudio(idOrden, descripcion, periodista);
        } else {
            actualizarSoloDatos(idOrden, descripcion, periodista);
        }
    }

    // ✅ Método corregido: convierte content:// a file://
    private Uri copyUriToFile(Uri contentUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(contentUri);
            if (inputStream == null) return null;

            String fileName = "temp_image_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getCacheDir(), fileName);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();

            return Uri.fromFile(file);
        } catch (Exception e) {
            Log.e("IngresoActivity", "Error al copiar URI", e);
            return null;
        }
    }

    private void subirImagenYAudio(String idOrden, String descripcion, String periodista) {
        if (imagenUri == null) {
            Toast.makeText(this, "Debe seleccionar una imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Convertir URI de contenido a archivo local
        Uri fileUri = copyUriToFile(imagenUri);
        if (fileUri == null) {
            Toast.makeText(this, "No se pudo acceder a la imagen", Toast.LENGTH_SHORT).show();
            return;
        }

        // Subir imagen
        String imageName = "imagen_" + System.currentTimeMillis() + ".jpg";
        StorageReference imagenRef = mStorage.child("imagenes").child(imageName);

        UploadTask uploadTask = imagenRef.putFile(fileUri);
        uploadTask.addOnSuccessListener(taskSnapshot -> {
            imagenRef.getDownloadUrl().addOnSuccessListener(uriImagen -> {
                String urlImagen = uriImagen.toString();

                // Subir audio
                String audioName = "audio_" + System.currentTimeMillis() + ".3gp";
                StorageReference audioRef = mStorage.child("audios").child(audioName);
                audioRef.putFile(audioUri)
                        .addOnSuccessListener(taskSnapshotAudio -> {
                            audioRef.getDownloadUrl().addOnSuccessListener(uriAudio -> {
                                String urlAudio = uriAudio.toString();
                                guardarEntrevistaEnDB(idOrden, descripcion, periodista, urlImagen, urlAudio);
                            });
                        })
                        .addOnFailureListener(e -> {
                            Log.e("IngresoActivity", "Error al subir audio", e);
                            Toast.makeText(this, "Error al subir audio: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            });
        }).addOnFailureListener(e -> {
            Log.e("IngresoActivity", "Error al subir imagen", e);
            Toast.makeText(this, "Error al subir imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void guardarEntrevistaEnDB(String idOrden, String descripcion, String periodista,
                                       String urlImagen, String urlAudio) {
        String id = mDatabase.push().getKey();
        long fecha = System.currentTimeMillis();
        Entrevista nuevaEntrevista = new Entrevista(idOrden, descripcion, periodista, fecha, urlImagen, urlAudio);

        if (id != null) {
            mDatabase.child(id).setValue(nuevaEntrevista)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "✅ Guardada con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.e("IngresoActivity", "Error en DB", e);
                        Toast.makeText(this, "❌ Error en base de datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    private void actualizarSoloDatos(String idOrden, String descripcion, String periodista) {
        DatabaseReference ref = mDatabase.child(entrevistaId);
        ref.child("idOrden").setValue(idOrden);
        ref.child("descripcion").setValue(descripcion);
        ref.child("periodista").setValue(periodista);
        Toast.makeText(this, "✅ Actualizado", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }

        // ✅ Limpiar archivos temporales
        File cacheDir = getCacheDir();
        File[] files = cacheDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().startsWith("temp_image_")) {
                    file.delete();
                }
            }
        }
    }
}