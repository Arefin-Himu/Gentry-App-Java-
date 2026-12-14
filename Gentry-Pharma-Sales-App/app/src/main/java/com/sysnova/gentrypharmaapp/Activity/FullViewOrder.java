package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;
import static com.sysnova.gentrypharmaapp.Database.PostgreSQL.apiUrl;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.sysnova.gentrypharmaapp.Adapter.ShowProductOrderAdapter;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.Model.ViewProductListModel;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class FullViewOrder extends AppCompatActivity {
    TextView customercodevw, customernamevw, addressvw, deliverydatevw, docvw, paymenttypevw, totalpricevwwithvat, amtinwrd,ttpsum, ttpvatsum, discounttxt, discountamt,
            grand_totalvw, grand_totalamtvw, remarksvw;
    String c_bpartner_id,customer_id ="", documentno, wordsAmtBags;
    DatabaseHelper mDatabaseHelper;
    ArrayList<ViewProductListModel> productListModalArrayList = new ArrayList<>();
    RecyclerView salesorderrecyclervw;
    double totalprice = 0, totalpricevat = 0, discval = 0.0;
    final DecimalFormat decfor = new DecimalFormat("0.00"), decfor1 = new DecimalFormat("0.000");
    Button cancel_order, submit_order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_view_order);

        customercodevw = findViewById(R.id.customer_code_vw);
        customernamevw = findViewById(R.id.party_name_approval);
        addressvw = findViewById(R.id.address_approval);
        deliverydatevw = findViewById(R.id.delivery_date_vw);
        docvw = findViewById(R.id.documentno_vw);
        salesorderrecyclervw = findViewById(R.id.order_product_list_recyclerview);
        paymenttypevw = findViewById(R.id.paymenttype_vw);
    //    totalpricevwwithvat = findViewById(R.id.totalpricewithvat);
        amtinwrd = findViewById(R.id.quantity_words_bags);
        ttpsum = findViewById(R.id.total_price);
        ttpvatsum = findViewById(R.id.totalpricewithvat);
        discounttxt = findViewById(R.id.discount_text);
        discountamt = findViewById(R.id.discount_amt);
        grand_totalvw = findViewById(R.id.grand_total);
        grand_totalamtvw = findViewById(R.id.grand_total_amt);
        cancel_order = findViewById(R.id.cancel_order);
        submit_order = findViewById(R.id.submit_order);
        remarksvw = findViewById(R.id.remarks_txtview);

        mDatabaseHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if(bundle!=null) {
            c_bpartner_id  = getIntent().getStringExtra("c_bpartner_id");
            documentno = getIntent().getStringExtra("documentno");
        }

        loadorder(c_bpartner_id, documentno);
     //   total_pricevw.setText(String.valueOf(totalprice));
    //    totalpricevwwithvat.setText(String.valueOf(totalpricevat));
        SubmitOrder();
        DeleteOrder();
    }

    private void loadorder(String c_bpartner_id, String documentno){
        Cursor data = mDatabaseHelper.getSalesOrderheader(c_bpartner_id, documentno);

        String document_no="" ,  customer_name ="" ,
                 customer_code = "", customer_address ="", remarks ="",
                 delivery_date ="", paymenttype = "";

        if(data.moveToFirst()) {
            do {
                document_no = data.getString(1);
                customer_id = data.getString(2);
                customer_name = data.getString(3);
                customer_code = data.getString(4);
                customer_address = data.getString(5);
                remarks = data.getString(6);
                delivery_date = data.getString(7);
                paymenttype = data.getString(10);

            }while(data.moveToNext());

            loadproductlist(customer_id, documentno);
        }

        customercodevw.setText(customer_code);
        customernamevw.setText(customer_name);
        addressvw.setText(customer_address);
        deliverydatevw.setText(delivery_date);
        docvw.setText(documentno);
        remarksvw.setText(remarks);
        paymenttypevw.setText(paymenttype);
    }

    private void loadproductlist(String customer_id, String documentno){
        String bonus = "", flat_discount = "";

        if(!productListModalArrayList.isEmpty()) {
            productListModalArrayList.clear();
        }

        Cursor data = mDatabaseHelper.getAllNewProductsForBP(customer_id, documentno);

        if(data.moveToFirst()){
            do{
                String m_product_id = data.getString(2);
                String pro_value = data.getString(3);
                String pro_name = data.getString(4);
                String pricestd = data.getString(5);
                String M_Product_Category_ID = data.getString(6);
                String c_uom_id = data.getString(7);
                String sku = data.getString(8);
                String tax = data.getString(9);
                String cust_id = data.getString(10);
                Double qty = data.getDouble(11);
                Double amount = data.getDouble(12);
                Double vat = data.getDouble(13);
                totalprice = data.getDouble(14);
                totalpricevat = data.getDouble(15);
                bonus = data.getString(16);
                flat_discount = data.getString(18);

                ViewProductListModel productListModel = new ViewProductListModel(m_product_id, pro_value,pro_name,pricestd,M_Product_Category_ID,c_uom_id,sku,tax,cust_id, qty, amount, vat, totalprice, totalpricevat, bonus, flat_discount, documentno);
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
//        wordsAmtBags =   NumberToWords2.convert(new Double(t).longValue());
//        amtinwrd.setText(wordsAmtBags);

        if(bonus.equals("") || flat_discount.equals("")) {
            System.out.println("Hello");
        }else{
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
        }
        grand_totalvw.setVisibility(View.VISIBLE);
        grand_totalamtvw.setVisibility(View.VISIBLE);
        grand_totalamtvw.setText(String.valueOf(decfor.format(Tqty-discval)));

        wordsAmtBags =   NumberToWords2.convert(new Double(Tqty-discval).longValue());   //by Anika 2024-04-06
        amtinwrd.setText(wordsAmtBags);     //by Anika 2024-04-06
    }

    public void initRecyclerView() {
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false);
        salesorderrecyclervw.setLayoutManager(linearLayoutManager);
        ShowProductOrderAdapter adapter = new ShowProductOrderAdapter(productListModalArrayList,FullViewOrder.this);
        salesorderrecyclervw.setAdapter(adapter);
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
    public double getTotalwithoutfdpbdiscount() {
        double total=0.0;

        for(int i=0;i<productListModalArrayList.size();i++) {
            String Bonus = productListModalArrayList.get(i).getBonus();
            String flat = productListModalArrayList.get(i).getFlat_discount();
          //  if(Bonus.equals("0") && flat.equals("0.000")){
                total=total+productListModalArrayList.get(i).getTotalprice();
         //   }else{
                continue;
          //  }
        }
        return total;
    }
    public void SubmitOrder(){
        submit_order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AsyncSendToServerOrder task = new AsyncSendToServerOrder();
                task.execute();
            }
        });
    }
    private final class AsyncSendToServerOrder extends AsyncTask<String,String,String> {
        ProgressDialog pd;

        @Override
        protected String doInBackground(String... strings) {
            String result = "", ss = "",docno="" ,  cus_name ="" ,cus_id ="", customer_code = "", customer_address ="",
                    remarks ="", delivery_date ="", date_order = "", iscash = "", m_warehouse_id="", m_pricelist_id="";;
            try {
                ArrayList salesHeader = new ArrayList();

                Cursor dataorder = mDatabaseHelper.getSalesOrderheaderserver(documentno);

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
                    m_warehouse_id = dataorder.getString(11);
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

                    Cursor dataorderLine = mDatabaseHelper.getAllNewProductsForBP(customer_id, documentno); //getSalesOrderLine(orderid);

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
                        String documentno = dataorderLine.getString(17);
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
            pd = new ProgressDialog(FullViewOrder.this);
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
                    mDatabaseHelper.deleteSalesOrderDocno(documentno);
                    mDatabaseHelper.deleteSalesOrderLineDocno(documentno);
                    toastMessage("Order is sent to server");
                    Intent intent = new Intent(FullViewOrder.this, SavedOrders.class);
                    startActivity(intent);
                } else if (s.equals("Insertion Failed")) {
                    toastMessage("Insertion Failed");
                } else if (s.equals("Insertion Failed into Order Line")) {
                    toastMessage("Insertion Failed into Order Line");
                } else {
                    toastMessage("No Data to Send ");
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
    private void toastMessage(String message) {
        Toast.makeText(FullViewOrder.this, message, Toast.LENGTH_SHORT).show();
    }
    public void DeleteOrder(){
        cancel_order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder1 = new AlertDialog.Builder(FullViewOrder.this);
                builder1.setMessage("Are you sure. Do you want to delete this order?");
                builder1.setCancelable(true);

                builder1.setPositiveButton(
                        "Yes",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                dialog.cancel();
                                mDatabaseHelper.deleteSalesOrderDocno(documentno);
                                mDatabaseHelper.deleteSalesOrderLineDocno(documentno);
                                Intent intent = new Intent(FullViewOrder.this, SavedOrders.class);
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
        });
    }
}