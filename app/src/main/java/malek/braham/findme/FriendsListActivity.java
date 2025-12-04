package malek.braham.findme;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import malek.braham.findme.databinding.ActivityFriendsListBinding;

public class FriendsListActivity extends AppCompatActivity implements FriendsAdapter.FriendClickListener {

    private ActivityFriendsListBinding binding;
    private DatabaseHelper dbHelper;
    private FriendsAdapter adapter;
    private List<Friend> friendList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFriendsListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        // Back button
        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Add friend button
        binding.btnAddFriend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FriendsListActivity.this, AddEditFriendActivity.class));
            }
        });

        // Add first friend button in empty state
        binding.btnAddFirstFriend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FriendsListActivity.this, AddEditFriendActivity.class));
            }
        });

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFriends();
    }

    private void setupRecyclerView() {
        binding.recyclerViewFriends.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FriendsAdapter(this, this);
        binding.recyclerViewFriends.setAdapter(adapter);
    }

    private void loadFriends() {
        friendList = dbHelper.getAllFriends();

        if (friendList.isEmpty()) {
            // Show empty state
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.recyclerViewFriends.setVisibility(View.GONE);
        } else {
            // Show friends list
            binding.emptyState.setVisibility(View.GONE);
            binding.recyclerViewFriends.setVisibility(View.VISIBLE);
            adapter.setFriends(friendList);
        }
    }

    @Override
    public void onLocationClick(Friend friend) {
        Intent intent = new Intent(this, RequestLocationActivity.class);
        intent.putExtra("friend_id", friend.getId());
        intent.putExtra("friend_name", friend.getName());
        intent.putExtra("friend_phone", friend.getPhone());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Friend friend) {
        Intent intent = new Intent(this, AddEditFriendActivity.class);
        intent.putExtra("friend_id", friend.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Friend friend) {
        dbHelper.deleteFriend(friend.getId());
        Toast.makeText(this, friend.getName() + " removed from friends", Toast.LENGTH_SHORT).show();
        loadFriends();
    }
}