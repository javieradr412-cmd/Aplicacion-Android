package com.programacion.cbtisconnect;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AgregarAlumnoActivity extends AppCompatActivity {

    private EditText etIdAlumno, etNumControl, etContrasena, etNombre, etApellidoP, etApellidoM, etSemestre, etEspecialidad;
    private Button btnRegistrarAlumno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_alumno);

        // Vinculación de elementos visuales
        etIdAlumno = findViewById(R.id.etIdAlumno);
        etNumControl = findViewById(R.id.etNumControl);
        etContrasena = findViewById(R.id.etContrasena);
        etNombre = findViewById(R.id.etNombre);
        etApellidoP = findViewById(R.id.etApellidoP);
        etApellidoM = findViewById(R.id.etApellidoM);
        etSemestre = findViewById(R.id.etSemestre);
        etEspecialidad = findViewById(R.id.etEspecialidad);
        btnRegistrarAlumno = findViewById(R.id.btnRegistrarAlumno);

        btnRegistrarAlumno.setOnClickListener(v -> procesarRegistro());
    }

    private void procesarRegistro() {
        // Validar que ningún campo se vaya en blanco
        if (etIdAlumno.getText().toString().trim().isEmpty() ||
                etNumControl.getText().toString().trim().isEmpty() ||
                etContrasena.getText().toString().trim().isEmpty() ||
                etNombre.getText().toString().trim().isEmpty() ||
                etApellidoP.getText().toString().trim().isEmpty() ||
                etApellidoM.getText().toString().trim().isEmpty() ||
                etSemestre.getText().toString().trim().isEmpty() ||
                etEspecialidad.getText().toString().trim().isEmpty()) {

            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Obtener valores de los inputs
        int id = Integer.parseInt(etIdAlumno.getText().toString().trim());
        String contrasena = etContrasena.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String apellidoP = etApellidoP.getText().toString().trim();
        String apellidoM = etApellidoM.getText().toString().trim();
        int semestre = Integer.parseInt(etSemestre.getText().toString().trim());
        String numControl = etNumControl.getText().toString().trim();
        String especialidad = etEspecialidad.getText().toString().trim();

        // Creamos el objeto con la estructura exacta que pide tu MongoDB Compass
        // Pasamos un ArrayList vacío en "materias" tal cual está en tu imagen de Compass
        Alumno nuevoAlumno = new Alumno();
        nuevoAlumno.setId(id); // Mapea a _id
        nuevoAlumno.setContrasena(contrasena);
        nuevoAlumno.setNombre(nombre);
        nuevoAlumno.setApellidoPaterno(apellidoP);
        nuevoAlumno.setApellidoMaterno(apellidoM);
        nuevoAlumno.setSemestre(semestre);
        nuevoAlumno.setNumeroControl(numControl);
        nuevoAlumno.setTipoUsuario("Alumnos/Administrador"); // Valor por defecto de tu foto
        nuevoAlumno.setEspecialidad(especialidad);
        nuevoAlumno.setMaterias(new ArrayList<>());

        // Enviar petición POST al backend mediante Retrofit
        RetrofitClient.getApiService().registrarAlumno(nuevoAlumno).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AgregarAlumnoActivity.this, "¡Alumno guardado en MongoDB!", Toast.LENGTH_LONG).show();
                    finish(); // Regresa a la pantalla de búsqueda
                } else {
                    Toast.makeText(AgregarAlumnoActivity.this, "Error: El ID o número de control ya existen", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(AgregarAlumnoActivity.this, "Error de red al conectar con el servidor", Toast.LENGTH_SHORT).show();
            }
        });
    }
}