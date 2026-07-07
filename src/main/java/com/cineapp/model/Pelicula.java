package com.cineapp.model;

import java.util.Objects;

/**
 * Entidad que representa una obra disponible en la cartelera (RF-9 a RF-11),
 * con titulo, duracion en minutos y clasificacion o genero.
 */
public class Pelicula {

    private String id;
    private String titulo;
    private int duracionMinutos;
    private String clasificacion;

    public Pelicula(String id, String titulo, int duracionMinutos, String clasificacion) {
        this.id = id;
        this.titulo = titulo;
        this.duracionMinutos = duracionMinutos;
        this.clasificacion = clasificacion;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pelicula)) return false;
        Pelicula pelicula = (Pelicula) o;
        return Objects.equals(id, pelicula.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo + " (" + clasificacion + ", " + duracionMinutos + " min)";
    }
}
