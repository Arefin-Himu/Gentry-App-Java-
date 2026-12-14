package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ApprovalOrderListRecyclerViewAdapter;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ApprovalOrderModal;
import com.sysnova.gentrypharmaapp.Model.ViewOrderListModelView;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class ListOfApproveOrders extends AppCompatActivity {

    DatabaseHelper mDatabaseHelper;
    RecyclerView orderRecyclerView;
    ArrayList<ViewOrderListModelView> orderListModalArrayList = new ArrayList<>();
    ArrayList<ApprovalOrderModal> approvalOrderModals = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_of_approve_orders);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        mDatabaseHelper = new DatabaseHelper(this);
        orderRecyclerView = findViewById(R.id.orderrecyclerview);

        DBsyncActivity();
    }
    public void DBsyncActivity() {
        AsyncSenderNew task = new AsyncSenderNew();
        task.execute();

    }
    private final class AsyncSenderNew extends AsyncTask<String, String, String> {
        ProgressDialog pd;
        @Override
        protected String doInBackground(String... params) {
            String result = "", error = "";
            try {
                result = DBSYNCNew();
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

            pd = new ProgressDialog(ListOfApproveOrders.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("DBSync On Progress ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            pd.dismiss();

            if (result.equals("Order For Approval Sync Successful")) {
                loadOrderForApproval();
            } else {
                toastMessage(result);
            }
        }
    }
    private void loadOrderForApproval(){
        Cursor data = mDatabaseHelper.getSalesOrderListForApproval();
        if(data.moveToFirst()){
            do{
                String orderDoc=data.getString(1);
                String erpDoc =data.getString(2);
                String grandTotal= data.getString(3);
                String preparedBy = data.getString(4);
                String salesType = data.getString(5);
                String sent_date = data.getString(6);
                ApprovalOrderModal orderListModal = new ApprovalOrderModal(orderDoc,erpDoc,grandTotal,preparedBy,salesType,sent_date);
                approvalOrderModals.add(orderListModal);
            }while(data.moveToNext());
        }
        if(approvalOrderModals != null || !approvalOrderModals.isEmpty()){
            initRecyclerView();
        }

    }
    private String DBSYNCNew() {

        String res = "";

        try {
            mDatabaseHelper.deleteOrderApprovalTable();
        } catch (Exception e) {
            res = e.getMessage();
            return res;
        }
        res = FetchAllOrderForApproval(ad_user_id);

        try {
            return res;
        } catch (Exception e){
            res=e.getMessage();
        }
        return res;

    }

    private void initRecyclerView(){
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        orderRecyclerView.setLayoutManager(linearLayoutManager);
        ApprovalOrderListRecyclerViewAdapter adapter = new ApprovalOrderListRecyclerViewAdapter(approvalOrderModals,ListOfApproveOrders.this);
        orderRecyclerView.setAdapter(adapter);
    }

    private String FetchAllOrderForApproval(String user_id) {

        String order_doc, erp_orderNo, grand_total,prepared_by,sales_type,sent_date, res = "";
        String doctype_id="";

        boolean result = false;

        try {

            HttpURLConnection con = (HttpURLConnection) ( new URL(""+apiUrl+"/DBSync")).openConnection();
            con.setRequestMethod("POST");
            con.setDoInput(true);
            con.setDoOutput(true);
            con.connect();

            HttpClient httpClient=new DefaultHttpClient();
            HttpPost httpPost=new HttpPost(""+apiUrl+"/DBSync");

            ArrayList list13=new ArrayList();
            List<NameValuePair> list=new ArrayList<NameValuePair>();
            list.add(new BasicNameValuePair("name", "orderApproval"));
            list.add(new BasicNameValuePair("userId", user_id));
            httpPost.setEntity(new UrlEncodedFormEntity(list));
            HttpResponse httpResponse=	httpClient.execute(httpPost);

            HttpEntity httpEntity=httpResponse.getEntity();
            String s= readResponse(httpResponse);
            if (s.isEmpty() || !s.startsWith("[")){
                res="Order Not Found";
                return res;
            }

            ArrayList list4=new ArrayList();

            String[] parts = s.split("_");
            for(int i=0;i<parts.length;i++){
                Vector line=new Vector();
                String[] parts1 = parts[i].split(",");
                for(int j=0;j<parts1.length;j++){

                    String value=parts1[j].replaceFirst("[\\[\\]\\\" \"\\^:,]","");
                    value=value.replaceAll("[\\[\\]]","");
                    line.add(value);

                }
                list4.add(line);
            }



            for(int i1=0;i1<list4.size();i1++){
                Vector line= (Vector) list4.get(i1);
                order_doc =((String) line.get(0));
                erp_orderNo=(String) line.get(1);
                grand_total=((String) line.get(2));
                prepared_by = ((String) line.get(3));
                sales_type  = ((String) line.get(4));
                sent_date   = (String) line.get(5);
                doctype_id=(String )line.get(6);
                String orgid=((String)line.get(7));

                sent_date.trim();
                int b=sent_date.indexOf(" ");
                String finaldate=sent_date.substring(0, b);
                Log.d("ID","ORGIDAPPROVAL"+orgid);
                result = mDatabaseHelper.insertIntoOrderApproval(order_doc, erp_orderNo,grand_total,prepared_by,sales_type,finaldate,doctype_id,orgid);
                System.out.println("DOCTYPEID=="+doctype_id);
            }

            if (result) {
                res = "Order For Approval Sync Successful";
            }

        } catch (Exception e) {
            res = e.getMessage();
        }
        return res;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ListOfApproveOrders.this, Home.class);
        startActivity(intent);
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

                //sb.append(line);
                a=line;
            }
            return_text=sb.toString();
        } catch (Exception e)
        {

        }
        return a;
    }

    public void toastMessage(String message) {
        Toast toast = Toast.makeText(this, message, Toast.LENGTH_LONG);
        toast.setGravity(Gravity.TOP, 0, 0);
        toast.show();
    }
}