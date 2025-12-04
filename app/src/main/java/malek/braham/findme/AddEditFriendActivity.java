package malek.braham.findme;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import malek.braham.findme.databinding.ActivityAddEditFriendBinding;

public class AddEditFriendActivity extends AppCompatActivity {

    private ActivityAddEditFriendBinding binding;
    private DatabaseHelper dbHelper;
    private int friendId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditFriendBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Check if editing existing friend
        friendId = getIntent().getIntExtra("friend_id", -1);
        if (friendId != -1) {
            binding.tvTitle.setText("Edit Friend");
            loadFriendData();
        }

        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFriend();
            }
        });
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loadFriendData() {
        Friend friend = dbHelper.getFriendById(friendId);
        if (friend != null) {
            binding.etName.setText(friend.getName());
            binding.etPhone.setText(friend.getPhone());
        }
    }

    private void saveFriend() {
        String name = binding.etName.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Friend friend = new Friend(name, phone);

        if (friendId != -1) {
            // Update existing friend
            friend.setId(friendId);
            dbHelper.updateFriend(friend);
        } else {
            // Add new friend
            dbHelper.addFriend(friend);
        }

        Toast.makeText(this, "Friend saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}