package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_client_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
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
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class DBSyncActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;
    TextView product_loadtxt, customer_loadtxt, tdayorder_loadtxt, targetextvw, tcollectiontxt, toptentextvw,
            netsalestxtvw, duessynctextvw;
    ImageView product_loadimg, customer_loadimg, tdayorder_loadimg, targetimgvw, tcollectionimgvw, toptenimgvw,
            netsalesimgvw, duesimgvw;
    String today, userid, employeename, pass, orgname, org_id, c_bpartner_id,address1, design, region, area ,territory,
            period, C_SalesRegion_ID,  tdaysorder,  t_collection, topAmount,grandamt, totalorder, totalbpartner,
            stc, credit, cash, todays_collection, weekly_collection, target, todaysamt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dbsync);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        databaseHelper = new DatabaseHelper(this);
        product_loadtxt = findViewById(R.id.products_sync_text);
        product_loadimg = findViewById(R.id.products_sync_img);
        customer_loadtxt = findViewById(R.id.customer_sync_text);
        customer_loadimg = findViewById(R.id.customer_sync_img);
        tdayorder_loadtxt = findViewById(R.id.tdayorder_sync_text);
        tdayorder_loadimg = findViewById(R.id.tdayorder_sync_img);
        targetextvw = findViewById(R.id.target_sync_text);
        targetimgvw = findViewById(R.id.taget_sync_img);
        tcollectiontxt = findViewById(R.id.tcollection_sync_text);
        tcollectionimgvw = findViewById(R.id.tcollection_sync_img);
        toptentextvw = findViewById(R.id.topten_sync_text);
        toptenimgvw = findViewById(R.id.topten_sync_img);
        netsalestxtvw = findViewById(R.id.netsales_sync_text);
        netsalesimgvw = findViewById(R.id.netsales_sync_img);
        duessynctextvw = findViewById(R.id.dues_sync_text);
        duesimgvw = findViewById(R.id.dues_sync_img);

        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        GetValues();
    }
    public void GetValues(){
        Cursor data = databaseHelper.getEmployee(ad_user_id);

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
                region = data.getString(12);
                area = data.getString(13);
                territory = data.getString(14);
                // FIX: period was overwritten with the hard-coded id "1000084" (Dec-25), so the
                // target was always 0. Keep the current period name from login (e.g. "Dec-26").
                period = data.getString(15);
                C_SalesRegion_ID = data.getString(16);

            }while(data.moveToNext());
        }

        GetTarget();
    }

    private static final String DUES_PREFS = "duesPrefs";
    private static final String DUES_KEY = "totalDuesFor";

    // Territory and month that the stored Total Dues belongs to, e.g. "1000032|Dec-26".
    private String duesKey() {
        return C_SalesRegion_ID + "|" + period;
    }

    public void GetTarget(){
        AsyncTarget task = new AsyncTarget();
        task.execute();
    }

    public void ProductSync(){
        AsyncProduct task = new AsyncProduct();
        task.execute();
    }

    private final class AsyncProduct extends AsyncTask<String, String, String> {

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

            product_loadtxt.setVisibility(View.VISIBLE);
            product_loadimg.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Product Sync Successful")) {
                product_loadtxt.setText("Products Are Loaded Successfully");
                product_loadtxt.setTextColor(Color.parseColor("#00897B"));
                product_loadimg.setImageResource(R.drawable.right);
            } else {
                product_loadtxt.setText("Products Loading Failed");
                product_loadtxt.setTextColor(Color.parseColor("#F44336"));
                product_loadimg.setImageResource(R.drawable.close);
            }
            customerSync();
        }
    }

    public void toptensync(){
        AsyncTopTen task = new AsyncTopTen();
        task.execute();
    }

    public void netsalesync(){
        AsyncNetSales task = new AsyncNetSales();
        task.execute();
    }

    public void todayscollectionsync(){
        AsyncTodayscollection task = new AsyncTodayscollection();
        task.execute();
    }

    public void weeklycollectionsync(){
        AsyncWeeklyCollection task = new AsyncWeeklyCollection();
        task.execute();
    }

    private final class AsyncTopTen extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = topten();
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

            toptentextvw.setVisibility(View.VISIBLE);
            toptenimgvw.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Topten Sync Successful")) {
                toptentextvw.setText("Topten Amount is Loaded Successfully");
                toptentextvw.setTextColor(Color.parseColor("#00897B"));
                toptenimgvw.setImageResource(R.drawable.right);
            } else {
                toptentextvw.setText("Topten Amount Sync failed");
                toptentextvw.setTextColor(Color.parseColor("#F44336"));
                toptenimgvw.setImageResource(R.drawable.close);
            }
            netsalesync();
        }
    }

    private final class AsyncNetSales extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res = false;

            databaseHelper.deleteNetSales();

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "netsales"));
                list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(c_bpartner_id)));
                list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "NetSales Not Foundd";
                    return result;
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
                    grandamt = ((String) line.get(0));
                    totalorder= ((String) line.get(1));
                    totalbpartner = ((String) line.get(2));
                    stc =  ((String) line.get(3));
                    credit = ((String) line.get(4));
                    cash = ((String) line.get(5));

                    res = databaseHelper.insertIntoNetSales(grandamt, totalorder,totalbpartner, stc, credit, cash);
                }

                if (res) {
                    result = "NetSales Sync Successful";
                }else{
                    result = "NetSales Sync failed";
                }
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

            netsalestxtvw.setVisibility(View.VISIBLE);
            netsalesimgvw.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("NetSales Sync Successful")) {
                netsalestxtvw.setText("NetSales Amount is Loaded Successfully");
                netsalestxtvw.setTextColor(Color.parseColor("#00897B"));
                netsalesimgvw.setImageResource(R.drawable.right);
            } else {
                netsalestxtvw.setText("NetSales Amount Sync failed");
                netsalestxtvw.setTextColor(Color.parseColor("#F44336"));
                netsalesimgvw.setImageResource(R.drawable.close);
            }

            todayscollectionsync();
        }
    }

    private final class AsyncTodayscollection extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res = false;

            databaseHelper.deleteTodaysCollection();

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "todayscollection"));
                list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(c_bpartner_id)));
                list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "todayscollection Not Foundd";
                    return result;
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
                    todays_collection = ((String) line.get(0));

                    res = databaseHelper.insertIntoTodaysCollection(todays_collection);
                }

                if (res) {
                    result = "todayscollection Sync Successful";
                }else{
                    result = "todayscollection Sync failed";
                }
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
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("todayscollection Sync Successful")) {
            } else {
            }

            LocalDate today = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                today = LocalDate.now();

                Cursor w_coll = databaseHelper.getTotalWeeklyCollection();

                boolean hasData = false;

                if (w_coll != null && w_coll.moveToFirst()) {
                    hasData = true;
                }

                // FIX: the stored Total Dues was kept when another user logged in on the same
                // phone, or when a new month began and the app was not opened on the 1st.
                // Fetch it again when the territory or the month differs from the stored one.
                String storedDuesKey = getSharedPreferences(DUES_PREFS, MODE_PRIVATE).getString(DUES_KEY, "");
                boolean sameTerritoryAndMonth = storedDuesKey.equals(duesKey());

                if (today.getDayOfMonth() == 1 || !hasData || !sameTerritoryAndMonth) {
                    weeklycollectionsync();
                }else{
                    finish();
                    Intent activityintent = new Intent(DBSyncActivity.this, Home.class);
                    startActivity(activityintent);
                }
            }

        }
    }

    private final class AsyncWeeklyCollection extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res = false;

            databaseHelper.deleteWeeklyCollection();

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "opening"));
                // The fixed server ignores this value and uses the current period itself.
                // A numeric id is still sent so a server without the fix keeps answering as before.
                list.add(new BasicNameValuePair("period", "1000084"));
                list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Opening Not Foundd";
                    return result;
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
                    weekly_collection = ((String) line.get(0));

                    res = databaseHelper.insertIntoWeeklyCollection(weekly_collection);
                }

                if (res) {
                    result = "opening Sync Successful";
                    // Remember which territory and month this Total Dues belongs to.
                    getSharedPreferences(DUES_PREFS, MODE_PRIVATE).edit().putString(DUES_KEY, duesKey()).apply();
                }else{
                    result = "opening Sync failed";
                }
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

            duessynctextvw.setVisibility(View.VISIBLE);
            duesimgvw.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("opening Sync Successful")) {
                duessynctextvw.setText("Total Dues amount is Loaded Successfully");
                duessynctextvw.setTextColor(Color.parseColor("#00897B"));
                duesimgvw.setImageResource(R.drawable.right);
            } else {
                duessynctextvw.setText("opening Sync failed");
                duessynctextvw.setTextColor(Color.parseColor("#F44336"));
                duesimgvw.setImageResource(R.drawable.close);
            }

            finish();
            Intent activityintent = new Intent(DBSyncActivity.this, Home.class);
            startActivity(activityintent);
        }
    }

    public void customerSync(){
        AsyncCustomer task = new AsyncCustomer();
        task.execute();
    }

    private final class AsyncCustomer extends AsyncTask<String, String, String> {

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

            customer_loadtxt.setVisibility(View.VISIBLE);
            customer_loadimg.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Customer Sync Successful")) {
                customer_loadtxt.setText("Customers Are Loaded Successfully");
                customer_loadtxt.setTextColor(Color.parseColor("#00897B"));
                customer_loadimg.setImageResource(R.drawable.right);
            } else {
                customer_loadtxt.setText("Customers Loading Failed");
                customer_loadtxt.setTextColor(Color.parseColor("#F44336"));
                customer_loadimg.setImageResource(R.drawable.close);
            }
            GetTodaysOrderDeatil();
        }
    }

    public void GetTodaysOrderDeatil(){
        AsyncTOrder task = new AsyncTOrder();
        task.execute();
    }

    private final class AsyncTOrder extends AsyncTask<String, String, String> {
        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            boolean res=false;

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "todaysorder"));
                list.add(new BasicNameValuePair("ad_user_id", ad_user_id));
                list.add(new BasicNameValuePair("today", today));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Order  Not Foundd";
                    return result;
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
                    tdaysorder = ((String) line.get(0));
                    todaysamt = ((String) line.get(1));

                    res = databaseHelper.insertIntoTodaysOrder(tdaysorder, todaysamt);
                }
                if(res){
                    result = "Todays Order Sync Successful";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
         //   tdayorder_loadtxt.setVisibility(View.VISIBLE);
          //  tdayorder_loadimg.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if(result.equals("Todays Order Sync Successful")){
                tdayorder_loadtxt.setText("Orders are Loaded Successfully");
                tdayorder_loadtxt.setTextColor(Color.parseColor("#00897B"));
                tdayorder_loadimg.setImageResource(R.drawable.right);
            } else {
                tdayorder_loadtxt.setText("Orders Loading Failed");
                tdayorder_loadtxt.setTextColor(Color.parseColor("#F44336"));
                tdayorder_loadimg.setImageResource(R.drawable.close);
            }

            totalcollection();

        }
    }

    public void totalcollection(){
        AsyncTotalCollection task = new AsyncTotalCollection();
        task.execute();
    }

    private final class AsyncTotalCollection extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            boolean res = false;

            databaseHelper.deleteTotalCollection();

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "totalcollection"));
                list.add(new BasicNameValuePair("c_bpartner_id", c_bpartner_id));
                list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));

                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Total Collection Not Foundd";
                    return result;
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
                    t_collection = ((String) line.get(0));

                    res = databaseHelper.insertIntoTotalCollection(t_collection);
                }

                if (res) {
                    result = "Total Collection Sync Successful";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            tcollectiontxt.setVisibility(View.VISIBLE);
            tcollectionimgvw.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Total Collection Sync Successful")) {
                tcollectiontxt.setText("Total Collection Sync Successful");
                tcollectiontxt.setTextColor(Color.parseColor("#00897B"));
                tcollectionimgvw.setImageResource(R.drawable.right);
            } else {
                tcollectiontxt.setText("Total Collection Loading Failed");
                tcollectiontxt.setTextColor(Color.parseColor("#F44336"));
                tcollectionimgvw.setImageResource(R.drawable.close);
            }

            toptensync();
        }
    }

    private String discountschema() {

        String res = "";

        try {
            databaseHelper.deleteDiscountSchema();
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

    private String topten() {

        String res = "";

        try {
            databaseHelper.deleteTopTen();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchtoptenFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }

    private String customer() {

        String res = "";

        try {
            databaseHelper.deleteCustomers();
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

    private String DBSYNC() {

        String res = "";

        try {
            databaseHelper.deleteProducts();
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

                result = databaseHelper.insertIntoProduct(product, M_Product_ID, pro_value, pro_name, pricestd, M_Product_Category_ID, c_uom_id, sku, tax, vat, m_pricelist_id, qtyonhand);
            }

            if (result) {
                res = "Product Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }

    public String FetchDiscountSchemaFromServer() {

        boolean result = false;
        String  discount_category ="" , m_discountschema_id ="" , discountschema_name ="" ,
                validfrom ="" ,validto = "",  discounttype= "",  isquantitybased= "" , ismixed= "",maxvalue= "",
                minvalue= "",discountschema_type = "", m_discountschemabreak_id= "",
                m_product_id= "", breakvalue = "", breakdiscount= "", freeqty= "", seqno = "",res = "";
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

                result = databaseHelper.insertIntoDiscountSchema(discount_category, m_discountschema_id, discountschema_type,discountschema_name, validfrom, validto,discounttype, isquantitybased, ismixed, maxvalue, minvalue, m_discountschemabreak_id, m_product_id, breakvalue,breakdiscount, freeqty, seqno);
            }

            if (result) {
                res = "Discount Schema Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }

    public String FetchtoptenFromServer() {

        boolean result = false;
        String res = "";
        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "topten"));
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(c_bpartner_id)));
            list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);

            // FIX: an empty answer means the territory has no Top Ten sales yet this month
            // (the server query returns no row). That is an amount of 0, not a sync failure.
            if (s.trim().isEmpty()) {
                if (databaseHelper.insertIntoTopTen("0")) {
                    return "Topten Sync Successful";
                }
                return "Topten Sync failed";
            }

            if (!s.startsWith("[")) {
                res = "TopTen  Not Foundd";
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
                topAmount = ((String) line.get(0));

                result = databaseHelper.insertIntoTopTen(topAmount);
            }

            if (result) {
                res = "Topten Sync Successful";
            }else{
                res = "Topten Sync failed";
            }
        } catch (Exception e) {
            res = e.getMessage();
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

                result = databaseHelper.insertIntoCustomer(customer_id,customer,code,customer_phone, customer_address , contact_person , due, c_bpartner_id, c_bp_group_id);
            }

            if (result) {
                res = "Customer Sync Successful";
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

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private final class AsyncTarget extends AsyncTask<String, String, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res=false;

            try{
                databaseHelper.deleteTarget();
            }catch (Exception e){
                System.out.println(e.toString());
            }

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "target"));
                list.add(new BasicNameValuePair("period", period));
                list.add(new BasicNameValuePair("C_SalesRegion_ID", C_SalesRegion_ID));
                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "target  Not Foundd";
                    return result;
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
                    target = ((String) line.get(0));

                    res = databaseHelper.insertIntoTarget(target);
                }

                if(res){
                    result = "target Sync Successful";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            targetextvw.setVisibility(View.VISIBLE);
            targetimgvw.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if(result.equals("target Sync Successful")){
                targetextvw.setText("Target is Loaded Successfully");
                targetextvw.setTextColor(Color.parseColor("#00897B"));
                targetimgvw.setImageResource(R.drawable.right);
            } else {
                targetextvw.setText("Target Loading Failed");
                targetextvw.setTextColor(Color.parseColor("#F44336"));
                targetimgvw.setImageResource(R.drawable.close);
            }
            ProductSync();
        }
    }
}