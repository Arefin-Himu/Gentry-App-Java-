package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;
import com.sysnova.gentrypharmaapp.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ShowProductOrderAdapter extends RecyclerView.Adapter<ShowProductOrderAdapter.ViewHolder>{
    List<ViewProductListModel> productListActivities;
    Context mContext;
    boolean result = false;
    DatabaseHelper mdatabashelper;

    public ShowProductOrderAdapter(ArrayList<ViewProductListModel> productListActivities, Context mContext) {
        this.productListActivities = productListActivities;
        this.mContext = mContext;
        mdatabashelper = new DatabaseHelper(mContext);
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_product_order_report,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        ViewProductListModel model = productListActivities.get(position);

        final DecimalFormat decfor = new DecimalFormat("0.00");

        holder.productname.setText(model.getPro_name());
        holder.price.setText(model.getPricestd());
        holder.qty.setText(model.getQty().toString());

        Double fml = model.getQty()*Double.parseDouble(productListActivities.get(position).getPricestd());
        Double tvat = (fml * productListActivities.get(position).getVat())/100;

        holder.amount.setText(decfor.format(fml));

        Double ttpvat = fml+tvat;
        holder.ttpvat.setText(decfor.format(ttpvat));
        holder.bonusqty.setText(productListActivities.get(position).getBonus());
     //   holder.flat_discount.setText(productListActivities.get(position).getFlat_discount());
    }



    @Override
    public int getItemCount() {
        return productListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView productname, price, amount, ttpvat, qty, bonusqty, flat_discount;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.productListorderRow);
            productname = itemView.findViewById(R.id.product_name);
            qty  = itemView.findViewById(R.id.qty_text);
            price = itemView.findViewById(R.id.unit_price);
            amount = itemView.findViewById(R.id.amount_text);
            ttpvat = itemView.findViewById(R.id.ttpvat_text);
            bonusqty = itemView.findViewById(R.id.bonusqty);
          //  flat_discount = itemView.findViewById(R.id.flat_discount);
        }
    }
}
