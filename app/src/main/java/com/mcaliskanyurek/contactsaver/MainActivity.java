package com.mcaliskanyurek.contactsaver;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.ContactsContract;
import android.provider.DocumentsContract;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mcaliskanyurek.TextFileHelper.FileHelper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends RuntimePermissionActivity {

    private static final int FILE_DIALOG_REQUEST_CODE=1;
    private static final int CONTACT_SAVE_REQUEST_CODE = 2;
    private static final int PERMISSION_REQUEST_CODE=3;
    private static final int EDIT_CONTACT_REQUEST_CODE = 1000;

    private boolean fileReadSuccess;
    private boolean permissionOK;

    private ArrayList<Contact> contacts;
    private ArrayList<Contact> originalContacts; // keeps full list
    private FileHelper<Contact> fileHelper;

    private int contactIndexToSave;
    private ContactAdapter adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        permissionOK=false;
        fileReadSuccess = false;

        contactIndexToSave = 0;
        contacts = new ArrayList<>();
        originalContacts = new ArrayList<>();
        izinIste(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_CONTACTS, Manifest.permission.READ_CONTACTS},"Dosya Okumak İçin Gerekli",PERMISSION_REQUEST_CODE);

        RecyclerView rv = findViewById(R.id.recycler_contacts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(this, contacts);
        rv.setAdapter(adapter);
    }

    @Override
    public void izinVerildi(int requestCode) {
        if(requestCode==PERMISSION_REQUEST_CODE)
            permissionOK = true;
    }

    public void showFileDialog(View v)
    {
        if(!permissionOK)
        {
            Toast.makeText(this,R.string.err_permission,Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent()
                .setType("*/*")
                .setAction(Intent.ACTION_GET_CONTENT)
                .addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(Intent.createChooser(intent, "Select a file"), FILE_DIALOG_REQUEST_CODE);
    }
    private void readNumbersFromTxt()
    {
        try {
            contacts = new ArrayList<>();
            contacts = fileHelper.readTextFile();
            fileReadSuccess = true;
            originalContacts = new ArrayList<>(contacts);
            adapter.updateList(contacts);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this,R.string.err_file_reading,Toast.LENGTH_SHORT).show();
        }

    }

    private void saveContact(Contact c)
    {
        Intent intent = new Intent(Intent.ACTION_INSERT);
        intent.setType(ContactsContract.Contacts.CONTENT_TYPE);
        intent.putExtra(ContactsContract.Intents.Insert.NAME, c.getName());
        intent.putExtra(ContactsContract.Intents.Insert.PHONE,c.getNumber());

        startActivityForResult(intent, CONTACT_SAVE_REQUEST_CODE);
    }

    // New method to add contact from UI fields
    public void addContact(View view) {
        EditText etName = findViewById(R.id.edit_name);
        EditText etPhone = findViewById(R.id.edit_phone);

        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if(name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please enter name and phone", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact c = new Contact(name, phone);
        contacts.add(c);
        originalContacts.add(c);
        adapter.notifyItemInserted(contacts.size()-1);

        // Start contact saving flow for this contact
        contactIndexToSave = contacts.size() - 1;
        saveContact(c);

        // Clear inputs
        etName.setText("");
        etPhone.setText("");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView sv = (SearchView) searchItem.getActionView();
        sv.setQueryHint("Search contacts");
        sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterContacts(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterContacts(newText);
                return true;
            }
        });
        return true;
    }

    private void filterContacts(String q){
        if(q==null || q.trim().isEmpty()){
            contacts = new ArrayList<>(originalContacts);
            adapter.updateList(contacts);
            return;
        }
        String lower = q.toLowerCase();
        ArrayList<Contact> filtered = new ArrayList<>();
        for(Contact c: originalContacts){
            if((c.getName()!=null && c.getName().toLowerCase().contains(lower)) ||
               (c.getNumber()!=null && c.getNumber().toLowerCase().contains(lower)) ){
                filtered.add(c);
            }
        }
        contacts = filtered;
        adapter.updateList(contacts);
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case FILE_DIALOG_REQUEST_CODE:
                if (data == null || data.getData() == null) {
                    Toast.makeText(this, R.string.err_file_not_load, Toast.LENGTH_SHORT).show();
                    break;
                }
                Uri fileUri = data.getData();
                final String docId = DocumentsContract.getDocumentId(fileUri);
                final String[] split = docId.split(":");
                File file;
                if(split[0].equals("primary"))
                    file = new File(Environment.getExternalStorageDirectory()+"/"+split[1]);
                else
                    file = new File(split[1]);

                fileHelper = new FileHelper<>(getApplicationContext(),file,new ContactParser());
                readNumbersFromTxt();
                break;

            case CONTACT_SAVE_REQUEST_CODE:
                if(resultCode == RESULT_OK)
                    Toast.makeText(getApplicationContext(),R.string.info_save_canceled,Toast.LENGTH_SHORT).show();
                else {
                    contactIndexToSave++;
                    try {
                        saveContact(contacts.get(contactIndexToSave));
                    }
                    catch (IndexOutOfBoundsException e) {
                        Toast.makeText(getApplicationContext(),R.string.info_save_success,Toast.LENGTH_SHORT).show();
                    }
                }
                break;

            case EDIT_CONTACT_REQUEST_CODE:
                if(resultCode == RESULT_OK && data != null) {
                    int idx = data.getIntExtra(com.mcaliskanyurek.contactsaver.ContactEditActivity.EXTRA_INDEX, -1);
                    String newName = data.getStringExtra(com.mcaliskanyurek.contactsaver.ContactEditActivity.EXTRA_NAME);
                    String newPhone = data.getStringExtra(com.mcaliskanyurek.contactsaver.ContactEditActivity.EXTRA_PHONE);
                    if(idx >=0 && idx < contacts.size()){
                        Contact c = contacts.get(idx);
                        c.setName(newName);
                        c.setNumber(newPhone);
                        adapter.notifyItemChanged(idx);
                    }
                }
                break;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    public void saveContacts(View view) {
        if(!fileReadSuccess && (contacts == null || contacts.isEmpty())){
            // If no file and no manual contacts, let user know
            Toast.makeText(this,R.string.err_file_not_load,Toast.LENGTH_SHORT).show();
            return;
        }
        saveContact(contacts.get(contactIndexToSave));
    }
}
