package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.sysnova.gentrypharmaapp.Database.DatabaseHelper;
import com.sysnova.gentrypharmaapp.R;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class AddRx extends AppCompatActivity {
    TextView todaydate, rxdatevw;
    ImageView rxvw, cameraimgvw, rxcalendervw, brandvw;
    Uri uri;
    InputStream iStream = null;
    byte[] inputData;
    Bitmap bitmap;
    int checkphoto = 0;
    Date date;
    Spinner doctospinner;
    ArrayList<String> brandArraylist = new ArrayList<>();
    ArrayList<Integer> brands = new ArrayList<>();
    ArrayList<String> doctorListModalArrayList = new ArrayList<>();
    HashMap<String, String> hashdoctormap = new HashMap<>();
    String pro, selecteproductID;
    DatabaseHelper mDatabaseHelper;
    HashMap<String, String> hashbrandmap = new HashMap<>();
    Button submit_btn;
    EditText brandedittext;
    String[] brandlistitems;
    boolean[] checkedbranditems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_rx);

        todaydate = findViewById(R.id.todaydate);
        rxvw = findViewById(R.id.rx_imageview);
        cameraimgvw = findViewById(R.id.camera_imagevw);
        rxdatevw = findViewById(R.id.rx_date_txtvw);
        rxcalendervw = findViewById(R.id.rxdate_calendar);
        submit_btn = findViewById(R.id.submit_rx_btn);
        brandvw = findViewById(R.id.brand_dropdown);
        brandedittext = findViewById(R.id.band_name);
        doctospinner = findViewById(R.id.doctor_spinner);

        mDatabaseHelper = new DatabaseHelper(this);

        todaydate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        cameraimgvw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImagePicker.with(AddRx.this)
                        .crop()
                        .compress(300)
                        // .cameraOnly()
                        .maxResultSize(1080, 1080)
                        .start();
            }
        });

        submit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toastMessage("Rx Saved Successfully");
                Intent intent = new Intent(AddRx.this, Home.class);
                startActivity(intent);
            }
        });

        getProduct();
        getDeliveryDate();
        getDoctor();

        brandvw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(AddRx.this);
                builder.setTitle("Choose Brnads");
                builder.setMultiChoiceItems(brandlistitems, checkedbranditems, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position, boolean isChecked) {
                        if(isChecked){
                            brands.add(position);
                        }else {
                            brands.remove((Integer.valueOf(position)));
                        }
                    }
                });
                builder.setCancelable(false);
                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String it = "";
                        for(int i=0; i<brands.size(); i++){
                            it = it+brandlistitems[brands.get(i)];
                            if(i!=brands.size()-1){
                                it = it + ", ";
                            }
                        }
                        brandedittext.setText(it);
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                });
                builder.setNeutralButton("Clear all", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        for(int j=0; j<checkedbranditems.length; j++){
                            checkedbranditems[j] = false;
                            brands.clear();
                            brandedittext.setText("");
                        }
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });
    }

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == AddDoctor.RESULT_OK) {
            uri = data.getData();
            try {
                iStream = getContentResolver().openInputStream(uri);
                bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                rxvw.setImageBitmap(bitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                inputData = getBytes(iStream);
            } catch (IOException e) {
                e.printStackTrace();
            }
            checkphoto = 1;
        }
    }

    public byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len = 0;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    public void getDeliveryDate(){
        rxcalendervw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar c = Calendar.getInstance();

                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(AddRx.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {
                                SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy");
                                date = new Date(year-1900, monthOfYear,dayOfMonth);
                                String del_date = dateFormat.format(date);
                                rxdatevw.setText(dateFormat.format(date));
                               // deliver_date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
                            }
                        },
                        year, month, day);
                datePickerDialog.show();
            }
        });
    }

    private void getProduct(){
        hashbrandmap.clear();

        if(!brandArraylist.isEmpty()) {
            brandArraylist.clear();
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

                //    System.out.println(pro_value+"======"+pro_name+"======"+pricestd);
                if(pro_name.equals("1")){
                    brandArraylist.add("");
                }else{
                    brandArraylist.add(pro_name);
                }
                hashbrandmap.put(pro_name,m_product_id);
            }while(data.moveToNext());
        }
        //    System.out.println(productArraylist);
        //loadProductSpinner();
        brandlistitems = brandArraylist.toArray(new String[0]);
        checkedbranditems = new boolean[brandlistitems.length];
    }
    private void getDoctor(){
        hashdoctormap.clear();

        if(!doctorListModalArrayList.isEmpty()) {
            doctorListModalArrayList.clear();
        }
        Cursor data = mDatabaseHelper.getAllDoctors(ad_user_id);

        if(data.moveToFirst()){
            do{
                String user_id = data.getString(1);
                String t_doctorinfo_id = data.getString(2);
                String doctorname = data.getString(3);
                String degreename = data.getString(4);
                String designation = data.getString(5);
                String speciality = data.getString(9);

                doctorListModalArrayList.add(doctorname);
            }while(data.moveToNext());
        }
        System.out.println(doctorListModalArrayList);
        loaddoctorspinner();
    }

    private void loaddoctorspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, doctorListModalArrayList);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        doctospinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectdoctorspinner();
    }

    private void selectdoctorspinner() {
        doctospinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    boolean result = false;
                    pro = parent.getSelectedItem().toString();
                    selecteproductID=hashbrandmap.get(pro);
                } catch (NullPointerException ex) {
                } catch (ArrayIndexOutOfBoundsException ex) {
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AddRx.this, Home.class);
        startActivity(intent);
    }
}