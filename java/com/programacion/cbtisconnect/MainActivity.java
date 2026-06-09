package com.programacion.cbtisconnect;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputEditText;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etNumeroControl;
    private TextInputEditText etContrasena;
    private Button btnIngresar;
    private ProgressBar progressLogin;
    private TextView tvOlvideContrasena;

    // CREDENCIALES FIJAS DEL ADMINISTRADOR
    private final String ADMIN_CONTROL = "25314052260416";
    private final String ADMIN_PASS = "0102";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNumeroControl = findViewById(R.id.etNumeroControl);
        etContrasena = findViewById(R.id.etContrasena);
        btnIngresar = findViewById(R.id.btnIngresar);
        progressLogin = findViewById(R.id.progressLogin);
        tvOlvideContrasena = findViewById(R.id.tvOlvideContrasena);

        btnIngresar.setOnClickListener(v -> ejecutarLogin());

        tvOlvideContrasena.setOnClickListener(v ->
                Toast.makeText(this, "Por favor, acude a Control Escolar del plantel.", Toast.LENGTH_LONG).show());
    }

    private void ejecutarLogin() {
        String numControl = etNumeroControl.getText().toString().trim();
        String password = etContrasena.getText().toString().trim();

        if (numControl.isEmpty()) {
            etNumeroControl.setError("El número de control es requerido");
            etNumeroControl.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etContrasena.setError("La contraseña es requerida");
            etContrasena.requestFocus();
            return;
        }

        btnIngresar.setVisibility(View.GONE);
        progressLogin.setVisibility(View.VISIBLE);

        // LOGIN DIRECTO EN TIEMPO REAL
        RetrofitClient.getApiService().loginDirecto(numControl).enqueue(new Callback<Alumno>() {
            @Override
            public void onResponse(Call<Alumno> call, Response<Alumno> response) {
                progressLogin.setVisibility(View.GONE);
                btnIngresar.setVisibility(View.VISIBLE);

                if (response.isSuccessful() && response.body() != null) {
                    Alumno alumnoLogueado = response.body();

                    // Validar la contraseña que regresó MongoDB
                    if (alumnoLogueado.getContrasena().equals(password)) {

                        // MENU DE ADMINISTRADOR
                        if (numControl.equals(ADMIN_CONTROL) && password.equals(ADMIN_PASS)) {
                            Toast.makeText(MainActivity.this, "Sesión de Administrador Iniciada", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                            startActivity(intent);
                            finish();
                            return;
                        }

                        // MENU DE ALUMNO NORMAL
                        Toast.makeText(MainActivity.this, "¡Bienvenido, " + alumnoLogueado.getNombre() + "!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        intent.putExtra("SEMESTRE_ALUMNO", alumnoLogueado.getSemestre());
                        intent.putExtra("NOMBRE_ALUMNO", alumnoLogueado.getNombre() + " " + alumnoLogueado.getApellidoPaterno());
                        intent.putExtra("NUMERO_CONTROL_ALUMNO", alumnoLogueado.getNumeroControl());
                        intent.putExtra("ID_ALUMNO", alumnoLogueado.getId());
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(MainActivity.this, "Contraseña incorrecta", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "El número de control no existe", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Alumno> call, Throwable t) {
                progressLogin.setVisibility(View.GONE);
                btnIngresar.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "Error de red: No se pudo conectar con el servidor", Toast.LENGTH_LONG).show();
            }
        });
    }
}