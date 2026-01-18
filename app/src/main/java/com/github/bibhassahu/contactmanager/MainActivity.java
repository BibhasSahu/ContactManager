package com.github.bibhassahu.contactmanager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private EditText editTextName;
    private EditText editTextPhone;
    private EditText editTextEmail;
    private TextView textViewCount, textViewEmpty;
    private ListView listViewContacts;
    private List<Contact> contacts;
    private ContactDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextName = findViewById(R.id.editTextName);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextEmail = findViewById(R.id.editTextEmail);
        EditText editTextSearch = findViewById(R.id.editTextSearch);
        Button buttonAddContact = findViewById(R.id.buttonAddContact);
        Button buttonClear = findViewById(R.id.buttonClear);
        textViewCount = findViewById(R.id.textViewCount);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        listViewContacts = findViewById(R.id.listViewContacts);

        database = ContactDatabase.getInstance(this);

        loadContacts();

        buttonAddContact.setOnClickListener(v -> addContact());

        buttonClear.setOnClickListener(v -> clearContacts());

        editTextSearch.addTextChangedListener(new TextWatcher() {
              @Override
              public void afterTextChanged(Editable s) {}
              @Override
              public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

              @Override
              public void onTextChanged(CharSequence s, int start, int before, int count) {
                  searchContact(s.toString());
              }
        });


        listViewContacts.setOnItemClickListener((parent, view, position, id) -> showContactOptions(position));

        listViewContacts.setOnItemLongClickListener((parent, view, position, id) -> {
            deleteContact(position);
            return true;
        });
    }

    private void addContact(){
        String name = editTextName.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if(name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Enter a valid name or phone number!", Toast.LENGTH_SHORT).show();
            return;
        }
        if(phone.length() != 10) {
            Toast.makeText(this, "Enter a valid phone number!", Toast.LENGTH_SHORT).show();
            return;
        }
        if(!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email address!", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact contact = new Contact(name, phone, email, System.currentTimeMillis());
        database.contactDao().insert(contact);
        loadContacts();
        editTextName.setText("");
        editTextPhone.setText("");
        editTextEmail.setText("");
        Toast.makeText(this, "Contact added!", Toast.LENGTH_SHORT).show();
    }

    private void loadContacts(){
        contacts = database.contactDao().getAllContacts();
        displayContacts(contacts);
    }

    private void searchContact(@NonNull String search){
        if(search.isEmpty()){
            loadContacts();
        } else {
            contacts = database.contactDao().searchContacts(search);
            displayContacts(contacts);
        }
    }

    public void displayContacts(@NonNull List<Contact> contacts){
        if(contacts.isEmpty()){
            textViewEmpty.setVisibility(View.VISIBLE);
            listViewContacts.setVisibility(View.GONE);
        } else {
            textViewEmpty.setVisibility(View.GONE);
            listViewContacts.setVisibility(View.VISIBLE);
        }

        ArrayAdapter<String> adapter = getStringArrayAdapter(contacts);
        listViewContacts.setAdapter(adapter);

        textViewCount.setText(contacts.size()+ " Contacts");
    }

    @NonNull
    private ArrayAdapter<String> getStringArrayAdapter(@NonNull List<Contact> contacts) {
        List<String> displayList = new ArrayList<>();
        for(Contact contact : contacts){
            String display = contact.getName() + "\n" + contact.getPhone();
            if(!contact.getEmail().isEmpty()) {
                display += "\n" + contact.getEmail();
            }
            DateFormat dateFormat = DateFormat.getDateInstance();
            display += "\n" + dateFormat.format(new Date(contact.getTimestamp()));
            displayList.add(display);
        }

        return new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
    }

    public void showContactOptions(int position){
        Contact contact = contacts.get(position);
        String[] options = {"Call", "Send Email", "Delete"};
        new AlertDialog.Builder(this)
                .setTitle(contact.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            callContact(contact);
                            break;
                        case 1:
                            emailContact(contact);
                            break;
                        case 2:
                            deleteContact(position);
                            break;
                    }
                }).show();
    }

    public void callContact(@NonNull Contact contact){
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + contact.getPhone()));
        startActivity(intent);
    }

    private void emailContact(@NonNull Contact contact){
        if(contact.getEmail().isEmpty()){
            Toast.makeText(this, "No email address found!", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + contact.getEmail()));
        startActivity(intent);
    }

    private void deleteContact(int position){
        Contact contact = contacts.get(position);
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete " + contact.getName() + "?")
                .setPositiveButton("Delete",(dialog, which) -> {
                    database.contactDao().delete(contact);
                    loadContacts();
                    Toast.makeText(this, "Contact Deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearContacts(){
        if(contacts.isEmpty()){
            Toast.makeText(this, "There is nothing to clear!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Clear All Contacts")
                .setMessage("Are you sure you want to clear all contacts?")
                .setPositiveButton("Clear",(dialog, which) -> {
                    database.contactDao().deleteAll();
                    loadContacts();
                    Toast.makeText(this, "All Contacts Cleared!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
