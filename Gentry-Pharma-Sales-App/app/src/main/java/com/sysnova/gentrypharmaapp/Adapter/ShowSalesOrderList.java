package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Activity.FullViewOrder;
import com.sysnova.gentrypharmaapp.Model.ViewOrderListModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowSalesOrderList extends RecyclerView.Adapter<ShowSalesOrderList.ViewHolder>{
    List<ViewOrderListModelView> orderListActivities;
    Context mContext;

    public ShowSalesOrderList(ArrayList<ViewOrderListModelView> orderListActivities, Context mContext) {
        this.orderListActivities = orderListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_sales_order_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.customername.setText(orderListActivities.get(position).getCustomer_name());
        holder.customercode.setText(orderListActivities.get(position).getCustomer_code());
        holder.delivery_date.setText(orderListActivities.get(position).getDelivery_date());
        holder.remarks.setText(orderListActivities.get(position).getRemarks());
        holder.view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, FullViewOrder.class);
                intent.putExtra("c_bpartner_id",orderListActivities.get(position).getC_bpartner_id());
                intent.putExtra("documentno",orderListActivities.get(position).getDocumentno());
                mContext.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView customername,customercode, delivery_date, remarks, view;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.orderListRow);
            customername = itemView.findViewById(R.id.custnmvw);
            customercode  = itemView.findViewById(R.id.customercodevw);
            delivery_date = itemView.findViewById(R.id.datevw);
            remarks = itemView.findViewById(R.id.remarksvw);
            view = itemView.findViewById(R.id.view_btn);
        }
    }
}
