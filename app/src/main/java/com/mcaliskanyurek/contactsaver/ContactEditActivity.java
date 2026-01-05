package com.mcaliskanyurek.contactsaver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class ContactEditActivity extends AppCompatActivity {

    public static final String EXTRA_INDEX = "extra_index";
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_PHONE = "extra_phone";

    private int index = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_edit);

        Intent i = getIntent();
        index = i.getIntExtra(EXTRA_INDEX, -1);
        String name = i.getStringExtra(EXTRA_NAME);
        String phone = i.getStringExtra(EXTRA_PHONE);

        TextInputEditText etName = findViewById(R.id.edit_name_field);
        TextInputEditText etPhone = findViewById(R.id.edit_phone_field);

        if(name != null) etName.setText(name);
        if(phone != null) etPhone.setText(phone);

        findViewById(R.id.btn_save_edit).setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();
            if(newName.isEmpty() || newPhone.isEmpty()){
                Toast.makeText(this, "Please fill name and phone", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent out = new Intent();
            out.putExtra(EXTRA_INDEX, index);
            out.putExtra(EXTRA_NAME, newName);
            out.putExtra(EXTRA_PHONE, newPhone);
            setResult(RESULT_OK, out);
            finish();
        });
    }
}

