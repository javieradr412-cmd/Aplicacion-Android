package com.programacion.cbtisconnect;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private EditText etBuscar;
    private TextView tvAlumno;
    private Button btnBuscarLupa, btnAgregar, btnEditar, btnEliminar;

    private Alumno alumnoActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Vincular vistas
        etBuscar = findViewById(R.id.etBuscar);
        tvAlumno = findViewById(R.id.tvAlumno);
        btnBuscarLupa = findViewById(R.id.btnBuscarLupa);
        btnAgregar = findViewById(R.id.btnAgregar);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        // CLIC EN EL NUEVO BOTÓN BUSCAR
        btnBuscarLupa.setOnClickListener(v -> ejecutarBusqueda());

        // ELIMINAR REAL EN MONGODB
        btnEliminar.setOnClickListener(v -> {
            if (alumnoActual != null) {
                RetrofitClient.getApiService().eliminarAlumno(alumnoActual.getId()).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this, "Alumno eliminado correctamente", Toast.LENGTH_SHORT).show();

                            // Limpiamos pantalla y volvemos a ocultar los botones de gestión
                            tvAlumno.setText("Alumno seleccionado");
                            etBuscar.setText("");
                            alumnoActual = null;
                            btnEditar.setVisibility(View.GONE);
                            btnEliminar.setVisibility(View.GONE);
                        } else {
                            Toast.makeText(AdminActivity.this, "Error al intentar eliminar", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(AdminActivity.this, "Error de conexión con el backend", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // Eventos pendientes para tus siguientes interfaces
        btnEditar.setOnClickListener(v -> {
            if (alumnoActual != null) {
                Intent intent = new Intent(AdminActivity.this, EditarCalificacionesActivity.class);
                intent.putExtra("ID_ALUMNO", alumnoActual.getId());
                intent.putExtra("NOMBRE_ALUMNO", alumnoActual.getNombre() + " " + alumnoActual.getApellidoPaterno());
                intent.putExtra("SEMESTRE_ALUMNO", alumnoActual.getSemestre());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Busca un alumno primero", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔥 ACCIÓN CORREGIDA: Abre la nueva pantalla que creamos
        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, AgregarAlumnoActivity.class);
            startActivity(intent);
        });
    }

    private void ejecutarBusqueda() {
        String control = etBuscar.getText().toString().trim();

        if (control.isEmpty()) {
            Toast.makeText(this, "Escribe un número de control", Toast.LENGTH_SHORT).show();
            // Si busca vacío, ocultamos los botones por seguridad
            btnEditar.setVisibility(View.GONE);
            btnEliminar.setVisibility(View.GONE);
            return;
        }

        RetrofitClient.getApiService().buscarAlumno(control).enqueue(new Callback<Alumno>() {
            @Override
            public void onResponse(Call<Alumno> call, Response<Alumno> response) {
                if (response.isSuccessful() && response.body() != null) {
                    alumnoActual = response.body();

                    // Mostramos la info del alumno
                    tvAlumno.setText(
                            "Nombre: " + alumnoActual.getNombre() + " " + alumnoActual.getApellidoPaterno() + "\n" +
                                    "Semestre: " + alumnoActual.getSemestre() + "°"
                    );

                    // 🔥 AQUÍ ESTÁ EL TRUCO: Si lo encuentra, hacemos aparecer los botones de abajo
                    btnEditar.setVisibility(View.VISIBLE);
                    btnEliminar.setVisibility(View.VISIBLE);

                } else {
                    tvAlumno.setText("Alumno no encontrado");
                    alumnoActual = null;

                    // Si no existe, nos aseguramos de mantener ocultos los botones
                    btnEditar.setVisibility(View.GONE);
                    btnEliminar.setVisibility(View.GONE);
                    Toast.makeText(AdminActivity.this, "No se encontró el registro", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Alumno> call, Throwable t) {
                tvAlumno.setText("Alumno seleccionado");
                alumnoActual = null;
                btnEditar.setVisibility(View.GONE);
                btnEliminar.setVisibility(View.GONE);
                Toast.makeText(AdminActivity.this, "Error de red al conectar con Flask", Toast.LENGTH_SHORT).show();
            }
        });
    }
}