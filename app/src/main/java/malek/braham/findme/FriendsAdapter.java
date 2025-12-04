package malek.braham.findme;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    private List<Friend> friends;
    private FriendClickListener listener;

    public interface FriendClickListener {
        void onLocationClick(Friend friend);
        void onEditClick(Friend friend);
        void onDeleteClick(Friend friend);
    }

    public FriendsAdapter(FriendClickListener listener, FriendsListActivity friendsListActivity) {
        this.listener = listener;
    }

    public void setFriends(List<Friend> friends) {
        this.friends = friends;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend_card, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friends.get(position);

        holder.tvFriendName.setText(friend.getName());
        holder.tvFriendPhone.setText(friend.getPhone());

        // Set default image or load from storage
        holder.ivFriendImage.setImageResource(R.drawable.ic_person);

        holder.btnLocation.setOnClickListener(v -> listener.onLocationClick(friend));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(friend));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(friend));
    }

    @Override
    public int getItemCount() {
        return friends == null ? 0 : friends.size();
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFriendImage;
        TextView tvFriendName, tvFriendPhone;
        ImageView btnLocation, btnEdit, btnDelete;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFriendImage = itemView.findViewById(R.id.ivFriendImage);
            tvFriendName = itemView.findViewById(R.id.tvFriendName);
            tvFriendPhone = itemView.findViewById(R.id.tvFriendPhone);
            btnLocation = itemView.findViewById(R.id.btnLocation);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}