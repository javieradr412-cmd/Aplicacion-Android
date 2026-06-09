package com.programacion.cbtisconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditarCalificacionesActivity extends AppCompatActivity {

    private TextView tvNombreAlumnoEditar;
    private RecyclerView rvEditarCalificaciones;
    private Button btnGuardarCambios;

    private CalificacionEditarAdapter adapter;
    private List<Materia> listaMaterias = new ArrayList<>();
    private List<Calificacion> listaCalificaciones = new ArrayList<>();

    private int idAlumno, semestreAlumno;
    private int peticionesPendientes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_calificaciones);

        tvNombreAlumnoEditar = findViewById(R.id.tvNombreAlumnoEditar);
        rvEditarCalificaciones = findViewById(R.id.rvEditarCalificaciones);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);

        idAlumno = getIntent().getIntExtra("ID_ALUMNO", 0);
        semestreAlumno = getIntent().getIntExtra("SEMESTRE_ALUMNO", 6);
        String nombre = getIntent().getStringExtra("NOMBRE_ALUMNO");

        tvNombreAlumnoEditar.setText("Alumno: " + nombre);

        rvEditarCalificaciones.setLayoutManager(new LinearLayoutManager(this));

        // Pasamos las listas al adaptador
        adapter = new CalificacionEditarAdapter(listaMaterias, listaCalificaciones);
        rvEditarCalificaciones.setAdapter(adapter);

        cargarMateriasYCalificaciones();

        btnGuardarCambios.setOnClickListener(v -> guardarTodoEnServidor());
    }

    private void cargarMateriasYCalificaciones() {
        RetrofitClient.getApiService().getMateriasSemestre(semestreAlumno).enqueue(new Callback<List<Materia>>() {
            @Override
            public void onResponse(Call<List<Materia>> call, Response<List<Materia>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaMaterias.clear();
                    listaMaterias.addAll(response.body());

                    // Inicializamos la lista de calificaciones vacía en memoria con el tamaño correcto
                    listaCalificaciones.clear();
                    for (Materia m : listaMaterias) {
                        listaCalificaciones.add(new Calificacion(idAlumno, m.getMateriaId(), 0.0, 0.0, 0.0));
                    }
                    adapter.notifyDataSetChanged();

                    // Descargamos de uno por uno los registros reales de MongoDB
                    for (int i = 0; i < listaMaterias.size(); i++) {
                        descargarCalificacionMateria(listaMaterias.get(i).getMateriaId(), i);
                    }
                }
            }
            @Override public void onFailure(Call<List<Materia>> call, Throwable t) {
                Toast.makeText(EditarCalificacionesActivity.this, "Error al cargar materias", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void descargarCalificacionMateria(int idMateria, final int index) {
        RetrofitClient.getApiService().getCalificacionMateria(idAlumno, idMateria).enqueue(new Callback<List<Calificacion>>() {
            @Override
            public void onResponse(Call<List<Calificacion>> call, Response<List<Calificacion>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    // Reemplazamos el objeto vacío por el que viene con datos reales de Compass
                    listaCalificaciones.set(index, response.body().get(0));
                    adapter.notifyItemChanged(index);
                }
            }
            @Override public void onFailure(Call<List<Calificacion>> call, Throwable t) {}
        });
    }

    private void guardarTodoEnServidor() {
        if (listaMaterias.isEmpty()) return;

        peticionesPendientes = listaMaterias.size();

        for (int i = 0; i < listaMaterias.size(); i++) {
            Materia m = listaMaterias.get(i);
            Calificacion cal = listaCalificaciones.get(i);

            cal.setIdAlumno(idAlumno);
            cal.setIdMateria(m.getMateriaId());

            RetrofitClient.getApiService().guardarCalificacionMateria(idAlumno, m.getMateriaId(), cal)
                    .enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            decrementarPeticiones();
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            decrementarPeticiones();
                        }
                    });
        }
    }

    private void decrementarPeticiones() {
        peticionesPendientes--;
        if (peticionesPendientes == 0) {
            Toast.makeText(this, "Calificaciones guardadas en MongoDB", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}