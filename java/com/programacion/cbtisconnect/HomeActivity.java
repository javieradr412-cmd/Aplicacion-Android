package com.programacion.cbtisconnect;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    // 1. Componentes de la interfaz originales
    private TextView tvAvatarIniciales;
    private TextView tvNombreAlumno;
    private TextView tvNumeroControlHome;
    private TextView tvSemestreBadge;
    private RecyclerView rvMaterias;

    // Componentes para controlar la lista dinámica
    private MateriaAdapter materiaAdapter;
    private List<Materia> listaDeMateriasReal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 2. Vinculamos las variables con los IDs del XML
        tvAvatarIniciales = findViewById(R.id.tvAvatarIniciales);
        tvNombreAlumno = findViewById(R.id.tvNombreAlumno);
        tvNumeroControlHome = findViewById(R.id.tvNumeroControlHome);
        tvSemestreBadge = findViewById(R.id.tvSemestreBadge);
        rvMaterias = findViewById(R.id.rvMaterias);

        // 3. Configuramos el RecyclerView en modo lista vertical
        rvMaterias.setLayoutManager(new LinearLayoutManager(this));

        // 🌟 4. RECIBIMOS PRIMERO LOS DATOS DEL INTENT (Añadiendo el ID_ALUMNO)
        int idAlumno = getIntent().getIntExtra("ID_ALUMNO", 0);
        int semestreAlumno = getIntent().getIntExtra("SEMESTRE_ALUMNO", 6);
        String nombreAlumno = getIntent().getStringExtra("NOMBRE_ALUMNO");
        String numeroControl = getIntent().getStringExtra("NUMERO_CONTROL_ALUMNO");

        // 🌟 5. INICIALIZAMOS LA LISTA Y PASAMOS EL ID_ALUMNO AL ADAPTADOR
        listaDeMateriasReal = new ArrayList<>();
        materiaAdapter = new MateriaAdapter(listaDeMateriasReal, idAlumno);
        rvMaterias.setAdapter(materiaAdapter);

        // 6. Inyectamos los datos del alumno logueado en la interfaz de forma dinámica
        if (nombreAlumno != null) {
            tvNombreAlumno.setText(nombreAlumno);
            tvAvatarIniciales.setText(generarIniciales(nombreAlumno));
        }
        if (numeroControl != null) {
            tvNumeroControlHome.setText("No. Control: " + numeroControl);
        }
        tvSemestreBadge.setText(semestreAlumno + "° Semestre");

        // 7. Jalamos las materias reales desde Flask / MongoDB
        obtenerMateriasServidor(semestreAlumno);
    }

    // Método auxiliar para calcular las iniciales automáticamente basándose en el nombre
    private String generarIniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) return "UN";
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length >= 2) {
            return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
        }
        return partes[0].substring(0, 1).toUpperCase();
    }

    // Conexión asíncrona a tu API de Flask
    private void obtenerMateriasServidor(int semestre) {
        RetrofitClient.getApiService().getMateriasSemestre(semestre).enqueue(new Callback<List<Materia>>() {
            @Override
            public void onResponse(Call<List<Materia>> call, Response<List<Materia>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Limpiamos los datos provisionales y cargamos los de la base de datos
                    listaDeMateriasReal.clear();
                    listaDeMateriasReal.addAll(response.body());

                    // Le avisamos al adaptador que redibuje el RecyclerView con las materias de Mongo
                    materiaAdapter.notifyDataSetChanged();

                    if (listaDeMateriasReal.isEmpty()) {
                        Toast.makeText(HomeActivity.this, "No hay materias asignadas a este semestre", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(HomeActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Materia>> call, Throwable t) {
                // Si la API está apagada o la IP falló, avisará aquí sin colapsar la app
                Toast.makeText(HomeActivity.this, "Error de Red: No se pudieron sincronizar las materias", Toast.LENGTH_LONG).show();
            }
        });
    }
}