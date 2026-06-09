package com.programacion.cbtisconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.widget.ProgressBar;

public class MateriaAdapter extends RecyclerView.Adapter<MateriaAdapter.MateriaViewHolder> {

    private List<Materia> listaMaterias;
    private int idAlumno;

    public MateriaAdapter(List<Materia> listaMaterias, int idAlumno) {
        this.listaMaterias = listaMaterias;
        this.idAlumno = idAlumno;
    }

    @NonNull
    @Override
    public MateriaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_materia, parent, false);
        return new MateriaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MateriaViewHolder holder, int position) {
        Materia materia = listaMaterias.get(position);

        holder.tvNombreMateria.setText(materia.getNombre());
        holder.tvNombreMaestro.setText(materia.getMaestro());

        // Valores iniciales
        holder.tvP1.setText("P1: --");
        holder.tvP2.setText("P2: --");
        holder.tvP3.setText("P3: --");
        holder.tvPromedio.setText("--");



        if (idAlumno > 0) {
            RetrofitClient.getApiService().getCalificacionMateria(idAlumno, materia.getMateriaId()).enqueue(new Callback<List<Calificacion>>() {
                @Override
                public void onResponse(Call<List<Calificacion>> call, Response<List<Calificacion>> response) {
                    if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                        Calificacion cal = response.body().get(0);

                        double p1 = cal.getParcial1() / 10.0;
                        double p2 = cal.getParcial2() / 10.0;
                        double p3 = cal.getParcial3() / 10.0;

                        holder.tvP1.setText(String.format(Locale.getDefault(), "P1: %.1f", p1));
                        holder.tvP2.setText(String.format(Locale.getDefault(), "P2: %.1f", p2));
                        holder.tvP3.setText(String.format(Locale.getDefault(), "P3: %.1f", p3));

                        double promedio = (p1 + p2 + p3) / 3.0;
                        holder.tvPromedio.setText(String.format(Locale.getDefault(), "%.1f", promedio));

                        // ... dentro de onBindViewHolder, donde ya tienes el promedio ...

// 1. Calculamos el progreso (promedio de 0 a 10 convertido a escala de 0 a 100)
                        // Dentro de tu onResponse, donde ya tienes el promedio:
                        int progress = (int) (promedio * 10);
                        holder.progressBar.setProgress(progress);

// Cambiamos el color de forma directa y compatible
                        android.graphics.drawable.Drawable progressDrawable = holder.progressBar.getProgressDrawable();
                        if (progressDrawable != null) {
                            if (promedio < 6.0) {
                                progressDrawable.setColorFilter(android.graphics.Color.RED, android.graphics.PorterDuff.Mode.SRC_IN);
                            } else {
                                progressDrawable.setColorFilter(android.graphics.Color.parseColor("#00C4FF"), android.graphics.PorterDuff.Mode.SRC_IN);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<Calificacion>> call, Throwable t) {
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return listaMaterias.size();
    }

    public static class MateriaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreMateria, tvNombreMaestro, tvP1, tvP2, tvP3, tvPromedio;
        ProgressBar progressBar;

        public MateriaViewHolder(@NonNull View itemView) {
            super(itemView);
            // Estos IDs ahora coinciden exactamente con tu item_materia.xml
            tvNombreMateria = itemView.findViewById(R.id.tvNombreMateria);
            tvNombreMaestro = itemView.findViewById(R.id.tvNombreMaestro);
            tvP1 = itemView.findViewById(R.id.tvParcial1);
            tvP2 = itemView.findViewById(R.id.tvParcial2);
            tvP3 = itemView.findViewById(R.id.tvParcial3);
            tvPromedio = itemView.findViewById(R.id.tvPromedioMateria);
            progressBar = itemView.findViewById(R.id.progressBarMateria);
        }
    }
}