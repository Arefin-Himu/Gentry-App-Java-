package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ShowOrderHistory;
import com.sysnova.gentrypharmaapp.Adapter.ShowOrderLineHistory;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewOrderHistoryModelView;
import com.sysnova.gentrypharmaapp.Model.ViewOrderLineModelView;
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

public class FullViewOrderHistory extends AppCompatActivity {

    String DocumentNo;
    TextView customervw,cusname_vw, addressvw, gtotalvw, docnovw, totaltkamtvw,discountamtvw, grosstotalamtvw,
            docstatusvw;
    LinearLayout detailvw, detail_layout;
    RecyclerView orderrecyclerview;
    DatabaseHelper databaseHelper;
    String bpCode ="", bpName ="", ordereddate ="", bp_location ="", prodCode ="", prodName ="", qtyordered ="",
            uom ="", price ="", totaltk ="", bonus_qty ="", Docstatus,Grandtotal ;
    Double totalTakaAmt = 0.0, discountval = 0.0, takaAmt=0.0;
    ArrayList<ViewOrderLineModelView> orderModalArrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_view_order_history);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null) {
            DocumentNo  = getIntent().getStringExtra("DocumentNo");
            Grandtotal  = getIntent().getStringExtra("Grandtotal");
            Docstatus  = getIntent().getStringExtra("Docstatus");
        }

        customervw = findViewById(R.id.customer_name);
        cusname_vw = findViewById(R.id.cus_name_vw);
        addressvw = findViewById(R.id.address_textvw);
        gtotalvw = findViewById(R.id.gtotal_textvw);
        docnovw = findViewById(R.id.docno_view);
        detailvw = findViewById(R.id.detail_textvw);
        detail_layout = findViewById(R.id.detail_layout);
        orderrecyclerview = findViewById(R.id.order_product_list_recyclerview);
        totaltkamtvw = findViewById(R.id.totaltkamtvw);
        discountamtvw = findViewById(R.id.discountamtvw);
        grosstotalamtvw = findViewById(R.id.grosstotalamtvw);
        docstatusvw = findViewById(R.id.docstatusvw);

        docnovw.setText("Order No : "+DocumentNo);
        gtotalvw.setText(Grandtotal);
        docstatusvw.setText("You Order has been "+ Docstatus);

        detailvw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (detail_layout.getVisibility() == View.VISIBLE) {
                    detail_layout.setVisibility(View.GONE); // Hide it
                } else {
                    detail_layout.setVisibility(View.VISIBLE); // Show it
                }
            }
        });

        getOrderHeader();
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void getOrderHeader() {
        AsyncOrderHeader task = new AsyncOrderHeader();
        task.execute();
    }

    private final class AsyncOrderHeader extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res=false;

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "FullorderhistoryView"));
                list.add(new BasicNameValuePair("DocumentNo", DocumentNo));

                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Order Not Foundd";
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

                    bpCode = ((String) line.get(0));
                    bpName = ((String) line.get(1));
                    ordereddate = ((String) line.get(2));
                    bp_location = ((String) line.get(3));

                    res = true;
                }

                if(res){
                    result = "Orders are Synced Successfully";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(FullViewOrderHistory.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Orders are fetching ... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            pd.dismiss();

            if(result.equals("Orders are Synced Successfully")){
                customervw.setText(bpName);
                cusname_vw.setText(bpName);
                addressvw.setText(bp_location);
                AsyncOrderLine task = new AsyncOrderLine();
                task.execute();
            } else {
                toastMessage("There are no order list");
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
            while ((line=bufferedReader.readLine())!=null) {
                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e){
        }
        return a;
    }

    private final class AsyncOrderLine extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res=false;

            try {
                HttpURLConnection con = (HttpURLConnection) (new URL("" + apiUrl + "/DBSync")).openConnection();
                con.setRequestMethod("POST");
                con.setDoInput(true);
                con.setDoOutput(true);
                con.connect();

                HttpClient httpClient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost("" + apiUrl + "/DBSync");

                List<NameValuePair> list = new ArrayList<NameValuePair>();
                list.add(new BasicNameValuePair("name", "FullorderhistorylineView"));
                list.add(new BasicNameValuePair("DocumentNo", DocumentNo));

                httpPost.setEntity(new UrlEncodedFormEntity(list));
                HttpResponse httpResponse = httpClient.execute(httpPost);

                HttpEntity httpEntity = httpResponse.getEntity();
                String s = readResponse(httpResponse);

                if (s.isEmpty() || !s.startsWith("[")) {
                    result = "Order Not Foundd";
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

                    prodCode = ((String) line.get(0));
                    prodName = ((String) line.get(1));
                    qtyordered = ((String) line.get(2));
                    uom = ((String) line.get(3));
                    price = ((String) line.get(4));
                    totaltk = ((String) line.get(5));
                    bonus_qty = ((String) line.get(6));

                    if (Double.parseDouble(qtyordered) > 0) {
                        takaAmt =Double.parseDouble(totaltk);
                        totalTakaAmt = totalTakaAmt + takaAmt;

                        ViewOrderLineModelView productListModel = new ViewOrderLineModelView(prodCode, prodName,qtyordered,uom,price,totaltk,bonus_qty);
                        orderModalArrayList.add(productListModel);
                    } else{
                        takaAmt =Double.parseDouble(totaltk);
                        discountval = discountval + takaAmt;
                    }

                    res = true;
                }

                if(res){
                    result = "Order Line are Synced Successfully";
                }
            } catch (Exception e) {
                result = e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            pd = new ProgressDialog(FullViewOrderHistory.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Orders are fetching ... ... ...");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            pd.dismiss();

            if(result.equals("Order Line are Synced Successfully")){
                initRecyclerView();
                totaltkamtvw.setText(String.valueOf(totalTakaAmt));
                discountamtvw.setText(String.valueOf(discountval));
                grosstotalamtvw.setText((String.valueOf(totalTakaAmt+discountval)));
            } else {
                initRecyclerView();
                toastMessage("There are no order list");
            }
        }
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        orderrecyclerview.setLayoutManager(linearLayoutManager);
        ShowOrderLineHistory adapter = new ShowOrderLineHistory(orderModalArrayList,FullViewOrderHistory.this);
        orderrecyclerview.setAdapter(adapter);
    }
}