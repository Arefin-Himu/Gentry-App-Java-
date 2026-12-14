package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_client_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.c_bpartner_id;
import static com.sysnova.gentrypharmaapp.Activity.Login.org_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class DBSyncOption extends AppCompatActivity {

    TextView sync_all, sync_cust, sync_doc, sync_pro;
    DatabaseHelper databaseHelper;
    String today;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dbsync_option);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        sync_all = findViewById(R.id.sync_all);
        sync_doc = findViewById(R.id.sync_doctor_text);
        sync_cust = findViewById(R.id.sync_customer_text);
        sync_pro = findViewById(R.id.sync_product_text);
        databaseHelper = new DatabaseHelper(this);
        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        sync_all.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DBSyncOption.this, DBSyncActivity.class);
                startActivity(intent);
            }
        });

        sync_cust.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                customerSync();
            }
        });

        sync_doc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doctorsync();
            }
        });

        sync_pro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ProductSync();
            }
        });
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
            pd = new ProgressDialog(DBSyncOption.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Products are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Product Sync Successful")) {
                pd.cancel();
                toastMessage("Products Are Loaded Successfully");
            } else {
                pd.cancel();
                toastMessage("Products Loading Failed");
            }
        }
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
        String product ="",M_Product_ID="", pro_value="", pro_name="", pricestd="", M_Product_Category_ID="", c_uom_id="", sku="", tax="", res = "", unitName = "", avlQty = "", vat= "", m_pricelist_id="";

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
            list.add(new BasicNameValuePair("ad_client_id", String.valueOf(ad_client_id)));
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
                m_pricelist_id = ((String) line.get(10));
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

    public void doctorsync(){
        AsyncDoctor task = new AsyncDoctor();
        task.execute();
    }

    private final class AsyncDoctor extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = doctor();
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

            pd = new ProgressDialog(DBSyncOption.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Doctors are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Doctor Sync Successful")) {
                pd.cancel();
                toastMessage("Doctors Are Loaded Successfully");
            } else {
                pd.cancel();
                toastMessage("Doctors Loading Failed");
            }
        }
    }

    private String doctor() {

        String res = "";

        try {
            databaseHelper.deleteDoctors();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }

        res = FetchDoctorsFromServer();

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }

        return res;
    }

    public String FetchDoctorsFromServer() {

        boolean result = false;
        String user_id = "",t_doctorinfo_id="", name="", degreename="" , designation="", noofpatient="" , phone="" , sex="", speciality="",
                division="" , district="" , thana="" , noofrx="" , noofplancall="", res = "";
        try {
            HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "doctor"));
            list.add(new BasicNameValuePair("ad_user_id", String.valueOf(ad_user_id)));
            list.add(new BasicNameValuePair("org_id", String.valueOf(1000000)));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);
            System.out.println("Doctor Response****************" + s);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Doctor  Not Foundd";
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
                user_id = ((String) line.get(0));
                t_doctorinfo_id = (String) line.get(1);
                name = ((String) line.get(2));
                degreename = ((String) line.get(3));
                designation = ((String) line.get(4));
                noofpatient = ((String) line.get(5));
                phone = ((String) line.get(6));
                sex = ((String) line.get(7));
                division = ((String) line.get(8));
                district = ((String) line.get(8));
                thana = ((String) line.get(8));
                noofrx = ((String) line.get(8));
                noofplancall = ((String) line.get(8));

                result = databaseHelper.insertIntoDoctor(ad_user_id , t_doctorinfo_id, name, degreename, designation,
                        noofpatient,  phone, sex,  speciality, division,
                        district,  thana,  noofrx,  noofplancall);
            }

            if (result) {
                res = "Doctor Sync Successful";
            }
        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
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
            pd = new ProgressDialog(DBSyncOption.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Customers are loading ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (result.equals("Customer Sync Successful")) {
                pd.cancel();
                toastMessage("Customers Are Loaded Successfully");
            } else {
                pd.cancel();
                toastMessage("Customers Loading Failed");
            }
        }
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
            list.add(new BasicNameValuePair("c_bpartner_id", String.valueOf(ad_user_id)));   //for silco
            list.add(new BasicNameValuePair("org_id", String.valueOf(1000000)));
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
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(DBSyncOption.this, Home.class);
        startActivity(intent);
    }

}