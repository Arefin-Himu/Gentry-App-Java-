package com.sysnova.gentrypharmaapp.Activity;

import static com.sysnova.gentrypharmaapp.Activity.Login.ad_user_id;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.github.dhaval2404.imagepicker.ImagePicker;
import com.sysnova.gentrypharmaapp.R;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AddDoctor extends AppCompatActivity {
    ImageView degreedropdown, specialitydropdown, locationimageview, cameraimageview, visitingcradimageview;
    EditText degree_nameedit, specialtynameedit, mobilenoedittext, noofpatientedittext, noofrxedittext, noofplancalleditext, doctornameedit;
    String[] degreelistitems, specialitylistitems, designationlist, genderlist, divisionlist, practicetimelist;
    boolean[] checkeddegreeitems, checkedspecialityitem;
    ArrayList<Integer> degreeitem = new ArrayList<>();
    ArrayList<Integer> specialityitem = new ArrayList<>();
    ArrayList<String> genderarraylist = new ArrayList<>();
    ArrayList<String> designationarraylist = new ArrayList<String>();
    ArrayList<String> divisionarraylist = new ArrayList<String>();
    ArrayList<String> districtarraylist = new ArrayList<String>();
    ArrayList<String> thanaarraylist = new ArrayList<String>();
    ArrayList<String> practicetimearraylist = new ArrayList<String>();
    Spinner designationspinner, genderspinner, divisionspinner, districtspinner, thanaspinner, territoryspinner, marketspinner,practicetimespinner;
    String designation, gender, division, district, thana, practicetime, degrees, doctorname, noofpatient, noofplancall,
        noofrx, doctorspeciality;
    GPSTracker gps;
    Location gps_loc, location, network_loc, final_loc;
    double longitude,latitude;
    TextView locationtxtvw;
    Uri uri;
    InputStream iStream = null;
    byte[] inputData;
    Bitmap bitmap;
    int checkphoto = 0;
    Button savebutton, cancelbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_doctor);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.hide();

        degreedropdown = findViewById(R.id.degree_dropdown);
        degree_nameedit = findViewById(R.id.degree_name);
        specialitydropdown = findViewById(R.id.speciality_dropdown);
        specialtynameedit = findViewById(R.id.speciality_name);
        designationspinner = findViewById(R.id.designation_spinner);
        genderspinner = findViewById(R.id.gender_spinner);
        divisionspinner = findViewById(R.id.division_spinner);
        districtspinner = findViewById(R.id.district_spinner);
        thanaspinner = findViewById(R.id.thana_spinner);
        locationimageview = findViewById(R.id.location_imageview);
        locationtxtvw = findViewById(R.id.location_textview);
        territoryspinner = findViewById(R.id.territory_spinner);
        marketspinner = findViewById(R.id.market_spinner);
        practicetimespinner = findViewById(R.id.practime_spinner);
        mobilenoedittext = findViewById(R.id.mobile_no);
        noofpatientedittext = findViewById(R.id.noofpatient_edittext);
        noofrxedittext = findViewById(R.id.noofrx_edittext);
        noofplancalleditext = findViewById(R.id.noofplan_call);
        cameraimageview = findViewById(R.id.camera_image);
        visitingcradimageview = findViewById(R.id.visting_card_imageview);
        savebutton = findViewById(R.id.save_button);
        cancelbutton = findViewById(R.id.cancel_button);
        doctornameedit = findViewById(R.id.doctor_name);

        degreelistitems = getResources().getStringArray(R.array.Degrees);
        checkeddegreeitems = new boolean[degreelistitems.length];
        specialitylistitems = getResources().getStringArray((R.array.Specialities));
        checkedspecialityitem = new boolean[specialitylistitems.length];
        designationlist = (getResources().getStringArray(R.array.Designations));
        genderlist = (getResources().getStringArray(R.array.Gender));
        Collections.addAll(designationarraylist, designationlist);
        Collections.addAll(genderarraylist, genderlist);
        divisionlist = getResources().getStringArray(R.array.Divisions);
        Collections.addAll(divisionarraylist, divisionlist);
        practicetimelist = (getResources().getStringArray(R.array.Practice_Time));
        Collections.addAll(practicetimearraylist, practicetimelist);

        loaddesginationspinner();
        loadpracticetimespinner();

        degreedropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(AddDoctor.this);
                builder.setTitle("Choose desgrees");
                builder.setMultiChoiceItems(degreelistitems, checkeddegreeitems, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position, boolean isChecked) {
                        if(isChecked){
                            degreeitem.add(position);
                        }else {
                            degreeitem.remove((Integer.valueOf(position)));
                        }
                    }
                });
                builder.setCancelable(false);
                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String it = "";
                        for(int i=0; i<degreeitem.size(); i++){
                            it = it+degreelistitems[degreeitem.get(i)];
                            if(i!=degreeitem.size()-1){
                                it = it + ", ";
                            }
                        }
                        degree_nameedit.setText(it);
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
                        for(int j=0; j<checkeddegreeitems.length; j++){
                            checkeddegreeitems[j] = false;
                            degreeitem.clear();
                            degree_nameedit.setText("");
                        }
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

        specialitydropdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(AddDoctor.this);
                builder.setTitle("Choose specialities");
                builder.setMultiChoiceItems(specialitylistitems, checkedspecialityitem, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position, boolean isChecked) {
                        if(isChecked){
                            specialityitem.add(position);
                        }else {
                            specialityitem.remove((Integer.valueOf(position)));
                        }
                    }
                });
                builder.setCancelable(false);
                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String it = "";
                        for(int i=0; i<specialityitem.size(); i++){
                            it = it+specialitylistitems[specialityitem.get(i)];
                            if(i!=specialityitem.size()-1){
                                it = it + ", ";
                            }
                        }
                        specialtynameedit.setText(it);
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
                        for(int j=0; j<checkedspecialityitem.length; j++){
                            checkedspecialityitem[j] = false;
                            specialityitem.clear();
                            specialtynameedit.setText("");
                        }
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

        locationimageview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

           //     toastMessage("Location");

                if (ActivityCompat.checkSelfPermission(AddDoctor.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                        && ActivityCompat.checkSelfPermission(AddDoctor.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                        && ActivityCompat.checkSelfPermission(AddDoctor.this, Manifest.permission.ACCESS_NETWORK_STATE) != PackageManager.PERMISSION_GRANTED) {
                    return;
                }

                ActivityCompat.requestPermissions(AddDoctor.this, new String[] {
                        Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_NETWORK_STATE
                }, 1);

                LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                try {
                    gps = new GPSTracker(AddDoctor.this);
                    gps_loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    network_loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                } catch (Exception e) {
                    e.printStackTrace();
                    toastMessage("Please check your internet connection");
                }
                if (network_loc != null) {
                    final_loc = network_loc;
                    latitude = final_loc.getLatitude();
                    longitude = final_loc.getLongitude();
                }
                else if (gps != null) {
                    //final_loc = gps;
                    latitude = gps.getLatitude();
                    longitude = gps.getLongitude();
                }
                else if (location != null) {
                    final_loc = location;
                    latitude = final_loc.getLatitude();
                    longitude = final_loc.getLongitude();
                }
                else {
                    //OngetLocationButtonClick();
                    latitude = 0.0;
                    longitude = 0.0;
                }

                List<Address> addresses = null;

                Geocoder geocoder = new Geocoder(AddDoctor.this, Locale.getDefault());

                try {
                    addresses = geocoder.getFromLocation(latitude, longitude, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5\
                    String address = addresses.get(0).getAddressLine(0); // If any additional address line present than only, check with max available address lines by getMaxAddressLineIndex()
                    String city = addresses.get(0).getLocality();
                    String state = addresses.get(0).getAdminArea();
                    String country = addresses.get(0).getCountryName();
                    String postalCode = addresses.get(0).getPostalCode();
                    String knownName = addresses.get(0).getFeatureName();

                    System.out.println(address+" "+city+" "+state+" "+country+" "+postalCode+" "+knownName);
                    locationtxtvw.setText(address);
                } catch (IOException e) {
                    locationtxtvw.setText("latitude = "+latitude+" longitude = "+longitude);
                   // throw new RuntimeException(e);
                }
            }
        });

        cameraimageview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ImagePicker.with(AddDoctor.this)
                        .crop()
                        .compress(300)
                        // .cameraOnly()
                        .maxResultSize(1080, 1080)
                        .start();
            }
        });
        savebutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                degrees = degree_nameedit.getText().toString();
                doctorname = doctornameedit.getText().toString();
                noofpatient = noofpatientedittext.getText().toString();
                noofplancall = noofplancalleditext.getText().toString();
                noofrx = noofrxedittext.getText().toString();
                doctorspeciality = specialtynameedit.getText().toString();

                AsyncSendToServer asyncSendToServer=new AsyncSendToServer();
                asyncSendToServer.execute();
            }
        });

        cancelbutton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AddDoctor.this, Home.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == AddDoctor.RESULT_OK) {
            uri = data.getData();
            try {
                iStream = getContentResolver().openInputStream(uri);
                bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                visitingcradimageview.setImageBitmap(bitmap);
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

    private void toastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    private void loaddesginationspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, designationarraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        designationspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectdesginationspinner();
    }
    private void selectdesginationspinner() {
        designationspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    designation = parent.getSelectedItem().toString();
                    if(!designation.equals("")){
                        loadgenderspinner();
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
    private void loadgenderspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, genderarraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectgenderspinner();
    }

    private void selectgenderspinner() {
        genderspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    gender = parent.getSelectedItem().toString();
                    if(!gender.equals("")){
                        loaddivisionspinner();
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
    private void loaddivisionspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, divisionarraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        divisionspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectdivisionspinner();
    }
    private void selectdivisionspinner() {
        divisionspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    division = parent.getSelectedItem().toString();
                    if(division.equals("Dhaka")){
                        districtarraylist.add("Dhaka");
                        districtarraylist.add("Gazipur");
                        districtarraylist.add("Narsingdi");
                        loaddistrictspinner();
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

    private void loaddistrictspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, districtarraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        districtspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectdistrictspinner();
    }
    private void selectdistrictspinner() {
        districtspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    district = parent.getSelectedItem().toString();
                    if(district.equals("Dhaka")){
                        thanaarraylist.clear();
                        thanaarraylist.add("Dhanmondi");
                        thanaarraylist.add("Gulshan");
                        thanaarraylist.add("Banani");
                        loadthanaspinner();
                    }else if(district.equals("Gazipur")){
                        thanaarraylist.clear();
                        thanaarraylist.add("Gazipur Sadar");
                        thanaarraylist.add("Kaliakaar");
                        thanaarraylist.add("Kapasia");
                        loadthanaspinner();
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

    private void loadthanaspinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, thanaarraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        thanaspinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectthanaspinner();
    }
    private void selectthanaspinner() {
        thanaspinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    thana = parent.getSelectedItem().toString();
                } catch (NullPointerException ex) {
                } catch (ArrayIndexOutOfBoundsException ex) {
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadpracticetimespinner() {
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, practicetimearraylist);

        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        practicetimespinner.setAdapter(dataAdapter);
        dataAdapter.notifyDataSetChanged();
        selectpracticetimespinner();
    }

    private void selectpracticetimespinner() {
        practicetimespinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    practicetime = parent.getSelectedItem().toString();
                } catch (NullPointerException ex) {
                } catch (ArrayIndexOutOfBoundsException ex) {
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private final class AsyncSendToServer extends AsyncTask<String,String,String> {
        ProgressDialog pd;
        @Override
        protected String doInBackground(String... strings) {
            String res = "";
            boolean isactive = true;
            try{
                res = insertData();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return res;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            pd = new ProgressDialog(AddDoctor.this);
            pd.setTitle("Please Wait ");
            pd.setMessage("Doctor is adding ........");
            pd.setCancelable(false);
            pd.setIndeterminate(true);
            pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            pd.show();
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
            try{
                if(s.equals("Success")){
                    pd.dismiss();
                    toastMessage("Doctor Added Successfully!!!");
                    Intent intent = new Intent(AddDoctor.this, Home.class);
                    startActivity(intent);
                }else{
                    pd.dismiss();
                    toastMessage("Doctor Adding failed!!!");
//                    Intent intent = new Intent(AddDoctor.this, Home.class);
//                    startActivity(intent);
                }
            }catch (NullPointerException ex){

            }
        }
    }

    public String insertData() {
        Connection conn = null;
        boolean isCommit = false;
        String result = "";
        try {
            Class.forName("org.postgresql.Driver");
          //  conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/naafco130823?useUnicode=yes&characterEncoding=UTF-8","adempiere","adempiere");
          //  conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/gentry021123?useUnicode=yes&characterEncoding=UTF-8","adempiere","adempiere");
            conn = DriverManager.getConnection("jdbc:postgresql://172.16.253.22:5433/silco150124?useUnicode=yes&characterEncoding=UTF-8","adempiere","adempiere");

            if(conn == null){
                return  result;
            }

            conn.setAutoCommit(false);

            String new_sql="insert into t_doctorinfo\n" +
            "(ad_client_id ,ad_org_id ,created ,createdby ,degrees ,designation ,district ,division ,doctor_category,\n" +
            "doctor_name ,gender ,noofpatient ,noofplancall ,noofrx ,specialities ,thana ,tour_type ,updated ,updatedby\n" +
            ",value ,ad_user_id ,doc_visiting_card ) \n" +
            "VALUES" +
            "(1000000 ,1000000 ,now(),"+ad_user_id+",'"+degrees+"','"+designation+"','"+district+"','"+division+"','','"+doctorname+"','"+gender+"','"+
            noofpatient+"','"+noofplancall+"','"+noofrx+"','"+doctorspeciality+"','"+thana+"','',now(),'"+ad_user_id+"','','"+ad_user_id+"',?)";

            PreparedStatement statement1;

            statement1 = conn.prepareStatement(new_sql);

            statement1.setBytes(1,inputData);

            int res= statement1.executeUpdate();
            statement1.close();

            if(res == 1){
                isCommit = true;
            }else{
                isCommit = false;
            }

            if( isCommit){
                conn.commit();
                result = "Success";
            } else{
                result = "Intertion failed";
                return result;
            }

        } catch (SQLException e) {
            System.out.println(e);
        } catch (ClassNotFoundException e) {
            System.out.println(e);
        } catch (NullPointerException e) {
            System.out.println(e);
        }finally {}
        return result;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AddDoctor.this, Home.class);
        startActivity(intent);
    }
}