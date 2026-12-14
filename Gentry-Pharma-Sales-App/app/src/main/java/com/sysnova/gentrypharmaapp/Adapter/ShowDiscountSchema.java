package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Model.ViewDiscountSchemaListModel;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowDiscountSchema extends RecyclerView.Adapter<ShowDiscountSchema.ViewHolder>{
    List<ViewDiscountSchemaListModel> discountListActivities;
    Context mContext;

    public ShowDiscountSchema(ArrayList<ViewDiscountSchemaListModel> discountListActivities, Context mContext) {
        this.discountListActivities = discountListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_discount_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.customername.setText(discountListActivities.get(position).getDiscountschema_type());
        holder.customercode.setText(discountListActivities.get(position).getDiscount_category());
        holder.customerphone.setText(discountListActivities.get(position).getValidfrom());
        holder.customeraddress.setText(discountListActivities.get(position).getValidto());
        holder.contatcperson.setText(discountListActivities.get(position).getDiscountschema_name());
    //    holder.due.setText(discountListActivities.get(position).getDue());
    }

    @Override
    public int getItemCount() {
        return discountListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView customername,customercode, customerphone, customeraddress, contatcperson, due;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.discountListRow);
            customername = itemView.findViewById(R.id.discount_name_txtvw);
            customercode  = itemView.findViewById(R.id.customer_code_textvw);
            customerphone = itemView.findViewById(R.id.customer_phone_textvw);
            customeraddress = itemView.findViewById(R.id.customer_address_textvw);
            contatcperson = itemView.findViewById(R.id.customer_name_textvw);
          //  due = itemView.findViewById(R.id.customer_due_textvw);
        }
    }
}
