package com.sysnova.gentrypharmaapp.Activity;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ShowProduct;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;

public class Products extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    String t_product_amt = "";
    TextView t_product;
    ArrayList<ViewProductListModelView> productListModalArrayList = new ArrayList<>();
    RecyclerView ProductRecyclerView;
    ArrayList<ViewProductListModelView> filteredlist = new ArrayList<>();
    SearchView searchview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        t_product = findViewById(R.id.total_products);
        ProductRecyclerView = findViewById(R.id.productrecyclerview);
        searchview = findViewById(R.id.product_searchbar);
        searchview.clearFocus();

        getTotalProductAmount();
        loadproductList();

        searchview.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                fileList(newText);
                return true;
            }
        });
    }

    private void fileList(String text) {
        filteredlist.clear();
        for (int i=0 ; i<productListModalArrayList.size();i++){
            if(productListModalArrayList.get(i).getPro_name().toLowerCase().contains(text.toLowerCase())){
                filteredlist.add(productListModalArrayList.get(i));
            }
        }

        if(filteredlist.isEmpty()){
            toastMessage("No data found");
        }else{
            initRecyclerView2();
        }

    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    public void getTotalProductAmount(){
        Cursor data = mDatabaseHelper.gettotalproduct();

        if (data.moveToNext()) {
            t_product_amt = data.getString(0);
        }
        t_product.setText("Total Products : "+t_product_amt);
    }

    private void loadproductList(){
        if(!productListModalArrayList.isEmpty()) {
            productListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllproducts();

        if(data.moveToFirst()){
            do{
                String pro_val_name = data.getString(1);//pro_name+pro_val
                String m_product_id = data.getString(2);//m_product_id
                String pro_value = data.getString(3);//pro_code
                String pro_name = data.getString(4);//pro_name
                String pricestd = data.getString(5);//
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                String qtyonhand = data.getString(12);

                System.out.println(pro_value+"======"+pro_name+"======"+pricestd);

                if(pro_value.equals("1")){
                    continue;
                }

                ViewProductListModelView productListModel = new ViewProductListModelView(m_product_id, pro_value,pro_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax, qtyonhand);
                productListModalArrayList.add(productListModel);
            }while(data.moveToNext());
        }
        System.out.println(productListModalArrayList);
        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        ProductRecyclerView.setLayoutManager(linearLayoutManager);
        ShowProduct adapter = new ShowProduct(productListModalArrayList,Products.this);
        ProductRecyclerView.setAdapter(adapter);
    }
    public void initRecyclerView2() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        ProductRecyclerView.setLayoutManager(linearLayoutManager);
        ShowProduct adapter = new ShowProduct(filteredlist,Products.this);
        ProductRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(Products.this, Home.class);
        startActivity(intent);
    }
}