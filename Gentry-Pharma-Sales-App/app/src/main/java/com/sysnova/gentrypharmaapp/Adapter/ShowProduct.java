package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Model.ViewProductListModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;
import java.util.List;

public class ShowProduct extends RecyclerView.Adapter<ShowProduct.ViewHolder>{
    List<ViewProductListModelView> productListActivities;
    Context mContext;

    public ShowProduct(ArrayList<ViewProductListModelView> productListActivities, Context mContext) {
        this.productListActivities = productListActivities;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_product_list_temp,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.productname.setText(productListActivities.get(position).getPro_name());
        holder.productval.setText(productListActivities.get(position).getPro_value());
        holder.packsize.setText(productListActivities.get(position).getSku());
        holder.price.setText(productListActivities.get(position).getPricestd());
        holder.tax.setText(productListActivities.get(position).getTax());
        holder.qtyonhand.setText(productListActivities.get(position).getQtyonhand());
    }

    @Override
    public int getItemCount() {
        return productListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView productname,productval, packsize, price, tax, qtyonhand;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.productListRow);
            productname = itemView.findViewById(R.id.product_name_txtvw);
            productval  = itemView.findViewById(R.id.product_code_textvw);
            packsize = itemView.findViewById(R.id.pack_size_textvw);
            price = itemView.findViewById(R.id.price_textvw);
            tax = itemView.findViewById(R.id.tax_textvw);
            qtyonhand = itemView.findViewById(R.id.qtyonhand_textvw);
        }
    }
}
