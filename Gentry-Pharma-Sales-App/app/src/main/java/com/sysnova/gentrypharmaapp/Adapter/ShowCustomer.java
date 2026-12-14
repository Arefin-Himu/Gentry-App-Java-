package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.sysnova.gentrypharmaapp.Model.ViewCustomerListModel;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowCustomer extends RecyclerView.Adapter<ShowCustomer.ViewHolder>{
    List<ViewCustomerListModel> customerListActivities;
    Context mContext;

    public ShowCustomer(ArrayList<ViewCustomerListModel> customerListActivities, Context mContext) {
        this.customerListActivities = customerListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_customer_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.customername.setText(customerListActivities.get(position).getCustomer());
        holder.customercode.setText(customerListActivities.get(position).getCode());
        holder.customerphone.setText(customerListActivities.get(position).getCustomer_phone());
        holder.customeraddress.setText(customerListActivities.get(position).getCustomer_address());
        holder.contatcperson.setText(customerListActivities.get(position).getContact_person());
        holder.due.setText(customerListActivities.get(position).getDue());
    }

    @Override
    public int getItemCount() {
        return customerListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView customername,customercode, customerphone, customeraddress, contatcperson, due;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.customerListRow);
            customername = itemView.findViewById(R.id.customer_name_txtvw);
            customercode  = itemView.findViewById(R.id.customer_code_textvw);
            customerphone = itemView.findViewById(R.id.customer_phone_textvw);
            customeraddress = itemView.findViewById(R.id.customer_address_textvw);
            contatcperson = itemView.findViewById(R.id.customer_contactperson_textvw);
            due = itemView.findViewById(R.id.customer_due_textvw);
        }
    }
}
