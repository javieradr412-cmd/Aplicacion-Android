package com.programacion.cbtisconnect;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CalificacionEditarAdapter extends RecyclerView.Adapter<CalificacionEditarAdapter.ViewHolder> {

    private List<Materia> materias;
    private List<Calificacion> calificaciones;

    public CalificacionEditarAdapter(List<Materia> materias, List<Calificacion> calificaciones) {
        this.materias = materias;
        this.calificaciones = calificaciones;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_editar_calificacion, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Materia materia = materias.get(position);
        holder.tvMateriaNombre.setText(materia.getNombre());

        final Calificacion calFinal = calificaciones.get(position);

        // Remover escuchadores viejos antes de setear texto para evitar bucles infinitos
        if (holder.t1 != null) holder.etP1.removeTextChangedListener(holder.t1);
        if (holder.t2 != null) holder.etP2.removeTextChangedListener(holder.t2);
        if (holder.t3 != null) holder.etP3.removeTextChangedListener(holder.t3);

        // Colocar el valor si es mayor a 0, si no se deja vacío con la pista P1, P2, P3
        holder.etP1.setText(calFinal.getParcial1() > 0 ? String.valueOf(calFinal.getParcial1()) : "");
        holder.etP2.setText(calFinal.getParcial2() > 0 ? String.valueOf(calFinal.getParcial2()) : "");
        holder.etP3.setText(calFinal.getParcial3() > 0 ? String.valueOf(calFinal.getParcial3()) : "");

        // Escuchador Parcial 1
        holder.t1 = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (holder.etP1.hasFocus()) {
                    try {
                        calFinal.setParcial1(s.length() > 0 ? Double.parseDouble(s.toString()) : 0.0);
                    } catch (Exception e) { calFinal.setParcial1(0.0); }
                }
            }
        };

        // Escuchador Parcial 2
        holder.t2 = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (holder.etP2.hasFocus()) {
                    try {
                        calFinal.setParcial2(s.length() > 0 ? Double.parseDouble(s.toString()) : 0.0);
                    } catch (Exception e) { calFinal.setParcial2(0.0); }
                }
            }
        };

        // Escuchador Parcial 3
        holder.t3 = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (holder.etP3.hasFocus()) {
                    try {
                        calFinal.setParcial3(s.length() > 0 ? Double.parseDouble(s.toString()) : 0.0);
                    } catch (Exception e) { calFinal.setParcial3(0.0); }
                }
            }
        };

        holder.etP1.addTextChangedListener(holder.t1);
        holder.etP2.addTextChangedListener(holder.t2);
        holder.etP3.addTextChangedListener(holder.t3);
    }

    @Override
    public int getItemCount() {
        return materias.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMateriaNombre;
        EditText etP1, etP2, etP3;
        TextWatcher t1, t2, t3;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMateriaNombre = itemView.findViewById(R.id.tvMateriaNombre);
            etP1 = itemView.findViewById(R.id.etP1);
            etP2 = itemView.findViewById(R.id.etP2);
            etP3 = itemView.findViewById(R.id.etP3);
        }
    }
}