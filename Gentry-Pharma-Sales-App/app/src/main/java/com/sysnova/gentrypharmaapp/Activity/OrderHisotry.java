package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ShowOrderHistory;
import com.sysnova.gentrypharmaapp.Adapter.ShowProduct;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewOrderHistoryModelView;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModelView;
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
import java.util.List;
import java.util.Locale;
import java.util.Vector;

public class OrderHisotry extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    ArrayList<ViewOrderHistoryModelView> orderModalArrayList = new ArrayList<>();
    RecyclerView OrderRecyclerView;
    ArrayList<ViewOrderHistoryModelView> filteredlist = new ArrayList<>();
    SearchView searchview;
    String orderno, dateordered, grandtotal, userid ,C_order_id , bpname ,customer_address, docstatus, filterdate ;
    ImageView calendar_view;
    Date date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_hisotry);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        OrderRecyclerView = findViewById(R.id.orderrecyclerview);
        searchview = findViewById(R.id.order_searchbar);
        searchview.clearFocus();
        calendar_view = findViewById(R.id.calendar_view);

        filterdate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        getDeliveryDate();
        FetchOrderList();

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
        for (int i=0 ; i<orderModalArrayList.size();i++){
            if(orderModalArrayList.get(i).getOrderno().toLowerCase().contains(text.toLowerCase())){
                filteredlist.add(orderModalArrayList.get(i));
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

    private void loadorderList(){

        if(!orderModalArrayList.isEmpty()) {
            orderModalArrayList.clear();
        }

        Cursor data = mDatabaseHelper.getAllOrderHistory();

        if(data.moveToFirst()){
            do{
                orderno = data.getString(1);
                dateordered = data.getString(2);
                grandtotal = data.getString(3);
                userid = data.getString(4);
                C_order_id = data.getString(5);
                bpname = data.getString(6);
                customer_address = data.getString(7);
                docstatus = data.getString(8);

                ViewOrderHistoryModelView productListModel = new ViewOrderHistoryModelView(orderno, dateordered,grandtotal,userid,C_order_id,bpname,customer_address, docstatus);
                orderModalArrayList.add(productListModel);
            }while(data.moveToNext());
        }

        initRecyclerView();
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        OrderRecyclerView.setLayoutManager(linearLayoutManager);
        ShowOrderHistory adapter = new ShowOrderHistory(orderModalArrayList,OrderHisotry.this);
        OrderRecyclerView.setAdapter(adapter);
    }

    public void initRecyclerView2() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        OrderRecyclerView.setLayoutManager(linearLayoutManager);
        ShowOrderHistory adapter = new ShowOrderHistory(filteredlist,OrderHisotry.this);
        OrderRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(OrderHisotry.this, Home.class);
        startActivity(intent);
    }

    private void FetchOrderList(){
        AsyncOrderHisotry task = new AsyncOrderHisotry();
        task.execute();
    }

    private final class AsyncOrderHisotry extends AsyncTask<String, String, String> {

        ProgressDialog pd;

        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            Boolean res=false;

            try{
                mDatabaseHelper.deleteOrderHistory();
            }catch (Exception e) {
                result = e.getMessage();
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
                list.add(new BasicNameValuePair("name", "orderhistory"));
                list.add(new BasicNameValuePair("date", filterdate));
                list.add(new BasicNameValuePair("ad_user_id", ad_user_id));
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

                    orderno = ((String) line.get(0));
                    dateordered = ((String) line.get(1));
                    grandtotal = ((String) line.get(2));
                    userid = ((String) line.get(3));
                    C_order_id = ((String) line.get(4));
                    bpname = ((String) line.get(5));
                    customer_address = ((String) line.get(6));
                    docstatus = ((String) line.get(7));

                    res = mDatabaseHelper.insertIntoOrderHistory(orderno,dateordered, grandtotal , userid, C_order_id, bpname, customer_address,docstatus);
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
            pd = new ProgressDialog(OrderHisotry.this);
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

            } else {
                toastMessage("There are no order for this day.");
            }

            loadorderList();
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

    public void getDeliveryDate(){
        calendar_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();

                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(OrderHisotry.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {
                                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy");
                                date = new Date(year-1900, monthOfYear,dayOfMonth);
                                String del_date = dateFormat.format(date);
                                filterdate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                                FetchOrderList();
                            }
                        },
                        year, month, day);
                datePickerDialog.show();
            }
        });
    }
}