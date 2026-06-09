package com.programacion.cbtisconnect;

public class Calificacion {
    private int id_alumno;
    private int id_materia;
    private double parcial1;
    private double parcial2;
    private double parcial3;

    public Calificacion() {
    }

    public Calificacion(int id_alumno, int id_materia, double parcial1, double parcial2, double parcial3) {
        this.id_alumno = id_alumno;
        this.id_materia = id_materia;
        this.parcial1 = parcial1;
        this.parcial2 = parcial2;
        this.parcial3 = parcial3;
    }

    public int getIdAlumno() { return id_alumno; }
    public void setIdAlumno(int id_alumno) { this.id_alumno = id_alumno; }

    public int getIdMateria() { return id_materia; }
    public void setIdMateria(int id_materia) { this.id_materia = id_materia; }

    public double getParcial1() { return parcial1; }
    public void setParcial1(double parcial1) { this.parcial1 = parcial1; }

    public double getParcial2() { return parcial2; }
    public void setParcial2(double parcial2) { this.parcial2 = parcial2; }

    public double getParcial3() { return parcial3; }
    public void setParcial3(double parcial3) { this.parcial3 = parcial3; }
}