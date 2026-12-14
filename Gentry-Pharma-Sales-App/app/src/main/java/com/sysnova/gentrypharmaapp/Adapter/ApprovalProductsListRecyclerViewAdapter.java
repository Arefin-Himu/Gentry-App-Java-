package com.sysnova.gentrypharmaapp.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.sysnova.gentrypharmaapp.Model.ApprovalProductDetailsModal;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;
import com.sysnova.gentrypharmaapp.R;

import java.text.DecimalFormat;
import java.util.List;

public class ApprovalProductsListRecyclerViewAdapter extends RecyclerView.Adapter<ApprovalProductsListRecyclerViewAdapter.ViewHolder> {
    List<ApprovalProductDetailsModal> approvalProductDetailsModals;
    Context mContext;
    private static final DecimalFormat decfor = new DecimalFormat("0.00");
    private static final DecimalFormat decfor1 = new DecimalFormat("0");

    public ApprovalProductsListRecyclerViewAdapter(List<ApprovalProductDetailsModal> approvalProductDetailsModals, Context mContext) {
        this.approvalProductDetailsModals = approvalProductDetailsModals;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_product_appoval_list,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if(!approvalProductDetailsModals.get(position).getProductName().equals("null")){
            holder.bonusTextView.setText(String.valueOf(decfor1.format(Double.parseDouble(approvalProductDetailsModals.get(position).getBonus_qty()))));
            holder.productTextView.setText(approvalProductDetailsModals.get(position).getProductName());
            holder.totaltpvatTextView.setText(String.valueOf(decfor.format(approvalProductDetailsModals.get(position).getTtpvat())));
            holder.bagTextView.setText(String.valueOf(decfor1.format(Double.parseDouble(approvalProductDetailsModals.get(position).getBagQty()))));
            holder.rateTextView.setText(String.valueOf(decfor.format(Double.parseDouble(approvalProductDetailsModals.get(position).getRate()))));
            holder.takaTextView.setText(String.valueOf(decfor.format(Double.parseDouble(approvalProductDetailsModals.get(position).getTotalTaka()))));
//            Intent intent = new Intent("custom-message");
//
//            intent.putExtra("TOTAL",getTotal(approvalProductDetailsModals));
        }
    }

    public double getTotal(List<ApprovalProductDetailsModal> list){
        double total=0.0;
        for(int i=0;i<list.size();i++){
            if(Double.parseDouble(list.get(i).getBagQty()) > Double.parseDouble("0")){
                String qty = list.get(i).getBagQty();
                total=total+list.get(i).getTtpvat();
            }
        }
        return total;
    }

    @Override
    public int getItemCount() {
        return approvalProductDetailsModals.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView bonusTextView,productTextView,bagTextView,rateTextView,takaTextView,totaltpvatTextView;

        public ViewHolder(View itemView){
            super(itemView);
            bonusTextView  = itemView.findViewById(R.id.bonus_id);
            productTextView = itemView.findViewById(R.id.product_name_id);
            totaltpvatTextView = itemView.findViewById(R.id.totaltpvat);
            bagTextView = itemView.findViewById(R.id.qty_bag_id);
            rateTextView = itemView.findViewById(R.id.rate_id);
            takaTextView = itemView.findViewById(R.id.total_taka_id);
        }
    }
}
