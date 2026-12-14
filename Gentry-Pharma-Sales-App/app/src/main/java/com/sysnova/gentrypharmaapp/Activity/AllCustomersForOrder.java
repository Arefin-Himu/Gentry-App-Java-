package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.c_bpartner_id;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ShowCustomerForOrder;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewCustomerListModel;
import com.sysnova.gentrypharmaapp.R;

import java.util.ArrayList;

public class AllCustomersForOrder extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    String t_customer_amt = "";
    TextView t_cust;
    ArrayList<ViewCustomerListModel> customerListModalArrayList = new ArrayList<>();
    RecyclerView Customerrecyclerview;
    EditText searchcustomeredit;
    ArrayList<ViewCustomerListModel> filteredlist = new ArrayList<>();
    SearchView searchview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_customers_for_order);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        t_cust = findViewById(R.id.total_customvw);
        Customerrecyclerview = findViewById(R.id.customerlistrecyclerview);
     //   searchcustomeredit = findViewById(R.id.search_customer_editText);

        searchview = findViewById(R.id.customer_searchbar);
        searchview.clearFocus();

        getTotalCustomerAmount();
        loadCustomerList();
       // searchCustomer();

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
        for (int i=0 ; i<customerListModalArrayList.size();i++){
            if(customerListModalArrayList.get(i).getCustomer().toLowerCase().contains(text.toLowerCase())){
                filteredlist.add(customerListModalArrayList.get(i));
            }
        }

        if(filteredlist.isEmpty()){
            toastMessage("No data found");
            initRecyclerView2();
        }else{
            initRecyclerView2();
        }

    }

    public void getTotalCustomerAmount(){
        Cursor totalcustomer = mDatabaseHelper.gettotalCustomers(c_bpartner_id);

        if (totalcustomer.moveToNext()) {
            t_customer_amt = totalcustomer.getString(0);
        }

        t_cust.setText("Total Customers : "+t_customer_amt);
    }

    private void loadCustomerList(){
        if(!customerListModalArrayList.isEmpty()) {
            customerListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllCustomers(c_bpartner_id);

        if(data.moveToFirst()){
            do{
                String customer_id = data.getString(1);
                String customer = data.getString(2);
                String code = data.getString(3);
                String customer_phone = data.getString(4);
                String customer_address = data.getString(5);
                String contact_person = data.getString(6);
                String due = data.getString(7);
                String C_BPartner_ID = data.getString(8);

                System.out.println(customer_id+"======"+customer+"======"+code);

                ViewCustomerListModel customerListModel = new ViewCustomerListModel(customer_id,customer,code,customer_phone,customer_address, contact_person,due,  C_BPartner_ID);
                customerListModalArrayList.add(customerListModel);
            }while(data.moveToNext());
        }
        System.out.println(customerListModalArrayList);
        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        Customerrecyclerview.setLayoutManager(linearLayoutManager);
        ShowCustomerForOrder adapter = new ShowCustomerForOrder(customerListModalArrayList,AllCustomersForOrder.this);
        Customerrecyclerview.setAdapter(adapter);
    }

    public void initRecyclerView2() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        Customerrecyclerview.setLayoutManager(linearLayoutManager);
        ShowCustomerForOrder adapter = new ShowCustomerForOrder(filteredlist,AllCustomersForOrder.this);
        Customerrecyclerview.setAdapter(adapter);
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        Intent intent=new Intent(AllCustomersForOrder.this, Home.class);
        startActivity(intent);
    }
}