package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.m_warehouse_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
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
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sysnova.gentrypharmaapp.Adapter.ShowProductForOrder;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;
import com.sysnova.gentrypharmaapp.R;
import com.toptoche.searchablespinnerlibrary.SearchableSpinner;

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

public class NewCreateOrder extends AppCompatActivity implements CustomDialog.CustomeDialogListener{
    String product_name = "",propricestd="",proqty = "", fdbreakdiscount="",discountschema_id= "", bpid, pro,iscash="",
            selecteproductID, documentNo = "", date_order, deliver_date ,c_bp_group_id = "",customer_id= "",
            C_BPartner_ID="", paymenttype="", sendpaymentType = "";
    TextView bpnamevw, bpcodevw, bpaddressvw, current_date, delivery_date, ttpsum, ttpvatsum, discounttxt, discountamt,
             grand_totalvw, grand_totalamtvw;
    DatabaseHelper mDatabaseHelper;
    RecyclerView orderproductrecyclervw;
    Spinner productspinner;
    ArrayList<String> productArraylist = new ArrayList<>();
    ArrayList<ViewProductListModel> productListModalArrayList = new ArrayList<>();
    HashMap<String, String> hashproductmap = new HashMap<>();
    EditText remarks_edit;
    ImageView delivery_cal, cust_camp_btn;
    Button save_order, submit_order;
    final DecimalFormat decfor = new DecimalFormat("0.00"), decfor1 = new DecimalFormat("0.000");
    Date date;
    Double discval = 0.0;
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    boolean flatdiscountflag = false, productbonusflag = false;
    CheckBox cashCheckbox, creditCheckbox, stcCheckbox;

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
        cashCheckbox = findViewById(R.id.cash_checkbox);
        creditCheckbox = findViewById(R.id.credit_checkbox);
        stcCheckbox = findViewById(R.id.stc_checkbox);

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
            paymenttype = getIntent().getStringExtra("cashtype");
        }

        if(!paymenttype.equals("")){
            if(paymenttype.equals("Cash")){
                cashCheckbox.setChecked(true);
                iscash = "Y";
                sendpaymentType = "cash_discount = 'Y'";
            }else if(paymenttype.equals("Credit")){
                creditCheckbox.setChecked(true);
                iscash = "N";
                sendpaymentType = "credit_discount = 'Y'";
            }else{
                stcCheckbox.setChecked(true);
                iscash = "N";
                sendpaymentType = "stc_discount = 'Y'";
            }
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
                Intent gotocampaign = new Intent(NewCreateOrder.this, DiscountSchema.class);
                gotocampaign.putExtra("c_bp_group_id",c_bp_group_id);
                gotocampaign.putExtra("customer_id", customer_id);
                startActivity(gotocampaign);
            }
        });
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
            pd = new ProgressDialog(NewCreateOrder.this);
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
    private void toastMessage(String message) {
        Toast.makeText(NewCreateOrder.this, message, Toast.LENGTH_SHORT).show();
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
            list.add(new BasicNameValuePair("curr_date", formatter.format(new Date())));
            list.add(new BasicNameValuePair("c_bp_group_id", String.valueOf(c_bp_group_id)));
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(customer_id)));
            list.add(new BasicNameValuePair("sendpaymentType",sendpaymentType ));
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
    public String readResponse(HttpResponse res) {
        InputStream is=null;
        String return_text="",a="";
        try {
            is=res.getEntity().getContent();
            BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(is));
            String line="";
            StringBuffer sb=new StringBuffer();
            while ((line=bufferedReader.readLine())!=null) {
                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e) {
            a = "Error" + e.getMessage();
            return a;
        }
        return a;
    }
    private void getSpecificCustomer(String bpid){
        Cursor data = mDatabaseHelper.getOneCustomers(bpid);
        String customer = "", code= "", customer_phone= "", customer_address= "", contact_person= "", due= "";

        if(data.moveToFirst()) {
            do {
                customer_id = data.getString(1);
                customer = data.getString(2);
                code = data.getString(3);
                customer_address = data.getString(5);
                C_BPartner_ID = data.getString(8);
                c_bp_group_id = data.getString(9);
            }while(data.moveToNext());
        }
        bpnamevw.setText(customer);
        bpcodevw.setText(code);
        bpaddressvw.setText(customer_address);
    }
    private void getProduct(){
        hashproductmap.clear();

        if(!productArraylist.isEmpty()) {
            productArraylist.clear();
        }
        Cursor data = mDatabaseHelper.getAllproducts();

        if(data.moveToFirst()){
            do{
                String m_product_id = data.getString(2);
                String pro_name = data.getString(4);
                String qtyonhand = data.getString(12);

                if( pro_name.equals("--Select Product--")){
                    productArraylist.add(pro_name);
                    hashproductmap.put(pro_name,m_product_id);
                }else{
                    productArraylist.add(pro_name+"\n\nAvailable Qty : "+qtyonhand+"\n");
                    hashproductmap.put(pro_name,m_product_id);
                }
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
        selectProductSpinner();
    }
    private void selectProductSpinner() {
        productspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    pro = parent.getSelectedItem().toString();
                    String result = "";
                    if(pro.equals("--Select Product--")){
                        result = pro;
                    }else{
                        result = pro.substring(0, pro.indexOf("\n"));
                    }

                    selecteproductID=hashproductmap.get(result);

                    if(!selecteproductID.equals("1")) {

                        Cursor data = mDatabaseHelper.getSingleNewProducts(documentNo, selecteproductID);
                        if(data.moveToFirst()){
                            toastMessage("This product is added already");
                        }else {
                            CustomDialog customDialog = new CustomDialog();
                            customDialog.show(getSupportFragmentManager(), "qty dialog");
                        }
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
    public void getDeliveryDate(){
        delivery_cal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();

                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(NewCreateOrder.this,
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
                    String m_pricelist_id = data.getString(12);
                    result = mDatabaseHelper.insertIntoSalesOrderHeader(documentNo,bpid, custname,custcode,custaddress, remarks,deliver_date, ad_user_id, date_order, paymenttype, m_warehouse_id, m_pricelist_id);

                    if (result) {
                        toastMessage("Order Added Successfully");
                        Intent intent = new Intent(NewCreateOrder.this, Home.class);
                        startActivity(intent);
                    }else{
                        toastMessage("Order Adding Failed");
                        Intent intent = new Intent(NewCreateOrder.this, AllCustomersForOrder.class);
                        startActivity(intent);
                    }
                }
            }
        });
    }
    public BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            discval = 0.0;
            double ItemName = intent.getDoubleExtra("TOTAL",0.0);
            double itemName2=intent.getDoubleExtra("TOTALQTY",0.0), totalwithoutfdpbdiscount = 0;
            ttpsum.setText(String.valueOf(decfor.format(ItemName)));
            ttpvatsum.setText(String.valueOf(decfor.format(itemName2)));

            totalwithoutfdpbdiscount = getTotalwithoutfdpbdiscount();

            Cursor cursor = mDatabaseHelper.getAllDiscountSchemaforcd("CD");

            if (cursor.moveToFirst()) {
                do {
                    String discountschema_name = cursor.getString(4);
                    String maxvalue = cursor.getString(10);
                    String minvalue = cursor.getString(11);
                    String breakdiscount = cursor.getString(15);

                    if (totalwithoutfdpbdiscount>= Double.parseDouble(minvalue) && totalwithoutfdpbdiscount <= Double.parseDouble(maxvalue)) {
                        System.out.println("Matched    " + discountschema_name);
                        discounttxt.setVisibility(View.VISIBLE);
                        discountamt.setVisibility(View.VISIBLE);

                        discounttxt.setText("Discount(" + breakdiscount + "%)");

                        discval = ((totalwithoutfdpbdiscount * Double.parseDouble(breakdiscount)) / 100);
                        discountamt.setText("(" + String.valueOf(decfor.format(discval)) + ")");
                        break;
                    }else{
                        discounttxt.setVisibility(View.GONE);
                        discountamt.setVisibility(View.GONE);
                    }
                } while (cursor.moveToNext());
            }

            grand_totalvw.setVisibility(View.VISIBLE);
            grand_totalamtvw.setVisibility(View.VISIBLE);
            grand_totalamtvw.setText(String.valueOf(decfor.format(itemName2-discval)));
        }
    };
    private void loadproductlist(){
        discval = 0.0;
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
                String customer_id = data.getString(10);
                Double qty = data.getDouble(11);
                Double amount = data.getDouble(12);
                Double vat = data.getDouble(13);
                Double totalprice = data.getDouble(14);
                Double totalpricevat = data.getDouble(15);
                String bonus = data.getString(16);
                String flat_discount = data.getString(18);

                ViewProductListModel productListModel = new ViewProductListModel(m_product_id, pro_value,product_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax, customer_id, qty, amount, vat, totalprice, totalpricevat, bonus, flat_discount, documentNo);
                productListModalArrayList.add(productListModel);
            }while(data.moveToNext());
        }

        initRecyclerView();
        double t=0.0, Tqty=0, totalwithoutfdpbdiscount = 0;
        t=getTotal();
        Tqty=getTotalQty();
        totalwithoutfdpbdiscount = getTotalwithoutfdpbdiscount();
        ttpsum.setText(String.valueOf(decfor.format(t)));
        ttpvatsum.setText(String.valueOf(decfor.format(Tqty)));

//        if(flatdiscountflag || productbonusflag) {
//            System.out.println("Hello");
//        }else{
            Cursor cursor = mDatabaseHelper.getAllDiscountSchemaforcd("CD");

            if (cursor.moveToFirst()) {
                do {
                    String discountschema_name = cursor.getString(4);
                    String maxvalue = cursor.getString(10);
                    String minvalue = cursor.getString(11);
                    String breakdiscount = cursor.getString(15);

                    if (totalwithoutfdpbdiscount>= Double.parseDouble(minvalue) && totalwithoutfdpbdiscount <= Double.parseDouble(maxvalue)) {
                        System.out.println("Matched    " + discountschema_name);
                        discounttxt.setVisibility(View.VISIBLE);
                        discountamt.setVisibility(View.VISIBLE);

                        discounttxt.setText("Discount(" + breakdiscount + "%)");

                        discval = ((totalwithoutfdpbdiscount * Double.parseDouble(breakdiscount)) / 100);
                        discountamt.setText("(" + String.valueOf(decfor.format(discval)) + ")");
                        break;
                    }
                } while (cursor.moveToNext());
            }
       // }
        grand_totalvw.setVisibility(View.VISIBLE);
        grand_totalamtvw.setVisibility(View.VISIBLE);
        grand_totalamtvw.setText(String.valueOf(decfor.format(Tqty-discval)));

        productspinner.setSelection(0);
    }
    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        orderproductrecyclervw.setLayoutManager(linearLayoutManager);
        ShowProductForOrder adapter = new ShowProductForOrder(productListModalArrayList,NewCreateOrder.this);
        orderproductrecyclervw.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }
    public double getTotal() {
        double total=0.0;
        for(int i=0;i<productListModalArrayList.size();i++) {
            total=total+productListModalArrayList.get(i).getTotalprice();
        }
        return total;
    }
    public double getTotalQty() {
        double total = 0.0;
        for (int i = 0; i < productListModalArrayList.size(); i++) {
            total = total + productListModalArrayList.get(i).getTotalpricevat();
        }
        return total;
    }
    @Override
    public void applytexts(String qty) {
        boolean result = false;
        flatdiscountflag = false;
        productbonusflag = false;
        int discountCombination, gift=0, totalgift = 0;
        proqty = qty;
        String propriceact = "", m_pro_id = "", m_discountschema_id ="",m_discountschemabreak_id="";
        Double flatdisval = 0.0;

        discountCombination = getProductDiscount(selecteproductID);
        switch (discountCombination) {
            case 100:
                flatdisval = 0.0;

                Cursor proprice = mDatabaseHelper.getOneNewproduct(selecteproductID);

                if(proprice.moveToFirst()) {
                    do {
                        propriceact = proprice.getString(5);
                    } while (proprice.moveToNext());
                }

                Cursor disbreak2 = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);

                if(disbreak2.moveToFirst()){
                    do{
                        m_discountschema_id = disbreak2.getString(2);
                        m_discountschemabreak_id = disbreak2.getString(12);
                        fdbreakdiscount = disbreak2.getString(15);
                    }while(disbreak2.moveToNext());

                    //flatdisval = (Double.valueOf(propriceact)*Double.valueOf(qty))-(Double.valueOf(propriceact)*Double.valueOf(qty)*Double.valueOf(fdbreakdiscount))/100;
                    Double abc = Double.valueOf(decfor.format(Double.valueOf(fdbreakdiscount)));
                    flatdisval = (Double.valueOf(propriceact)*Double.valueOf(qty)*Double.valueOf(decfor.format(Double.valueOf(fdbreakdiscount))))/100.00;
                    flatdiscountflag = true;
                }else{
                    System.out.println("Didn't found the product");
                }
                break;
            case 110:
                int getqty = 0;
                Cursor disbreak = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);

                if(disbreak.moveToFirst()){
                    do{
                        m_discountschema_id = disbreak.getString(2);
                        String discountschema_name = disbreak.getString(4);
                        m_discountschemabreak_id = disbreak.getString(12);
                        m_pro_id = disbreak.getString(13);
                        String breakvalue = disbreak.getString(14);
                        String freeqty = disbreak.getString(16);
                        String seqno = disbreak.getString(17);

                        if(Integer.parseInt(proqty)>=Integer.parseInt(breakvalue)){
                            gift = Integer.parseInt(proqty)/Integer.parseInt(breakvalue);
                            proqty = String.valueOf(Integer.parseInt(proqty)%Integer.parseInt(breakvalue));   //added by anika 2024-09-24
                            getqty = gift*Integer.valueOf(freeqty);
                            totalgift = totalgift + getqty;
                            System.out.println("Ureka! Found It " + discountschema_name+"==========="+totalgift);
                           // CreateAlert(m_pro_id, totalgift);
                            productbonusflag = true;
                         //   break;
                        } else{
                            System.out.println("I dont know");
                        }
                    }while(disbreak.moveToNext());
                }else{
                    System.out.println("Didn't found the product");
                }
                break;
            default:
        }

        Cursor data = mDatabaseHelper.getOneNewproduct(selecteproductID);

        if(data.moveToFirst()){
            do{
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

                Double tpv = ((Double.parseDouble(qty)*Double.parseDouble(propricestd)*Double.parseDouble(vat))/100)-Double.valueOf(decfor1.format(flatdisval))+(Double.parseDouble(qty)*Double.parseDouble(propricestd));

                result = mDatabaseHelper.insertIntoNewProduct(pro,m_product_id, pro_value,pro_name,propricestd, M_Product_Category_ID,c_uom_id,sku, tax, bpid, Double.parseDouble(qty), 0.0, Double.parseDouble(vat), Double.parseDouble(qty)*Double.parseDouble(propricestd), tpv, String.valueOf(totalgift), documentNo, decfor1.format(flatdisval), m_discountschema_id, m_discountschemabreak_id, m_pricelist_id);
            }while(data.moveToNext());
        }

        if (result) {
            if(productbonusflag) {
                CreateAlert(m_pro_id, totalgift);
            }
            loadproductlist();
        }else{
            toastMessage("This product is added already");
            productspinner.setSelection(0);
        }
    }

    public int getProductDiscount(String selecteproductID){
        Cursor cursor1 = mDatabaseHelper.getAllDiscountSchemaforproduct(selecteproductID);
        int retVal = 0;

        if(cursor1.moveToFirst()){
            do{
                String discounttype = cursor1.getString(7);
                String isquantitybased = cursor1.getString(8);
                String ismixed = cursor1.getString(9);

                if (discounttype.equals("B")){
                    if (isquantitybased.equals("N") && ismixed.equals("N")) {
                        retVal=100;
                    } else if (isquantitybased.equals("N") && ismixed.equals("Y")) {
                        retVal=101;
                    } else if (isquantitybased.equals("Y") && ismixed.equals("N")) {
                        retVal=110;
                    } else if (isquantitybased.equals("Y") && ismixed.equals("Y")) {
                        retVal=111;
                    }
                }
            }while(cursor1.moveToNext());
        }
        return retVal;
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
    public double getTotalwithoutfdpbdiscount() {
        double total=0.0;

        for(int i=0;i<productListModalArrayList.size();i++) {
            String Bonus = productListModalArrayList.get(i).getBonus();
            String flat = productListModalArrayList.get(i).getFlat_discount();
           // if(Bonus.equals("0") && flat.equals("0.000")){
                total=total+productListModalArrayList.get(i).getTotalprice();
         //   }else{
           //     continue;
          //  }
        }
        return total;
    }
    public void SubmitOrder(){
        submit_order.setOnClickListener(new View.OnClickListener() {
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
                    String m_pricelist_id = data.getString(21);
                    result = mDatabaseHelper.insertIntoSalesOrderHeader(documentNo,bpid, custname,custcode,custaddress, remarks,deliver_date, ad_user_id, date_order, paymenttype, m_warehouse_id, m_pricelist_id);

                    if (result) {
                        AsyncSendToServerOrder task = new AsyncSendToServerOrder();
                        task.execute();
                    }else{
                        toastMessage("Something is wrong");
                    }
                }
            }
        });
    }
    private final class AsyncSendToServerOrder extends AsyncTask<String,String,String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... strings) {
            String result = "", ss = "",docno="" ,  cus_name ="" ,cus_id ="", customer_code = "", customer_address ="",
                    remarks ="", delivery_date ="", date_order = "", iscash = "", m_pricelist_id="";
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
                    iscash = dataorder.getString(10);
                    m_pricelist_id = dataorder.getString(12);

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
                    headerLines.add(iscash);
                    headerLines.add(m_warehouse_id);
                    headerLines.add(m_pricelist_id);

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
                        Double qty = dataorderLine.getDouble(11);
                        Double totalpricevat = dataorderLine.getDouble(15);
                        String bonusqty = dataorderLine.getString(16);
                        String documentno = dataorderLine.getString(17);
                        String flat_discval = dataorderLine.getString(18);
                        String m_discount_id = dataorderLine.getString(19);
                        String m_discountbreak_id = dataorderLine.getString(20);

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
                        orderLines.add(m_discount_id);
                        orderLines.add(m_discountbreak_id);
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
            pd = new ProgressDialog(NewCreateOrder.this);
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
                    toastMessage("Order is sent to server");
                    Intent intent = new Intent(NewCreateOrder.this, Home.class);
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
    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder1 = new AlertDialog.Builder(NewCreateOrder.this);
        builder1.setMessage("This order is not saved. Do you want to cancel this order?");
        builder1.setCancelable(true);

        builder1.setPositiveButton(
                "Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        mDatabaseHelper.deleteSalesOrderLineDocno(documentNo);
                        Intent intent = new Intent(NewCreateOrder.this, AllCustomersForOrder.class);
                        startActivity(intent);
                    }
                });

        builder1.setNegativeButton(
                "No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
    }
}
