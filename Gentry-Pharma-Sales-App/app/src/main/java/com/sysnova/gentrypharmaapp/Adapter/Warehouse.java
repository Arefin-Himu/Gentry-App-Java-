package com.sysnova.gentrypharmaapp.Adapter;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;

import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import android.widget.Toast;


import com.sysnova.gentrypharmaapp.Activity.NewCreateOrder;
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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class Warehouse extends AppCompatActivity {
    Button next_btn;
    RadioGroup paymentradiogroup;
    String bpid;
    String today;
    RadioButton radioButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warehouse);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        paymentradiogroup = (RadioGroup)findViewById(R.id.paymentgroup);
        next_btn = findViewById(R.id.next_btn);
        today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null) {
            bpid  = getIntent().getStringExtra("customer_id");
        }

        paymentradiogroup.clearCheck();

        paymentradiogroup.setOnCheckedChangeListener(
                new RadioGroup
                        .OnCheckedChangeListener() {
                    @Override

                    public void onCheckedChanged(RadioGroup group,
                                                 int checkedId) {
                        RadioButton radioButton = (RadioButton)group.findViewById(checkedId);
                    }
                });

        next_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedId = paymentradiogroup.getCheckedRadioButtonId();
                if (selectedId == -1) {
                    Toast.makeText(Warehouse.this, "Please Select Payment Type First!", Toast.LENGTH_SHORT).show();
                } else {
                    radioButton = (RadioButton) paymentradiogroup.findViewById(selectedId);

                    if(radioButton.getText().toString().equals("STC")){
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(new Date());
                        int day = calendar.get(Calendar.DAY_OF_MONTH);
                        if(day > 20) {
                            ShowAlert("Error", "STC orders not allowed after 20th of every month");
                            return;
                        } else{
                            loadSTCUndpaid();
                        }
                    }else if(radioButton.getText().toString().equals("Credit")){
                        CheckCreditValidity();
                    }else if(radioButton.getText().toString().equals("Cash")){
                        CheckCashValidity();
                    }else{
                        Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                        activityintent.putExtra("customer_id",bpid);
                        activityintent.putExtra("cashtype", radioButton.getText());
                        startActivity(activityintent);
                    }
                }
            }
        });
    }
    private void loadSTCUndpaid() {
        AsyncSTCUnpaid task = new AsyncSTCUnpaid();
        task.execute();
    }

    private void CheckCreditValidity() {
        AsyncCreditValidity task = new AsyncCreditValidity();
        task.execute();
    }

    private void CheckCashValidity() {
        AsyncCashValidity task = new AsyncCashValidity();
        task.execute();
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
    public void ShowAlert(String title,String msg){

        androidx.appcompat.app.AlertDialog.Builder dlgAlert  = new androidx.appcompat.app.AlertDialog.Builder(Warehouse.this);

        dlgAlert.setMessage(msg);
        dlgAlert.setTitle(title);
        dlgAlert.setIcon(R.drawable.pharma_logo);
        dlgAlert.setPositiveButton("OK", null);
        dlgAlert.setCancelable(true);
        dlgAlert.create().show();
    }

    private final class AsyncSTCUnpaid extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = FetchProductsFromServer();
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
            pd = new ProgressDialog(Warehouse.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Data is loading... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();
            if (!result.equals("")) {
                String c_invoice = result;

                if(!c_invoice.equals("0")) {
                    ShowAlert("Error", "Prev unpaid STC Invoice exists For Selected Sales Rep.");
                    return;
                }else{
                    Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                    activityintent.putExtra("customer_id",bpid);
                    activityintent.putExtra("cashtype", radioButton.getText());
                    startActivity(activityintent);
                }
            } else {
                ShowAlert("Error", "STC unpaid Invoice Sync Failed");
            }

        }
    }

    private final class AsyncCreditValidity extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = FetchCreditValidity();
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
            pd = new ProgressDialog(Warehouse.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Data is loading... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();
            if (!result.equals("")) {
                if(result.startsWith("Prev unpaid credit Invoice")){
                    ShowAlert("Error", result);
                }else{
                    Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                    activityintent.putExtra("customer_id",bpid);
                    activityintent.putExtra("cashtype", radioButton.getText());
                    startActivity(activityintent);
                }
            } else if(result.equals("CreditValidity Not Foundd")){
                ShowAlert("Error", "Credit unpaid Invoice Sync Failed");
            }else {
                Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                activityintent.putExtra("customer_id",bpid);
                activityintent.putExtra("cashtype", radioButton.getText());
                startActivity(activityintent);
            }
        }
    }

    private final class AsyncCashValidity extends AsyncTask<String, String, String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = FetchCashValidity();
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
            pd = new ProgressDialog(Warehouse.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Data is loading... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();
            if (!result.equals("")) {
                if(result.startsWith("Invoice ")){
                    ShowAlert("Error", result.replace("=", "\n"));
                }else{
                    Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                    activityintent.putExtra("customer_id",bpid);
                    activityintent.putExtra("cashtype", radioButton.getText());
                    startActivity(activityintent);
                }
            } else if(result.equals("Cash Validity Not Foundd")){
                ShowAlert("Error", "Credit unpaid Invoice Sync Failed");
            }else {
                Intent activityintent = new Intent(Warehouse.this, NewCreateOrder.class);
                activityintent.putExtra("customer_id",bpid);
                activityintent.putExtra("cashtype", radioButton.getText());
                startActivity(activityintent);
            }

        }
    }

    public String FetchProductsFromServer() {

        boolean result = false;
        String res = "", c_in_id="";
        HttpURLConnection con = null;

        try {
            con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "stcunpaid"));
            list.add(new BasicNameValuePair("today", String.valueOf(today)));
            list.add(new BasicNameValuePair("customer_id", ad_user_id));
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
                c_in_id = ((String) line.get(0));
            }

            if (!c_in_id.equals("")) {
                res = c_in_id;
            }
        } catch (Exception e) {
            res = e.getMessage();
        }finally {
            if(con != null){
                con.disconnect();
                con = null;
            }
        }
        return res;
    }

    public String FetchCreditValidity() {

        boolean result = false;
        String res = "", c_in_id="";
        HttpURLConnection con = null;

        try {
            con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "CheckCreditInvoiceValidity"));
            list.add(new BasicNameValuePair("today", String.valueOf(today)));
            list.add(new BasicNameValuePair("ad_user_id", ad_user_id));
            list.add(new BasicNameValuePair("bpid", bpid));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "CreditValidity Not Foundd";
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
                c_in_id = ((String) line.get(0));
            }

            if (!c_in_id.equals("")) {
                res = c_in_id;
            }
        } catch (Exception e) {
            res = e.getMessage();
        }finally {
            if(con != null){
                con.disconnect();
                con = null;
            }
        }
        return res;
    }

    public String FetchCashValidity() {

        boolean result = false;
        String res = "", c_in_id="";
        HttpURLConnection con = null;

        try {
            con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

            List<NameValuePair> list = new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "CheckCashInvoiceValidity"));
            list.add(new BasicNameValuePair("today", String.valueOf(today)));
            list.add(new BasicNameValuePair("ad_user_id", ad_user_id));
            list.add(new BasicNameValuePair("bpid", bpid));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse = httpClient.execute(httpPost);

            HttpEntity httpEntity = httpResponse.getEntity();
            String s = readResponse(httpResponse);

            if (s.isEmpty() || !s.startsWith("[")) {
                res = "Cash Validity Not Foundd";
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
                c_in_id = ((String) line.get(0));
            }

            if (!c_in_id.equals("")) {
                res = c_in_id;
            }
        } catch (Exception e) {
            res = e.getMessage();
        }finally {
            if(con != null){
                con.disconnect();
                con = null;
            }
        }
        return res;
    }
}