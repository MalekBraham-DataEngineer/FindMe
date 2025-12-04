package malek.braham.findme;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import malek.braham.findme.databinding.ActivityMyProfileBinding;

public class MyProfileActivity extends AppCompatActivity {

    private ActivityMyProfileBinding binding;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Bitmap selectedImageBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleEditMode();
            }
        });

        binding.btnChangeImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickImageFromGallery();
            }
        });

        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile();
            }
        });
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Load saved profile if exists
        loadProfile();
    }

    private void toggleEditMode() {
        boolean isEditable = binding.etName.isEnabled();
        binding.etName.setEnabled(!isEditable);
        binding.etPhone.setEnabled(!isEditable);
        binding.btnChangeImage.setVisibility(isEditable ? View.GONE : View.VISIBLE);
        binding.btnSave.setVisibility(isEditable ? View.GONE : View.VISIBLE);
        binding.btnEdit.setText(isEditable ? "Edit" : "Cancel");
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                selectedImageBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                binding.ivProfile.setImageBitmap(selectedImageBitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveProfile() {
        String name = binding.etName.getText().toString();
        String phone = binding.etPhone.getText().toString();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to SharedPreferences
        getSharedPreferences("MyProfile", MODE_PRIVATE)
                .edit()
                .putString("name", name)
                .putString("phone", phone)
                .putBoolean("hasImage", selectedImageBitmap != null)
                .apply();

        // Save image if exists (in real app, save to file storage)

        Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show();
        toggleEditMode();
    }

    private void loadProfile() {
        String name = getSharedPreferences("MyProfile", MODE_PRIVATE).getString("name", "");
        String phone = getSharedPreferences("MyProfile", MODE_PRIVATE).getString("phone", "");

        binding.etName.setText(name);
        binding.etPhone.setText(phone);

        if (name.isEmpty() && phone.isEmpty()) {
            // First time, enable edit mode
            binding.etName.setEnabled(true);
            binding.etPhone.setEnabled(true);
            binding.btnChangeImage.setVisibility(View.VISIBLE);
            binding.btnSave.setVisibility(View.VISIBLE);
            binding.btnEdit.setText("Cancel");
        }
    }
}