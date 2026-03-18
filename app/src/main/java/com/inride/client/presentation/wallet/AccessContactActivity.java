package com.inride.client.presentation.wallet;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
 import com.inride.client.core.common.Preferences;
import com.inride.client.presentation.auth.login.LoginMobileActivityNew;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;

import java.util.ArrayList;
import java.util.List;

public class AccessContactActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    private static final int REQUEST_READ_CONTACTS = 79;
    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private List<Contact> contactList;
    private EditText searchEditText;
    RelativeLayout rlPhone,rlNewPhoneNumber;
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.my_contact_layout);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setVisibility(View.GONE);
        tvToolbarTitle.setText("My Contact");
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        rlPhone =  findViewById(R.id.rlPhone);
        rlNewPhoneNumber =  findViewById(R.id.rlNewPhoneNumber);
        rlPhone.setVisibility(View.VISIBLE);
        searchEditText = findViewById(R.id.editTextContact);

        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        contactList = new ArrayList<>();
        adapter = new ContactAdapter(contactList);
        recyclerView.setAdapter(adapter);
        // Check if the permission to read contacts is granted
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {

            // Permission is not granted, request the permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_READ_CONTACTS);
        } else {
            // Permission already granted
            readContacts();
        }



        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterContacts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });



        rlNewPhoneNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String fromScreen = getIntent().getStringExtra("From");
                Intent in = new Intent(mContext, LoginMobileActivityNew.class);
                in.putExtra("From",fromScreen);
                startActivity(in);
                finish();

            }
        });

    }

    // Callback for the result from requesting permissions
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_READ_CONTACTS) {
            // If request is cancelled, the result arrays are empty
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, proceed with reading contacts
                readContacts();
            } else {
                // Permission denied
                Log.d("Permission", "Permission denied for reading contacts");
                // You can show a message or handle the denial case as needed
            }
        }
    }

    // Method to read contacts
    private void readContacts() {
        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                String number = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER));

                // Add contact to the list
                // String countryCode = cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.COUNTRY_ISO));

                contactList.add(new Contact(name, number));
            }
            cursor.close();
            adapter.notifyDataSetChanged(); // Update the RecyclerView
        }
    }


    // Method to filter contacts based on search query
    private void filterContacts(String query) {
        List<Contact> filteredList = new ArrayList<>();

        for (Contact contact : contactList) {
            if (contact.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(contact);
            }
        }

        adapter.filterList(filteredList); // Update RecyclerView with filtered list
    }


    // ViewHolder class for the RecyclerView
    private static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView numberTextView;
        LinearLayout  ll_contactView;

        ContactViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.txtName);
            numberTextView = itemView.findViewById(R.id.txtContact);
            ll_contactView = itemView.findViewById(R.id.ll_contactView);
        }
    }

    // Adapter class for the RecyclerView
    private class ContactAdapter extends RecyclerView.Adapter<ContactViewHolder> {

        private List<Contact> contactList;

        ContactAdapter(List<Contact> contactList) {
            this.contactList = contactList;
        }

        @NonNull
        @Override
        public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.contact_list_item, parent, false);
            return new ContactViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
            Contact contact = contactList.get(position);
            holder.nameTextView.setText(contact.getName());
            holder.numberTextView.setText(contact.getNumber());
            holder.ll_contactView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Preferences.save(mContext, Preferences.CreditUserName, contact.getName());
                    Preferences.save(mContext, Preferences.CreditUserNumber, contact.getNumber());
                    finish();
                }
            });
        }

        @Override
        public int getItemCount() {
            return contactList.size();
        }

        // Method to update the filtered list
        void filterList(List<Contact> filteredList) {
            contactList = filteredList;
            notifyDataSetChanged();
        }
    }

    // Contact class to hold name and number
    private static class Contact {
        private String name;
        private String number;

        Contact(String name, String number) {
            this.name = name;
            this.number = number;
        }

        String getName() {
            return name;
        }

        String getNumber() {
            return number;
        }
    }



    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }
    public   void hideKeyboard(Activity activity){
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
