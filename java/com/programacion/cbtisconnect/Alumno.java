package com.programacion.cbtisconnect;

import java.util.List;

public class Alumno {
    private int _id;
    private String contrasena;
    private String nombre;
    private String apellido_paterno;
    private String apellido_materno;
    private int semestre;
    private String numero_control;
    private String tipo_usuario;    // 🔥 NUEVO
    private String specialty; // mapeado como especialidad en json
    private String especialidad;    // 🔥 NUEVO
    private List<String> materias; // Mantenemos tu List<String> tal cual lo tenías

    public Alumno() {
    }

    // Constructor completo actualizado con los campos nuevos
    public Alumno(int _id, String contrasena, String nombre, String apellido_paterno, String apellido_materno, int semestre, String numero_control, String tipo_usuario, String especialidad, List<String> materias) {
        this._id = _id;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.apellido_paterno = apellido_paterno;
        this.apellido_materno = apellido_materno;
        this.semestre = semestre;
        this.numero_control = numero_control;
        this.tipo_usuario = tipo_usuario;
        this.especialidad = especialidad;
        this.materias = materias;
    }

    // Getters y Setters (Manteniendo tus nombres exactos)
    public int getId() { return _id; }
    public void setId(int _id) { this._id = _id; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidoPaterno() { return apellido_paterno; }
    public void setApellidoPaterno(String apellido_paterno) { this.apellido_paterno = apellido_paterno; }

    public String getApellidoMaterno() { return apellido_materno; }
    public void setApellidoMaterno(String apellido_materno) { this.apellido_materno = apellido_materno; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public String getNumeroControl() { return numero_control; }
    public void setNumeroControl(String numero_control) { this.numero_control = numero_control; }

    // 🔥 NUEVOS GETTERS Y SETTERS QUE ANDROID STUDIO NECESITABA ENCONTRAR:
    public String getTipoUsuario() { return tipo_usuario; }
    public void setTipoUsuario(String tipo_usuario) { this.tipo_usuario = tipo_usuario; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public List<String> getMaterias() { return materias; }
    public void setMaterias(List<String> materias) { this.materias = materias; }
}