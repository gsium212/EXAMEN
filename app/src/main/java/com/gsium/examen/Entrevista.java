package com.gsium.examen;

import androidx.annotation.Keep;

/**
 * Modelo que representa una entrevista en la aplicación.
 * Se utiliza para almacenar y recuperar datos desde Firebase.
 */
@Keep // Evita que ProGuard/Minify obfusque esta clase si usas minificación
public class Entrevista {

    // ID generado por Firebase (opcional: puede usarse para referencia local)
    private String firebaseId;

    // Datos principales de la entrevista
    private String idOrden;
    private String descripcion;
    private String periodista;
    private long fecha; // Timestamp en milisegundos

    // URLs de los archivos subidos a Firebase Storage
    private String imagenUrl;
    private String audioUrl;

    /**
     * Constructor vacío requerido por Firebase para la deserialización.
     * No eliminar.
     */
    public Entrevista() {
    }

    /**
     * Constructor principal para crear una nueva entrevista.
     *
     * @param idOrden      Identificador único de la orden
     * @param descripcion  Descripción de la entrevista
     * @param periodista   Nombre del periodista que realizó la entrevista
     * @param fecha        Fecha en formato timestamp (System.currentTimeMillis())
     * @param imagenUrl    URL pública de la imagen en Firebase Storage
     * @param audioUrl     URL pública del audio en Firebase Storage
     */
    public Entrevista(String idOrden, String descripcion, String periodista,
                      long fecha, String imagenUrl, String audioUrl) {
        this.idOrden = idOrden;
        this.descripcion = descripcion;
        this.periodista = periodista;
        this.fecha = fecha;
        this.imagenUrl = imagenUrl;
        this.audioUrl = audioUrl;
    }

    // === Getters y Setters ===

    public String getFirebaseId() {
        return firebaseId;
    }

    public void setFirebaseId(String firebaseId) {
        this.firebaseId = firebaseId;
    }

    public String getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(String idOrden) {
        this.idOrden = idOrden;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getPeriodista() {
        return periodista;
    }

    public void setPeriodista(String periodista) {
        this.periodista = periodista;
    }

    public long getFecha() {
        return fecha;
    }

    public void setFecha(long fecha) {
        this.fecha = fecha;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    // Opcional: toString() para depuración
    @Override
    public String toString() {
        return "Entrevista{" +
                "firebaseId='" + firebaseId + '\'' +
                ", idOrden='" + idOrden + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", periodista='" + periodista + '\'' +
                ", fecha=" + fecha +
                ", imagenUrl='" + imagenUrl + '\'' +
                ", audioUrl='" + audioUrl + '\'' +
                '}';
    }
}