package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


import com.sysnova.gentrypharmaapp.R;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;

import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;

import com.sysnova.gentrypharmaapp.Adapter.ShowProductForOrder;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class CreateOrder extends AppCompatActivity implements CustomDialog.CustomeDialogListener {

    boolean flag = false;
    String product_name = "",propricestd="",proqty = "", fdbreakdiscount="",discountschema_id= "", bpid, pro,
            selecteproductID, documentNo = "", date_order, deliver_date ,c_bp_group_id = "",customer_id= "",
            C_BPartner_ID="";
    TextView bpnamevw, bpcodevw, bpaddressvw, current_date, delivery_date, ttpsum, ttpvatsum, discounttxt, discountamt,
            flatdiscounttext, flatdiscountamt, grand_totalvw, grand_totalamtvw;
    DatabaseHelper mDatabaseHelper;
    RecyclerView orderproductrecyclervw;
    Spinner productspinner;
    ArrayList<String> productArraylist = new ArrayList<>();
    ArrayList<ViewProductListModel> productListModalArrayList = new ArrayList<>();
    HashMap<String, String> hashproductmap = new HashMap<>();
    EditText remarks_edit;
    ImageView delivery_cal, cust_camp_btn;
    Button save_order, submit_order;
    final DecimalFormat decfor = new DecimalFormat("0.00");
    Date date;
    int discountCombination;
    Double discval = 0.0, fddiscval = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_order);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);

        bpnamevw = findViewById(R.id.cus_name_vw);
        bpcodevw = findViewById(R.id.code_textvw);
        bpaddressvw = findViewById(R.id.address_textvw);
        orderproductrecyclervw = findViewById(R.id.orderproductinlist);
        current_date = findViewById(R.id.current_date);
        productspinner = (SearchableSpinner)findViewById(R.id.product_spinner);
        remarks_edit = findViewById(R.id.remarks_edittext);
        delivery_cal = findViewById(R.id.delivery_calendar);
        delivery_date = findViewById(R.id.delivery_date);
        save_order = findViewById(R.id.save_order_btn);
        submit_order = findViewById(R.id.submit_order_btn);
        ttpsum = findViewById(R.id.listQtySum);
        ttpvatsum = findViewById(R.id.listTotalSum);
        cust_camp_btn = findViewById(R.id.cust_camp);
        discounttxt = findViewById(R.id.discount_text);
        discountamt = findViewById(R.id.discount_amt);
        grand_totalvw = findViewById(R.id.grand_total);
        grand_totalamtvw = findViewById(R.id.grand_total_amt);

        long now = System.currentTimeMillis();
        String strLong = Long.toString(now);
        documentNo =  strLong;

        current_date.setText(new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date()));
        delivery_date.setText(new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(new Date()));
        date_order = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        deliver_date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null) {
            bpid  = getIntent().getStringExtra("customer_id");
        }

        getMBpGrDiscounts();
        getSpecificCustomer(bpid);
        getProduct();
        getDeliveryDate();
        SaveOrder();
        SubmitOrder();

        LocalBroadcastManager.getInstance(this).registerReceiver(mMessageReceiver,
                new IntentFilter("custom-message"));
        loadproductlist();

        cust_camp_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gotocampaign = new Intent(CreateOrder.this, DiscountSchema.class);
                gotocampaign.putExtra("c_bp_group_id",c_bp_group_id);
                gotocampaign.putExtra("customer_id", customer_id);
                startActivity(gotocampaign);
            }
        });
    }

    public void SaveOrder(){
        save_order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean result = false;

                String custname = bpnamevw.getText().toString();
                String custcode = bpcodevw.getText().toString();
                String custaddress = bpaddressvw.getText().toString();
                String remarks = remarks_edit.getText().toString();

                Cursor data = mDatabaseHelper.getAllNewProductsForBP(bpid, documentNo);

                if(!data.moveToFirst()){
                    toastMessage("Please add product to create this order");
                }else{
                    result = mDatabaseHelper.insertIntoSalesOrderHeader(documentNo,bpid, custname,custcode,custaddress, remarks,deliver_date, ad_user_id, date_order, "Y", "", "");

                    if (result) {
                        toastMessage("Order Added Successfully");
                        Intent intent = new Intent(CreateOrder.this, AllCustomersForOrder.class);
                        startActivity(intent);
                    }else{
                        toastMessage("Order Adding Failed");
                        Intent intent = new Intent(CreateOrder.this, AllCustomersForOrder.class);
                        startActivity(intent);
                    }
                }
            }
        });
    }

    public void SubmitOrder(){
        submit_order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit_order.setClickable(false);

                boolean result = false;

                String custname = bpnamevw.getText().toString();
                String custcode = bpcodevw.getText().toString();
                String custaddress = bpaddressvw.getText().toString();
                String remarks = remarks_edit.getText().toString();

                Cursor data = mDatabaseHelper.getAllNewProductsForBP(bpid, documentNo);

                if(!data.moveToFirst()){
                    toastMessage("Please add product to create this order");
                }else{
                    result = mDatabaseHelper.insertIntoSalesOrderHeader(documentNo,bpid, custname,custcode,custaddress, remarks,deliver_date, ad_user_id, date_order, "Y", "", "");

                    if (result) {
                      //  toastMessage("Saved Successfully");
                        AsyncSendToServerOrder task = new AsyncSendToServerOrder();
                        task.execute();
//                        Intent intent = new Intent(CreateOrder.this, Home.class);
//                        startActivity(intent);

                    }else{
                        toastMessage("Something is wrong");
                    }
                }


            }
        });
    }

    public void getDeliveryDate(){
        delivery_cal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();

                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(CreateOrder.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {
                                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy");
                                date = new Date(year-1900, monthOfYear,dayOfMonth);
                                String del_date = dateFormat.format(date);
                                delivery_date.setText(dateFormat.format(date));
                                deliver_date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                            }
                        },
                        year, month, day);
                datePickerDialog.show();
            }
        });
    }

    public BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
         //   loadtotalPrice();
            double ItemName = intent.getDoubleExtra("TOTAL",0.0);
            double itemName2=intent.getDoubleExtra("TOTALQTY",0.0);
            ttpsum.setText(String.valueOf(decfor.format(ItemName)));
            ttpvatsum.setText(String.valueOf(decfor.format(itemName2)));

            Cursor cursor = mDatabaseHelper.getAllDiscountSchemaforcd("CD");

            if(cursor.moveToFirst()){
                do{
                    String discountschema_name = cursor.getString(4);
                    String maxvalue = cursor.getString(10);
                    String minvalue = cursor.getString(11);

                    if(itemName2>=Double.parseDouble(minvalue) && itemName2<=Double.parseDouble(maxvalue)){
                        System.out.println("Matched    "+discountschema_name);
                        discounttxt.setVisibility(View.VISIBLE);
                        discountamt.setVisibility(View.VISIBLE);

                        discounttxt.setText("Discount("+discountschema_name.substring(0, 2)+")");

                        discval = ((itemName2*Double.parseDouble(discountschema_name.substring(0, 1)))/100);
                        discountamt.setText("("+String.valueOf(decfor.format(discval))+")");
                        break;
                    }else{
                        discounttxt.setVisibility(View.GONE);
                        discountamt.setVisibility(View.GONE);
                    }
                }while(cursor.moveToNext());
            }
            grand_totalvw.setVisibility(View.VISIBLE);
            grand_totalamtvw.setVisibility(View.VISIBLE);
            grand_totalamtvw.setText(String.valueOf(decfor.format(itemName2-discval)));
        }
    };

    private void getProduct(){
        hashproductmap.clear();

        if(!productArraylist.isEmpty()) {
            productArraylist.clear();
        }
        Cursor data = mDatabaseHelper.getAllproducts();

        if(data.moveToFirst()){
            do{
                String product = data.getString(1);
                String m_product_id = data.getString(2);
                String pro_value = data.getString(3);
                String pro_name = data.getString(4);
                String pricestd = data.getString(5);
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                String vat = data.getString(10);

                productArraylist.add(pro_name);
                hashproductmap.put(pro_name,m_product_id);
            }while(data.moveToNext());
        }
        loadProductSpinner();
    }

    private void loadProductSpinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, productArraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        productspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        String res = "";

        try {
            mDatabaseHelper.deleteFromNewProduct();
        } catch (Exception e) {
            res = e.getMessage();
        }

        selectProductSpinner();
    }

    private void selectProductSpinner() {
        productspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    boolean result = false;
                    pro = parent.getSelectedItem().toString();
                    selecteproductID=hashproductmap.get(pro);

                    if(!selecteproductID.equals("1")) {

                        CustomDialog customDialog = new CustomDialog();
                        customDialog.show(getSupportFragmentManager(), "qty dialog");
//                        Cursor data = mDatabaseHelper.getOneNewproduct(selecteproductID);
//
//                        if(data.moveToFirst()){
//                            do{
//                                String product = data.getString(1);
//                                String m_product_id = data.getString(2);
//                                String pro_value = data.getString(3);
//                                String pro_name = data.getString(4);
//                                String pricestd = data.getString(5);
//                                String M_Product_Category_ID = data.getString(6);
//                                String c_uom_id = data.getString(7);
//                                String sku = data.getString(8);
//                                String tax = data.getString(9);
//                                String vat = data.getString(10);
//
//                                System.out.println(pro_value+"======"+pro_name+"======"+pricestd);
//                                Double tpv = ((1.0*Double.parseDouble(pricestd)*Double.parseDouble(vat))/100)+Double.parseDouble(pricestd);
//                                result = mDatabaseHelper.insertIntoNewProduct(pro,m_product_id, pro_value,pro_name,pricestd, M_Product_Category_ID,c_uom_id,sku, tax, bpid, 1.0, 0.0, Double.parseDouble(vat), 1.0*Double.parseDouble(pricestd), tpv);
//                            }while(data.moveToNext());
//                        }
//
//                        if (result) {
//                            loadproductlist();
//                        }else{
//                            System.out.println("Bluuuuuuuuuuuuuuuuuuuuuuuuuuuuuueeeeeeeeeeeeeeeee");
//                        }
                    }
                } catch (NullPointerException ex) {
                } catch (ArrayIndexOutOfBoundsException ex) {
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }

    private void loadproductlist(){
        if(!productListModalArrayList.isEmpty()) {
            productListModalArrayList.clear();
        }

        Cursor data = mDatabaseHelper.getAllNewProducts(bpid, documentNo);

        if(data.moveToFirst()){
            do{
                String m_product_id = data.getString(2);
                String pro_value = data.getString(3);
                product_name = data.getString(4);
                String pricestd = data.getString(5);
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                Double qty = data.getDouble(11);
                Double amount = data.getDouble(12);
                Double vat = data.getDouble(13);
                Double totalprice = data.getDouble(14);
                Double totalpricevat = data.getDouble(15);
                String bonus = data.getString(16);

           //     System.out.println(pro_value+"======"+pro_name+"======"+pricestd);

                ViewProductListModel productListModel = new ViewProductListModel(m_product_id, pro_value,product_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax,"", qty, amount, vat, totalprice, totalpricevat, bonus, "", documentNo);
                productListModalArrayList.add(productListModel);
            }while(data.moveToNext());
        }
        System.out.println(productListModalArrayList);
        initRecyclerView();
        double t=0.0;
        t=getTotal();
        double Tqty=0;
        Tqty=getTotalQty();
        ttpsum.setText(String.valueOf(decfor.format(t)));

        ttpvatsum.setText(String.valueOf(decfor.format(Tqty)));

        Cursor cursor = mDatabaseHelper.getAllDiscountSchemaforcd("CD");

        if(cursor.moveToFirst()){
            do{
                String discount_category = cursor.getString(1);
                String m_discountschema_id = cursor.getString(2);
                String discountschema_type = cursor.getString(3);
                String discountschema_name = cursor.getString(4);
                String validfrom = cursor.getString(5);
                String validto = cursor.getString(6);
                String discounttype = cursor.getString(7);
                String isquantitybased = cursor.getString(8);
                String ismixed = cursor.getString(9);
                String maxvalue = cursor.getString(10);
                String minvalue = cursor.getString(11);
                String m_discountschemabreak_id = cursor.getString(12);
                String m_product_id = cursor.getString(13);
                String breakvalue = cursor.getString(14);
                String breakdiscount = cursor.getString(15);
                String freeqty = cursor.getString(16);

                if(Tqty>=Double.parseDouble(minvalue) && Tqty<=Double.parseDouble(maxvalue)){
                    System.out.println("Matched    "+discountschema_name);
                    discounttxt.setVisibility(View.VISIBLE);
                    discountamt.setVisibility(View.VISIBLE);

                    discounttxt.setText("Discount("+breakdiscount+"%)");

                    //Double discval = ((Tqty*Double.parseDouble(discountschema_name.substring(0, 1)))/100);
                 //   Double discval = ((Tqty*Double.parseDouble(breakdiscount))/100);
                    Double discval = ((t*Double.parseDouble(breakdiscount))/100);
                    discountamt.setText("("+String.valueOf(decfor.format(discval))+")");
                    break;
                }
            }while(cursor.moveToNext());

//            fddiscval = ((Integer.parseInt(proqty)*Double.parseDouble(propricestd)* Double.parseDouble(fdbreakdiscount))/100);
//            if(fddiscval > 0.0){
//                flatdiscounttext.setText("Flat Discount("+product_name+")");
//                flatdiscountamt.setText("("+String.valueOf(decfor.format(fddiscval))+")");

               // flatdiscounttext.setVisibility(View.VISIBLE);
              //  flatdiscountamt.setVisibility(View.VISIBLE);
//            }

        }
    }

    public double getTotal()
    {
        double total=0.0;
        for(int i=0;i<productListModalArrayList.size();i++)
        {
            total=total+productListModalArrayList.get(i).getTotalprice();

        }
        return total;
    }

    public double getTotalQty()
    {
        double total=0.0;
        for(int i=0;i<productListModalArrayList.size();i++)
        {
            total=total+productListModalArrayList.get(i).getTotalpricevat();

        }
        return total;
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        orderproductrecyclervw.setLayoutManager(linearLayoutManager);
        ShowProductForOrder adapter = new ShowProductForOrder(productListModalArrayList,CreateOrder.this);
        orderproductrecyclervw.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    private void getSpecificCustomer(String bpid){
        Cursor data = mDatabaseHelper.getOneCustomers(bpid);
        String customer = "", code= "", customer_phone= "", customer_address= "", contact_person= "", due= "";

        if(data.moveToFirst()) {
            do {
                customer_id = data.getString(1);
                customer = data.getString(2);
                code = data.getString(3);
                customer_phone = data.getString(4);
                customer_address = data.getString(5);
                contact_person = data.getString(6);
                due = data.getString(7);
                C_BPartner_ID = data.getString(8);
                c_bp_group_id = data.getString(9);
            }while(data.moveToNext());
        }

        bpnamevw.setText(customer);
        bpcodevw.setText(code);
        bpaddressvw.setText(customer_address);
    }

    private void toastMessage(String message) {
        Toast.makeText(CreateOrder.this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void applytexts(String qty) {
     //   System.out.println(qty+"##############################");
        boolean result = false;
        int discountCombination, gift=0, totalgift = 0;

        proqty = qty;
        discountCombination = getProductDiscount(selecteproductID);

        switch (discountCombination) {
            case 110:
                System.out.println(selecteproductID+"!!!!!!!!!!!!!!!!!!!!!"+qty);

                Cursor disbreak = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);

                if(disbreak.moveToFirst()){
                    do{
                        String discount_category = disbreak.getString(1);
                        String m_discountschema_id = disbreak.getString(2);
                        String discountschema_type = disbreak.getString(3);
                        String discountschema_name = disbreak.getString(4);
                        String validfrom = disbreak.getString(5);
                        String validto = disbreak.getString(6);
                        String discounttype = disbreak.getString(7);
                        String isquantitybased = disbreak.getString(8);
                        String ismixed = disbreak.getString(9);
                        String maxvalue = disbreak.getString(10);
                        String minvalue = disbreak.getString(11);
                        String m_discountschemabreak_id = disbreak.getString(12);
                        String m_product_id = disbreak.getString(13);
                        String breakvalue = disbreak.getString(14);
                        String breakdiscount = disbreak.getString(15);
                        String freeqty = disbreak.getString(16);

                        if(Integer.parseInt(qty)>=Integer.parseInt(breakvalue)){
                            gift = Integer.parseInt(qty)/Integer.parseInt(breakvalue);
                            totalgift = gift*Integer.valueOf(freeqty);
                            System.out.println("Ureka! Found It " + discountschema_name+"==========="+totalgift);
                          //  CreateAlert(m_product_id, gift);
                            CreateAlert(m_product_id, totalgift);
                            break;
                        } else{
                            System.out.println("I dont know");
                        }
                    }while(disbreak.moveToNext());
                }else{
                    System.out.println("Didn't found the product");
                }
                break;
            case 100:
                System.out.println(selecteproductID+"!!!!!!!!!!!!!!!!!!!!!"+qty);
                Cursor disbreak2 = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);

                if(disbreak2.moveToFirst()){
                    do{
                        String discount_category = disbreak2.getString(1);
                        String m_discountschema_id = disbreak2.getString(2);
                        String discountschema_type = disbreak2.getString(3);
                        String discountschema_name = disbreak2.getString(4);
                        String validfrom = disbreak2.getString(5);
                        String validto = disbreak2.getString(6);
                        String discounttype = disbreak2.getString(7);
                        String isquantitybased = disbreak2.getString(8);
                        String ismixed = disbreak2.getString(9);
                        String maxvalue = disbreak2.getString(10);
                        String minvalue = disbreak2.getString(11);
                        String m_discountschemabreak_id = disbreak2.getString(12);
                        String m_product_id = disbreak2.getString(13);
                        String breakvalue = disbreak2.getString(14);
                        fdbreakdiscount = disbreak2.getString(15);
                        String freeqty = disbreak2.getString(16);

                        if (Integer.parseInt(m_product_id) > 0) {
                            if (selecteproductID.equals(m_product_id)) {
                                flag = true;
                            }else{
                                flag = false;
                            }
                        }
                    }while(disbreak2.moveToNext());
                }else{
                    System.out.println("Didn't found the product");
                }
                break;
            default:
        }

        Cursor data = mDatabaseHelper.getOneNewproduct(selecteproductID);

        if(data.moveToFirst()){
            do{
                String product = data.getString(1);
                String m_product_id = data.getString(2);
                String pro_value = data.getString(3);
                String pro_name = data.getString(4);
                propricestd = data.getString(5);
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                String vat = data.getString(10);
                String m_pricelist_id = data.getString(11);

          //      System.out.println(pro_value+"======"+pro_name+"======"+pricestd);
                //Double tpv = ((Double.parseDouble(qty)*Double.parseDouble(pricestd)*Double.parseDouble(vat))/100)+Double.parseDouble(pricestd);   //previous
                Double tpv = ((Double.parseDouble(qty)*Double.parseDouble(propricestd)*Double.parseDouble(vat))/100)+(Double.parseDouble(qty)*Double.parseDouble(propricestd));

                result = mDatabaseHelper.insertIntoNewProduct(pro,m_product_id, pro_value,pro_name,propricestd, M_Product_Category_ID,c_uom_id,sku, tax, bpid, Double.parseDouble(qty), 0.0, Double.parseDouble(vat), Double.parseDouble(qty)*Double.parseDouble(propricestd), tpv, String.valueOf(totalgift), documentNo, "", "", "", m_pricelist_id);
            }while(data.moveToNext());
        }

        if (result) {
            loadproductlist();

        }else{
            System.out.println("Bluuuuuuuuuuuuuuuuuuuuuuuuuuuuuueeeeeeeeeeeeeeeee");
        }
    }

    public int getProductDiscount(String selecteproductID){
        Cursor cursor1 = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);
        int retVal = 0;

        if(cursor1.moveToFirst()){
            do{
                String discount_category = cursor1.getString(1);
                String m_discountschema_id = cursor1.getString(2);
                String discountschema_type = cursor1.getString(3);
                String discountschema_name = cursor1.getString(4);
                String validfrom = cursor1.getString(5);
                String validto = cursor1.getString(6);
                String discounttype = cursor1.getString(7);
                String isquantitybased = cursor1.getString(8);
                String ismixed = cursor1.getString(9);
                String maxvalue = cursor1.getString(10);
                String minvalue = cursor1.getString(11);
                String m_discountschemabreak_id = cursor1.getString(12);
                String m_product_id = cursor1.getString(13);
                String breakvalue = cursor1.getString(14);
                String breakdiscount = cursor1.getString(15);
                String freeqty = cursor1.getString(16);

                System.out.println(discount_category+"======"+m_discountschema_id+"======"+discountschema_name);

                if (discounttype.equals("B")){

                    if (isquantitybased.equals("N") && ismixed.equals("N")) {

                        retVal=100;
                    }
                    else if (isquantitybased.equals("N") && ismixed.equals("Y")) {

                        retVal=101;
                    }
                    else if (isquantitybased.equals("Y") && ismixed.equals("N")) {

                        retVal=110;
                    }
                    else if (isquantitybased.equals("Y") && ismixed.equals("Y")) {
                        retVal=111;
                    }
                }
            }while(cursor1.moveToNext());
        }
        return retVal;
    }

    public void getDiscount(){
        Cursor data = mDatabaseHelper.getAllDiscountSchema();

        if(data.moveToFirst()){
            do{
                String discount_category = data.getString(1);
                String m_discountschema_id = data.getString(2);
                String discountschema_name = data.getString(3);
                String validfrom = data.getString(4);
                String validto = data.getString(5);

              //  System.out.println(discount_category+"======"+m_discountschema_id+"======"+discountschema_name);

            }while(data.moveToNext());
        }
    }

    public void CreateAlert(String m_product_id, int gift){

        Cursor data = mDatabaseHelper.getOneproduct(m_product_id);
        String pro_name ="";

        if(data.moveToFirst()){
            do{
                pro_name  = data.getString(0);

            }while(data.moveToNext());
        }

        new AlertDialog.Builder(this)
                .setTitle(pro_name)
                .setMessage("Bonus Qty : " + String.valueOf(gift))
                .show();
    }

     private final class AsyncSendToServerOrder extends AsyncTask<String,String,String> {
         ProgressDialog pd;

         @Override
         protected String doInBackground(String... strings) {
             String result = "", ss = "";
             boolean active = false;
             String docno="" ,  cus_name ="" ,cus_id ="",
                     customer_code = "", customer_address ="", remarks ="",
                     delivery_date ="", date_order = "";

             try {
                 ArrayList salesHeader = new ArrayList();

                 Cursor dataorder = mDatabaseHelper.getSalesOrderheaderserver(documentNo);

                 while (dataorder.moveToNext()) {
                     docno = dataorder.getString(1);
                     cus_id = dataorder.getString(2);
                     cus_name = dataorder.getString(3);
                     customer_code = dataorder.getString(4);
                     customer_address = dataorder.getString(5);
                     remarks = dataorder.getString(6);
                     delivery_date = dataorder.getString(7);
                     ad_user_id = dataorder.getString(8);
                     date_order = dataorder.getString(9);

                     Vector headerLines = new Vector();
                     headerLines.add(1000001);
                     headerLines.add(docno);
                     headerLines.add(cus_id);
                     headerLines.add(cus_name);
                     headerLines.add(customer_code);
                     headerLines.add(customer_address);
                     headerLines.add(remarks);
                     headerLines.add(delivery_date);
                     headerLines.add(ad_user_id);
                     headerLines.add(date_order);

                     salesHeader.add(headerLines);

                     String headerString = "";
                     for (Object s : salesHeader) {
                         if (headerString.isEmpty()) {
                             headerString = headerString + s;
                         } else {
                             headerString = headerString + "_" + s;

                         }
                     }

                     Cursor dataorderLine = mDatabaseHelper.getAllNewProductsForBP(customer_id, documentNo); //getSalesOrderLine(orderid);

                     ArrayList salesOrder = new ArrayList();

                     while (dataorderLine.moveToNext()) {
                         String m_product_id = dataorderLine.getString(2);
                         String pro_value = dataorderLine.getString(3);
                         String pro_name = dataorderLine.getString(4);
                         String pricestd = dataorderLine.getString(5);
                         String M_Product_Category_ID = dataorderLine.getString(6);
                         String c_uom_id = dataorderLine.getString(7);
                         String sku = dataorderLine.getString(8);
                         String tax = dataorderLine.getString(9);
                         Double qty = dataorderLine.getDouble(11);
                         Double amount = dataorderLine.getDouble(12);
                         Double vat = dataorderLine.getDouble(13);
                         Double totalprice = dataorderLine.getDouble(14);
                         Double totalpricevat = dataorderLine.getDouble(15);
                         String bonus = dataorderLine.getString(16);
                         String documentno = dataorderLine.getString(17);

                         Vector orderLines = new Vector();
                         orderLines.add(m_product_id);
                         orderLines.add(pro_value);
                         orderLines.add(pro_name);
                         orderLines.add(String.valueOf(pricestd));
                         orderLines.add(M_Product_Category_ID);
                         orderLines.add(String.valueOf(c_uom_id));
                         orderLines.add(documentno);
                         orderLines.add(String.valueOf(totalpricevat));
                         orderLines.add(String.valueOf(qty));
                         salesOrder.add(orderLines);
                     }

                     String lineString = "";
                     for (Object s : salesOrder) {
                         if (lineString.isEmpty()) {
                             lineString = lineString + s;
                         } else {
                             lineString = lineString + "_" + s;
                         }
                     }

                     System.out.println(lineString);

                     HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/SalesOrder")).openConnection();
                     con.setRequestMethod("POST");
                     con.setDoInput(true);
                     con.setDoOutput(true);
                     con.connect();

                     HttpClient httpClient = new DefaultHttpClient();
                     HttpPost httpPost = new HttpPost("" + apiUrl + "/SalesOrder");

                     List<NameValuePair> list = new ArrayList<NameValuePair>();
                     list.add(new BasicNameValuePair("type", "salesorder"));
                     list.add(new BasicNameValuePair("header", headerString));
                     list.add(new BasicNameValuePair("lines", lineString));
                     httpPost.setEntity(new UrlEncodedFormEntity(list));
                     HttpResponse httpResponse = httpClient.execute(httpPost);

                     HttpEntity httpEntity = httpResponse.getEntity();
                     String s = readResponse(httpResponse);

                     if (s.isEmpty() || !s.equals("Success")) {
                         ss = s;
                     } else if (s.equals("Success")) {
                         mDatabaseHelper.deleteSalesOrderDocno(documentNo);
                         mDatabaseHelper.deleteSalesOrderLineDocno(documentNo);
                         ss = s;
                     }
                 }

                 if (ss.isEmpty() || !ss.equals("Success")) {
                     result = ss;
                     return result;
                 } else if (ss.equals("Success")) {
                     return "Success";
                 }
             } catch (Exception e) {
                 result = e.getMessage();
             }
             return result;
         }

         @Override
         protected void onPreExecute() {
             super.onPreExecute();
             pd = new ProgressDialog(CreateOrder.this);
             pd.setTitle("Please Wait ");
             pd.setMessage("Order is creating ........");
             pd.setCancelable(false);
             pd.setIndeterminate(true);
             pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
             pd.show();
         }

         @Override
         protected void onPostExecute(String s) {
             super.onPostExecute(s);
             pd.dismiss();
             try {
                 if (s.equals("Success")) {
                     mDatabaseHelper.deleteSalesOrderDocno(documentNo);
                     mDatabaseHelper.deleteSalesOrderLineDocno(documentNo);
                     toastMessage("Order Created Successfully");
                   //  submit_order.setClickable(false);
                     save_order.setClickable(false);
                     Intent intent = new Intent(CreateOrder.this, AllCustomersForOrder.class);
                     startActivity(intent);

                 } else if (s.equals("Insertion Failed")) {
                     toastMessage("Insertion Failed");
                     submit_order.setClickable(false);
                     save_order.setClickable(false);
                 } else if (s.equals("Insertion Failed into Order Line")) {
                     toastMessage("Insertion Failed into Order Line");
                     submit_order.setClickable(false);
                     save_order.setClickable(false);
                 } else {
                     toastMessage("No Data to Send ");
                     submit_order.setClickable(false);
                     save_order.setClickable(false);
                 }
             } catch (NullPointerException ex) {

             }
         }
     }

    public String readResponse(HttpResponse res) {
        InputStream is=null;
        String return_text="",a="";
        try {
            is=res.getEntity().getContent();
            BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(is));
            String line="";
            StringBuffer sb=new StringBuffer();
            while ((line=bufferedReader.readLine())!=null)
            {

                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e)
        {
            a = "Error" + e.getMessage();
            return a;
        }
        return a;
    }

    private void getMBpGrDiscounts(){
        Asyncdiscountschema task = new Asyncdiscountschema();
        task.execute();
    }

    private final class Asyncdiscountschema extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = discountschema();
            } catch (Exception e) {
                error = e.getMessage();
                e.printStackTrace();
                return error;
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(CreateOrder.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Discount Schema are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Discount Schema Sync Successful")) {
           //     toastMessage("Discount Schema found");
            } else {
                toastMessage("Discount Schema Not Found");
            }
        }
    }

    private String discountschema() {

        String res = "";

        try {
            mDatabaseHelper.deleteDiscountSchema();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchDiscountSchemaFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }

    public String FetchDiscountSchemaFromServer() {

        boolean result = false;
        String  discount_category ="" , m_discountschema_id ="" , discountschema_name ="" ,
                validfrom ="" ,validto = "",  discounttype= "",  isquantitybased= "" , ismixed= "",maxvalue= "",
                minvalue= "",discountschema_type = "", m_discountschemabreak_id= "",
                m_product_id= "", breakvalue = "", breakdiscount= "", freeqty= "",seqno,res = "";
        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "discountschema"));
            list.add(new BasicNameValuePair("curr_date", "2024-01-16"));
            list.add(new BasicNameValuePair("c_bp_group_id", String.valueOf(c_bp_group_id)));
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(customer_id)));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);
            System.out.println("Discount Schema Response****************" + s);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Discount Schema Not Foundd";
                return res;
            }

            ArrayList list4 = new ArrayList();

            String[] parts = s.split("_");
            for (int i = 0; i < parts.length; i++) {
                Vector line = new Vector();
                String[] parts1 = parts[i].split(",");
                for (int j = 0; j < parts1.length; j++) {
                    String value = parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]", "");
                    value = value.replaceAll("[\\[\\]]", "");
                    line.add(value);
                }
                list4.add(line);
            }

            for (int i1 = 0; i1 < list4.size(); i1++) {
                Vector line = (Vector) list4.get(i1);
                discount_category = ((String) line.get(0));
                m_discountschema_id = (String) line.get(1);
                discountschema_type = ((String) line.get(2));
                discountschema_name = ((String) line.get(3));
                validfrom = ((String) line.get(4));
                validto = ((String) line.get(5));
                discounttype = ((String) line.get(6));
                isquantitybased = ((String) line.get(7));
                ismixed = ((String) line.get(8));
                maxvalue = ((String) line.get(9));
                minvalue = ((String) line.get(10));
                m_discountschemabreak_id = ((String) line.get(11));
                m_product_id = ((String) line.get(12));
                breakvalue = ((String) line.get(13));
                breakdiscount = ((String) line.get(14));
                freeqty= ((String) line.get(15));
                seqno = ((String) line.get(16));

                discountschema_id = m_discountschema_id;
                result = mDatabaseHelper.insertIntoDiscountSchema(discount_category, m_discountschema_id, discountschema_type,discountschema_name, validfrom, validto,discounttype, isquantitybased, ismixed, maxvalue, minvalue, m_discountschemabreak_id, m_product_id, breakvalue,breakdiscount, freeqty, seqno);
            }

            if (result) {
                res = "Discount Schema Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(CreateOrder.this, AllCustomersForOrder.class);
        startActivity(intent);
    }
}