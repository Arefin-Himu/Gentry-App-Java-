package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Model.ViewDoctorListModel;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowDoctor extends RecyclerView.Adapter<ShowDoctor.ViewHolder>{
    List<ViewDoctorListModel> doctorListActivities;
    Context mContext;

    public ShowDoctor(ArrayList<ViewDoctorListModel> doctorListActivities, Context mContext) {
        this.doctorListActivities = doctorListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_doctor_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.doctorname.setText(doctorListActivities.get(position).getName());
        holder.doctordegree.setText(doctorListActivities.get(position).getDegreename());
        holder.desvw.setText(doctorListActivities.get(position).getDesignation());
        holder.spevw.setText(doctorListActivities.get(position).getSpeciality());
    }

    @Override
    public int getItemCount() {
        return doctorListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView doctorname,doctordegree, desvw, spevw;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.doctorListRow);
            doctorname = itemView.findViewById(R.id.doctor_name_txtvw);
            doctordegree  = itemView.findViewById(R.id.doctor_degree_textvw);
            desvw = itemView.findViewById(R.id.doctor_designation_textvw);
            spevw = itemView.findViewById(R.id.doctor_speciality_textvw);
        }
    }
}
