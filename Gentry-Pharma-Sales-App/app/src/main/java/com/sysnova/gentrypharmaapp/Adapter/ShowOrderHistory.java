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
import com.sysnova.gentrypharmaapp.Model.ViewProductListModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowOrderHistory extends RecyclerView.Adapter<ShowOrderHistory.ViewHolder>{
    List<ViewOrderHistoryModelView> productListActivities;
    Context mContext;

    public ShowOrderHistory(ArrayList<ViewOrderHistoryModelView> productListActivities, Context mContext) {
        this.productListActivities = productListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_order_history_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.documentnotxtvw.setText(productListActivities.get(position).getOrderno());
        holder.bpnametextvw.setText(productListActivities.get(position).getBpname());
        holder.locationtextvw.setText(productListActivities.get(position).getCustomer_address());
        holder.grandtotaltextvw.setText(productListActivities.get(position).getGrandtotal() +" BDT");
        holder.datetextvw.setText(productListActivities.get(position).getDateordered());
        holder.doctststextvw.setText(productListActivities.get(position).getDocstatus());
        if(productListActivities.get(position).getDocstatus().equals("Completed")){
            holder.doctststextvw.setBackgroundTintList(ContextCompat.getColorStateList(mContext, R.color.darkgreen));
        }else if(productListActivities.get(position).getDocstatus().equals("Canceled")){
            holder.doctststextvw.setBackgroundTintList(ContextCompat.getColorStateList(mContext, R.color.red));
        }
        holder.tableRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent activityintent = new Intent(mContext, FullViewOrderHistory.class);
                activityintent.putExtra("DocumentNo",productListActivities.get(position).getOrderno());
                activityintent.putExtra("Grandtotal",productListActivities.get(position).getGrandtotal());
                activityintent.putExtra("Docstatus",productListActivities.get(position).getDocstatus());
                mContext.startActivity(activityintent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return productListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView documentnotxtvw,bpnametextvw, locationtextvw, datetextvw, grandtotaltextvw;
        Button doctststextvw;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.productListRow);
            documentnotxtvw = itemView.findViewById(R.id.documentno_txtvw);
            bpnametextvw  = itemView.findViewById(R.id.bpname_textvw);
            locationtextvw = itemView.findViewById(R.id.location_textvw);
            grandtotaltextvw = itemView.findViewById(R.id.grandtotal_textvw);
            datetextvw = itemView.findViewById(R.id.date_textvw);
            doctststextvw = itemView.findViewById(R.id.doctsts_textvw);
        }
    }
}
