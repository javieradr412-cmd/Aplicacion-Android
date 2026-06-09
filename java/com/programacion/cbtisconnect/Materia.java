package com.programacion.cbtisconnect;

public class Materia {
    private int materia_id;
    private String nombre;
    private String maestro;
    private int semestre;

    // Constructor vacío
    public Materia() {
    }

    // Constructor con parámetros
    public Materia(int materia_id, String nombre, String maestro, int semestre) {
        this.materia_id = materia_id;
        this.nombre = nombre;
        this.maestro = maestro;
        this.semestre = semestre;
    }

    // Getters y Setters para que el Adapter pueda leer los textos
    public int getMateriaId() { return materia_id; }
    public void setMateriaId(int materia_id) { this.materia_id = materia_id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getMaestro() { return maestro; }
    public void setMaestro(String maestro) { this.maestro = maestro; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }
}


