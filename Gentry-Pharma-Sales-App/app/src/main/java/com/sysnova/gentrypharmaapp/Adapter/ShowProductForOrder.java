package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;
import com.sysnova.gentrypharmaapp.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ShowProductForOrder extends RecyclerView.Adapter<ShowProductForOrder.ViewHolder>{
    List<ViewProductListModel> productListActivities;
    Context mContext;
    boolean result = false;
    DatabaseHelper mdatabashelper;

    public ShowProductForOrder(ArrayList<ViewProductListModel> productListActivities, Context mContext) {
        this.productListActivities = productListActivities;
        this.mContext = mContext;
        mdatabashelper = new DatabaseHelper(mContext);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.show_product_list_for_order_temp,parent,false);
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

        Double ttpvat = fml+tvat-Double.valueOf(productListActivities.get(holder.getAbsoluteAdapterPosition()).getFlat_discount());
        holder.ttpvat.setText(decfor.format(ttpvat));
        holder.bonusqty.setText(productListActivities.get(position).getBonus());
    //    holder.flat_discount.setText(productListActivities.get(position).getFlat_discount());
//        holder.qty.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void afterTextChanged(Editable s) {}
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                Double qty = 0.0;
//                if(holder.qty.getText().toString().equals("") || holder.qty.getText().toString().equals(null)){
//                    System.out.println("please insert a value");
//                }else {
//                    qty = Double.valueOf(holder.qty.getText().toString());
//                    Double amt = qty * Double.parseDouble(productListActivities.get(holder.getAbsoluteAdapterPosition()).getPricestd());
//
//                    Double ttpvat = (amt * productListActivities.get(holder.getAbsoluteAdapterPosition()).getVat())/100;
//
//                    Double qtyttpvat = amt + ttpvat-Double.valueOf(productListActivities.get(holder.getAbsoluteAdapterPosition()).getFlat_discount());
//                    result = mdatabashelper.updateqtyamount(productListActivities.get(holder.getAbsoluteAdapterPosition()).getM_product_id(), qty, amt, qty*Double.parseDouble(productListActivities.get(holder.getAbsoluteAdapterPosition()).getPricestd()), qtyttpvat);
//                    holder.amount.setText(decfor.format(amt));
//                    holder.ttpvat.setText(decfor.format(qtyttpvat));
//
//                    loadArrayList();
//
//                    Intent intent = new Intent("custom-message");
//
//                    intent.putExtra("TOTAL",getTotal(productListActivities));
//                    intent.putExtra("TOTALQTY",getTotaQty(productListActivities));
//
//                    LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
//                }
//            }
//        });
        holder.deletepro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mdatabashelper.deleteOneProductFromNewProduct(model.getM_product_id(), model.getDocumentno());
                int newPosition = holder.getAbsoluteAdapterPosition();
                productListActivities.remove(newPosition);
                notifyItemRemoved(newPosition);
                notifyItemRangeChanged(newPosition, productListActivities.size());

                Intent intent = new Intent("custom-message");

                intent.putExtra("TOTAL",getTotal(productListActivities));
                intent.putExtra("TOTALQTY",getTotaQty(productListActivities));

                LocalBroadcastManager.getInstance(mContext).sendBroadcast(intent);
            }
        });
    }

    public void loadArrayList(){
        productListActivities.clear();
        Cursor data = mdatabashelper.getAllNewProducts("", "");
        if(data.moveToFirst()){
            do{
                String m_product_id = data.getString(2);
                String pro_value = data.getString(3);
                String pro_name = data.getString(4);
                String pricestd = data.getString(5);
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                String customer_id = data.getString(10);
                Double qty = data.getDouble(11);
                Double amount = data.getDouble(12);
                Double vat = data.getDouble(13);
                Double totalprice = data.getDouble(14);
                Double totalpricevat = data.getDouble(15);
                String bonus = data.getString(16);
                String flat_discount = data.getString(18);

                ViewProductListModel orderListModal = new ViewProductListModel(m_product_id, pro_value,pro_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax,customer_id, qty, amount, vat, totalprice, totalpricevat, bonus,flat_discount,"");
                productListActivities.add(orderListModal);
            }while(data.moveToNext());
        }
    }

    public double getTotal(List<ViewProductListModel> list){
        double total=0.0;
        for(int i=0;i<list.size();i++){
            total=total+list.get(i).getTotalprice();
        }
        return total;
    }

    public double getTotaQty(List<ViewProductListModel> list){
        double total=0;
        for(int i=0;i<list.size();i++){
            total=total+list.get(i).getTotalpricevat();
        }
        return total;
    }

    @Override
    public int getItemCount() {
        return productListActivities.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        TextView productname, price, amount, ttpvat, bonusqty, qty;// flat_discount,
        ImageView deletepro;
        LinearLayout tableRow;

        public ViewHolder(View itemView){
            super(itemView);
            tableRow         = itemView.findViewById(R.id.productListfororderRow);
            productname = itemView.findViewById(R.id.product_name);
            qty  = itemView.findViewById(R.id.qty_text);
            price = itemView.findViewById(R.id.unit_price);
            amount = itemView.findViewById(R.id.amount_text);
            deletepro = itemView.findViewById(R.id.product_delete_img);
            ttpvat = itemView.findViewById(R.id.ttpvat_text);
            bonusqty = itemView.findViewById(R.id.bonus_text);
       //     flat_discount = itemView.findViewById(R.id.flat_discount);
        }
    }
}
