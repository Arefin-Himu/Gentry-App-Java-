package com.sysnova.gentrypharmaapp.Activity;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.WindowManager;

import com.sysnova.gentrypharmaapp.Adapter.ShowSalesOrderList;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewOrderListModelView;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;

public class SavedOrders extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    RecyclerView orderRecyclerView;
    ArrayList<ViewOrderListModelView> orderListModalArrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_orders);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        orderRecyclerView = findViewById(R.id.orderrecyclerview);

        loadorderList();
    }

    private void loadorderList(){
        if(!orderListModalArrayList.isEmpty()) {
            orderListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllSalesOrderHeader();

        if(data.moveToFirst()){
            do{
                String documentno = data.getString(1);
                String c_bpartner_id = data.getString(2);
                String customer_name = data.getString(3);
                String customer_code = data.getString(4);
                String customer_address = data.getString(5);
                String remarks = data.getString(6);
                String delivery_date = data.getString(7);

                System.out.println(c_bpartner_id+"======"+customer_name+"======"+delivery_date);

                ViewOrderListModelView orderListModel = new ViewOrderListModelView(documentno, c_bpartner_id,customer_name,customer_code,customer_address,remarks,delivery_date);
                orderListModalArrayList.add(orderListModel);
            }while(data.moveToNext());
        }
        System.out.println(orderListModalArrayList);
        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        orderRecyclerView.setLayoutManager(linearLayoutManager);
        ShowSalesOrderList adapter = new ShowSalesOrderList(orderListModalArrayList,SavedOrders.this);
        orderRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(SavedOrders.this, Home.class);
        startActivity(intent);
    }
}