package com.biblioteca.servicio_principal;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String seccion; // INFANTIL, NOVELA, TECNICO, REFERENCIA

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "autor_id")
    @JsonBackReference
    private Autor autor;

    // No se guarda en MySQL; se llena preguntandole al servicio auxiliar
    @Transient
    private Double multaPorDia;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    public Double getMultaPorDia() { return multaPorDia; }
    public void setMultaPorDia(Double multaPorDia) { this.multaPorDia = multaPorDia; }

    // Para que en el JSON del libro salga el nombre del autor
    public String getNombreAutor() {
        if (autor != null) {
            return autor.getNombre();
        }
        return null;
    }
}