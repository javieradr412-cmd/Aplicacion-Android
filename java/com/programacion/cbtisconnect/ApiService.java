package com.programacion.cbtisconnect;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Ruta de login directo por número de control
    @GET("alumnos/login/{numero_control}")
    Call<Alumno> loginDirecto(@Path("numero_control") String numeroControl);

    @GET("alumnos/semestre/{semestre}")
    Call<List<Alumno>> getAlumnosSemestre(@Path("semestre") int semestre);

    @GET("alumnos/control/{numero_control}")
    Call<Alumno> buscarAlumno(@Path("numero_control") String numeroControl);

    @DELETE("alumnos/{id_alumno}")
    Call<Void> eliminarAlumno(@Path("id_alumno") int idAlumno);

    @PUT("alumnos/{id_alumno}")
    Call<Void> actualizarAlumno(@Path("id_alumno") int idAlumno, @Body Alumno alumno);

    @GET("materias/{semestre}")
    Call<List<Materia>> getMateriasSemestre(@Path("semestre") int semestre);

    @GET("calificaciones/{id_alumno}/{id_materia}")
    Call<List<Calificacion>> getCalificacionMateria(
            @Path("id_alumno") int idAlumno,
            @Path("id_materia") int idMateria
    );

    @PUT("calificaciones/{id_alumno}/{id_materia}")
    Call<Void> guardarCalificacionMateria(
            @Path("id_alumno") int idAlumno,
            @Path("id_materia") int idMateria,
            @Body Calificacion calificacion
    );

    // Corregido: Se quitó la barra "/" del inicio para que Retrofit ensamble bien con la Base URL
    @POST("alumnos")
    Call<Void> registrarAlumno(@Body Alumno nuevoAlumno);
}