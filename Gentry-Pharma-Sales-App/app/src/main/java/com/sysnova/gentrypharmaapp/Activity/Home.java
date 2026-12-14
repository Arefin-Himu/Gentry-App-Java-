package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_client_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.R;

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
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class Home extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    TextView namevw, addressvw,rgntxtvw, areatxtvw, trttxtvw, prdtxtvw, targettxtvw, tdays_ordervw, tdays_amtvw, top_tenvw,
            top_tenpervw, noofcustvw, t_salesvw, stc_salesvw, credit_salesvw, cash_salesvw, today_collectionvw,
            total_collectionvw,total_duesvw, progresstext, collachprogresstext;
    ImageView attendance_btn, placeorder_btn, dbsync_btn, customer_btn, doctor_btn, products_btn, order_details,
            apprvorder_btn, twwp_btn, workshed_btn, leave_btn, plancall_btn, calldoctor_btn, rx_btn, customer_enlist_btn,
            call_btn, doctorlist_btn, saved_order_btn, logoutbtn;
    String today, userid, employeename, pass, orgname, org_id, c_bpartner_id,address1, design, region, area ,territory, period, C_SalesRegion_ID,
            tdaysorder, todaysamt, t_customer_amt, t_collection="0.0", toptenamount="0.0", netsalesamt = "0.0", totalbpartner, stc="0.0",
            credit="0.0", cash="0.0",  tod_collection="0.0", w_collection="0.0";
    ProgressBar SalesAchieveBar, collectionachiBar;
    final DecimalFormat decfor = new DecimalFormat("0");
    Double target=0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);

        namevw = (TextView) findViewById(R.id.name_textvw);
        addressvw = (TextView) findViewById(R.id.address_textvw);
        attendance_btn = (ImageView) findViewById(R.id.attendace_imgbtn);
        placeorder_btn = (ImageView)findViewById(R.id.placeorder_imgbtn);
        dbsync_btn = (ImageView)findViewById(R.id.dbsync_imgbtn);
        customer_btn = (ImageView)findViewById(R.id.customers_imgbtn);
        doctor_btn = (ImageView)findViewById(R.id.doctor_enlist_btn);
        products_btn = (ImageView)findViewById(R.id.product_imgbtn);
        order_details = (ImageView)findViewById(R.id.order_details_imgbtn);
        apprvorder_btn = (ImageView)findViewById(R.id.apprvorder_imgbtn);
        twwp_btn = findViewById(R.id.twwp_imgbtn);
        workshed_btn = findViewById(R.id.worksched_imgbtn);
        leave_btn = findViewById(R.id.leave_imgbtn);
        plancall_btn = findViewById(R.id.plan_call_imgbtn);
        calldoctor_btn = findViewById(R.id.call_doctor_imgbtn);
        rx_btn = findViewById(R.id.prescription_btn);
        customer_enlist_btn = findViewById(R.id.customer_enlist_btn);
        call_btn = findViewById(R.id.loudspeaker_btn);
        doctorlist_btn = findViewById(R.id.doctor_imgbtn);
        rgntxtvw = findViewById(R.id.region_textvw);
        areatxtvw = findViewById(R.id.area_textvw);
        trttxtvw = findViewById(R.id.territory_textvw);
        prdtxtvw = findViewById(R.id.period_textvw);
        targettxtvw = findViewById(R.id.target_textvw);
        tdays_ordervw = findViewById(R.id.tdays_order);
        tdays_amtvw = findViewById(R.id.tdays_amt);
        top_tenvw = findViewById(R.id.top_ten);
        top_tenpervw = findViewById(R.id.top_tenper);
        noofcustvw = findViewById(R.id.noofcust);
        t_salesvw = findViewById(R.id.t_sales);
        stc_salesvw = findViewById(R.id.stc_sales);
        credit_salesvw = findViewById(R.id.credit_sales);
        cash_salesvw = findViewById(R.id.cash_sales);
        today_collectionvw = findViewById(R.id.today_collection);
    //    weekly_collectionvw = findViewById(R.id.weekly_collection);
        total_duesvw = findViewById(R.id.total_dues);
        total_collectionvw = findViewById(R.id.total_collection);
        SalesAchieveBar = findViewById(R.id.salesachi);
        collectionachiBar = findViewById(R.id.collectionachi);
        progresstext = findViewById(R.id.progressText);
        collachprogresstext = findViewById(R.id.collectionaachiprogressText);
        saved_order_btn = findViewById(R.id.saved_order_imgbtn);
        logoutbtn = findViewById(R.id.logout_btn);
        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        SetValues();
        GetTarget();
    //    getTotalCustomerAmount();
        GetTodaysOrderDeatil();
        GetTotalCollection();
        GetTopTen();
        GetNetSales();
        ClickOnAttendanceBtn();
        ClickOnLogoutBtn();
        ClickOnPlaceOrderBtn();
        ClickOnDBSyncBtn();
        ClickOnCustomerBtn();
        ClickOnDoctorBtn();
        ClickonProductsBtn();
        ClickonSavedOrderBtn();
        ClickOnApproveOrder();
        ClickOnTwwpBtn();
        ClickOnWorkScheduleBtn();
        ClickOnLeaveBtn();
        ClickOnPlanCallBtn();
        ClickOnCallDoctorBtn();
        ClickOnRxBtn();
        ClickOnCustomerEnlistBtn();
        ClickOnCallBtn();
        ClickOnTradeOfferBtn();
        ClickOnDoctorListBtn();
        ClickonOrderHistoryBtn();
    }

    public void getTotalCustomerAmount(){
        Cursor totalcustomer = mDatabaseHelper.gettotalCustomers(c_bpartner_id);

        if (totalcustomer.moveToNext()) {
            t_customer_amt = totalcustomer.getString(0);
        }

        noofcustvw.setText(t_customer_amt);
    }

    public void ClickOnApproveOrder(){
        apprvorder_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, ListOfApproveOrders.class);
                startActivity(intent);
            }
        });
    }
    public void ClickonSavedOrderBtn(){
        saved_order_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             //   toastMessage("Order Details Button Clicked");
                Intent intent = new Intent(Home.this, SavedOrders.class);
                startActivity(intent);
            }
        });
    }

    public void ClickonOrderHistoryBtn(){
        order_details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
  //              toastMessage("Order History Button Clicked");
                Intent intent = new Intent(Home.this, OrderHisotry.class);
                startActivity(intent);
            }
        });
    }

    public void ClickonProductsBtn(){
        products_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, Products.class);
                startActivity(intent);
            }
        });
    }

    public void ClickOnDoctorBtn(){
        doctor_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Intent intent = new Intent(Home.this, Doctors.class);
                Intent intent = new Intent(Home.this, AddDoctor.class);
                startActivity(intent);
            }
        });
    }

    public void ClickOnCustomerBtn(){
        customer_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, Customers.class);
                startActivity(intent);
            }
        });
    }

    public void ClickOnDBSyncBtn(){
        dbsync_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, DBSyncOption.class);
                startActivity(intent);
            }
        });
    }

    public void ClickOnPlaceOrderBtn(){
        placeorder_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductSync();

            }
        });
    }

    public void ClickOnAttendanceBtn(){
        attendance_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnLogoutBtn(){
        logoutbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, Login.class);
                intent.putExtra("isloggedout",true);
                startActivity(intent);
            }
        });
    }

    public void ClickOnTwwpBtn(){
        twwp_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnWorkScheduleBtn(){
        workshed_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnLeaveBtn(){
        leave_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnPlanCallBtn(){
        plancall_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnCallDoctorBtn(){
        calldoctor_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //toastMessage("Coming Soon...");
                Intent intent = new Intent(Home.this, MapActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(Home.this, Login.class);
        startActivity(intent);
    }

    public void ClickOnRxBtn(){
        rx_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, AddRx.class);
                startActivity(intent);
            }
        });
    }
    public void ClickOnCustomerEnlistBtn(){
        customer_enlist_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, AddCustomer.class);
                startActivity(intent);
            }
        });
    }
    public void ClickOnCallBtn(){
        call_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }
    public void ClickOnTradeOfferBtn(){
        call_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Coming Soon...");
            }
        });
    }

    public void ClickOnDoctorListBtn(){
        doctorlist_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //    toastMessage("Campaign Button Clicked");
                Intent intent = new Intent(Home.this, Doctors.class);
                startActivity(intent);
            }
        });
    }
    public void SetValues(){
        Cursor data = mDatabaseHelper.getEmployee(ad_user_id);

        if(data.moveToFirst()){
            do{
                userid = data.getString(2);
                employeename = data.getString(3);
                pass = data.getString(4);
                orgname = data.getString(5);
                org_id = data.getString(6);
                c_bpartner_id = data.getString(7);
                address1 = data.getString(8);
                design = data.getString(10);
                territory = data.getString(12);
                area = data.getString(13);
                region = data.getString(14);
                period = data.getString(15);
                C_SalesRegion_ID = data.getString(16);

            }while(data.moveToNext());
        }

        namevw.setText(employeename);
        addressvw.setText("Designation : " +design);
        rgntxtvw.setText("Region : " +region);
        areatxtvw.setText("Area : " +area);
        trttxtvw.setText("Territory : " +territory);
        prdtxtvw.setText(period);
    }
    public void GetTarget(){
        Cursor data = mDatabaseHelper.getTarget();

        if(data.moveToFirst()){
            do{
                target = Double.parseDouble(data.getString(0));
            }while(data.moveToNext());
        }
        targettxtvw.setText(decfor.format(target));
    }

    public void GetTodaysOrderDeatil(){
        Cursor data = mDatabaseHelper.getTodaysOrder();

        if(data.moveToFirst()){
            do{
                tdaysorder = data.getString(0);
                todaysamt = data.getString(1);
            }while(data.moveToNext());
        }
        tdays_ordervw.setText(tdaysorder);
        tdays_amtvw.setText(decfor.format(Double.parseDouble(todaysamt)));
    }

    public void GetTotalCollection(){
        Cursor data = mDatabaseHelper.getTotalCollection();

        if(data.moveToFirst()){
            do{
                t_collection = data.getString(0);
            }while(data.moveToNext());
        }
        total_collectionvw.setText(decfor.format(Double.parseDouble(t_collection)));

        Cursor t_coll = mDatabaseHelper.getTodaysCollection();

        if(t_coll.moveToFirst()){
            do{
                tod_collection = t_coll.getString(0);
            }while(t_coll.moveToNext());
        }
        today_collectionvw.setText(decfor.format(Double.parseDouble(tod_collection)));

        Double collection_achvment = 0.0;
        // FIX: guard against target = 0 (divide by zero showed 0% or a wrong value like -1%)
        if(!t_collection.equals("") && target != 0){
            collection_achvment = Double.parseDouble(t_collection)/target*100;
        }else{
            collection_achvment = 0.0;
        }
        collectionachiBar.setMax(100);
        collectionachiBar.setProgress((int) Math.round(collection_achvment));
        collachprogresstext.setText(String.valueOf((int) Math.round(collection_achvment))+"%");
    }

    public void GetTopTen(){
        Cursor data = mDatabaseHelper.getTopTen();

        if(data.moveToFirst()){
            do{
                toptenamount = data.getString(0);
            }while(data.moveToNext());
        }
        top_tenvw.setText(decfor.format(Double.parseDouble(toptenamount)));


    }

    public void GetNetSales(){
        Cursor data = mDatabaseHelper.getNetSales();

        if(data.moveToFirst()){
            do{
                netsalesamt = data.getString(0);
                totalbpartner = data.getString(2);
                stc = data.getString(3);
                credit = data.getString(4);
                cash = data.getString(5);
            }while(data.moveToNext());
        }
        t_salesvw.setText(decfor.format(Double.parseDouble(netsalesamt)));
        noofcustvw.setText(totalbpartner);
        stc_salesvw.setText(decfor.format(Double.parseDouble(stc)));
        credit_salesvw.setText(decfor.format(Double.parseDouble(credit)));
        cash_salesvw.setText(decfor.format(Double.parseDouble(cash)));

        Double sales_achvment = 0.0;
        // FIX: guard against target = 0 (divide by zero)
        if(!netsalesamt.equals("") && target != 0){
            sales_achvment = Double.parseDouble(netsalesamt)/target*100;
        }else{
            sales_achvment = 0.0;
        }
        SalesAchieveBar.setMax(100);
        SalesAchieveBar.setProgress((int) Math.round(sales_achvment));
        progresstext.setText(String.valueOf((int) Math.round(sales_achvment))+"%");

        Double toptenpercentage = 0.0;

        // FIX: guard against net sales = 0 (divide by zero)
        if(!netsalesamt.equals("") && !toptenamount.equals("") && Double.parseDouble(netsalesamt) != 0){
            toptenpercentage = Double.parseDouble(toptenamount)/Double.parseDouble(netsalesamt)*100;
        }else{
            toptenpercentage = 0.0;
        }

        top_tenpervw.setText(String.valueOf((int)Math.round(toptenpercentage))+"%");

        Cursor w_coll = mDatabaseHelper.getTotalWeeklyCollection();

        if(w_coll.moveToFirst()){
            do{
                w_collection = w_coll.getString(0);
            }while(w_coll.moveToNext());
        }

        Double totaldues = Double.parseDouble(w_collection) - Double.parseDouble(t_collection) + Double.parseDouble(netsalesamt);

        if(totaldues<0){
            total_duesvw.setText("("+decfor.format(Math.abs(totaldues))+")");
        }else{
            total_duesvw.setText(decfor.format(totaldues));
        }
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    public void ProductSync(){
        AsyncProduct task = new AsyncProduct();
        task.execute();
    }

    private final class AsyncProduct extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = DBSYNC();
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
            pd = new ProgressDialog(Home.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Products are loading... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();

        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            customerSync();
        }
    }
    private String DBSYNC() {

        String res = "";

        try {
            mDatabaseHelper.deleteProducts();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchProductsFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }

    public String FetchProductsFromServer() {

        boolean result = false;
        String m_pricelist_id ="", product ="",M_Product_ID="", pro_value="", pro_name="", pricestd="", M_Product_Category_ID="", c_uom_id="", sku="", tax="", res = "", unitName = "", avlQty = "", vat= "";

        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "product"));
            list.add(new BasicNameValuePair("org_id", String.valueOf(org_id)));
            list.add(new BasicNameValuePair("ad_client_id", ad_client_id));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);
            System.out.println("Product Response****************" + s);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Product  Not Foundd";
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
                product = ((String) line.get(0));
                M_Product_ID = (String) line.get(1);
                pro_value = ((String) line.get(2));
                pro_name = ((String) line.get(3));
                pricestd = ((String) line.get(4));
                M_Product_Category_ID = ((String) line.get(5));
                c_uom_id = ((String) line.get(6));
                sku = ((String) line.get(7));
                tax = ((String) line.get(8));
                vat = ((String) line.get(9));
                m_pricelist_id =((String) line.get(10));
                String qtyonhand = ((String) line.get(11));

                result = mDatabaseHelper.insertIntoProduct(product, M_Product_ID, pro_value, pro_name, pricestd, M_Product_Category_ID, c_uom_id, sku, tax, vat, m_pricelist_id, qtyonhand);
            }

            if (result) {
                res = "Product Sync Successful";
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
        } catch (Exception e) {}
        return a;
    }
    public void customerSync(){
        AsyncCustomer task = new AsyncCustomer();
        task.execute();
    }

    private final class AsyncCustomer extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = customer();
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
            pd = new ProgressDialog(Home.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Customers are loading... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();
            if (result.equals("Customer Sync Successful")) {
                Intent intent = new Intent(Home.this, AllCustomersForOrder.class);
                startActivity(intent);
            } else {
                toastMessage("Customers Loading Failed");
            }
        }
    }
    private String customer() {

        String res = "";

        try {
            mDatabaseHelper.deleteCustomers();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchCustomersFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }
    public String FetchCustomersFromServer() {

        boolean result = false;
        String customer_id= "",customer= "", contact_person= "" , due= "", code= "", res = "", customer_phone= "", customer_address = "", c_bp_group_id;
        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "customer"));
            list.add(new BasicNameValuePair("today", String.valueOf(today)));
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(ad_user_id)));   //for gentry
            list.add(new BasicNameValuePair("org_id", String.valueOf(1000001)));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);
            System.out.println("Customer Response****************" + s);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Customer Not Foundd";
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
                customer_id = ((String) line.get(0));
                customer = (String) line.get(1);
                code = ((String) line.get(2));
                customer_phone = ((String) line.get(3));
                customer_address = ((String) line.get(4));
                contact_person = ((String) line.get(5));
                due = ((String) line.get(6));
                c_bp_group_id = ((String) line.get(7));

                result = mDatabaseHelper.insertIntoCustomer(customer_id,customer,code,customer_phone, customer_address , contact_person , due, c_bpartner_id, c_bp_group_id);
            }

            if (result) {
                res = "Customer Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }
}