package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Activity.FullViewOrderHistory;
import com.sysnova.gentrypharmaapp.Model.ViewOrderHistoryModelView;
import com.sysnova.gentrypharmaapp.Model.ViewOrderLineModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowOrderLineHistory extends RecyclerView.Adapter<ShowOrderLineHistory.ViewHolder>{
    List<ViewOrderLineModelView> productListActivities;
    Context mContext;

    public ShowOrderLineHistory(ArrayList<ViewOrderLineModelView> productListActivities, Context mContext) {
        this.productListActivities = productListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_orderline_history_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.pro_namevw.setText(productListActivities.get(position).getProdName());
        holder.rate_vw.setText(productListActivities.get(position).getPrice());
        holder.qty_vw.setText(productListActivities.get(position).getQtyordered());
        holder.price_vw.setText(productListActivities.get(position).getTotaltk());

    }

    @Override
    public int getItemCount() {
        return productListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView pro_namevw,rate_vw, qty_vw, price_vw;
        Button doctststextvw;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.productListfororderRow);
            pro_namevw = itemView.findViewById(R.id.pro_name);
            rate_vw  = itemView.findViewById(R.id.rate_vw);
            qty_vw = itemView.findViewById(R.id.qty_vw);
            price_vw = itemView.findViewById(R.id.price_vw);
        }
    }
}
