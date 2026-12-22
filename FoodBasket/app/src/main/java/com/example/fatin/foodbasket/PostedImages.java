package com.example.fatin.foodbasket;

import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;
import android.util.Log;
import android.widget.Toast;

public class PostedImages extends AppCompatActivity {
    RecyclerView recyclerView;
    public static String TAG = "testNotification";
    DatabaseReference databaseReference;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.posted_images);
        recyclerView = (RecyclerView)findViewById(R.id.recycleView);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);

        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setHasFixedSize(true);
        linearLayoutManager.setReverseLayout(true);
        linearLayoutManager.setStackFromEnd(true);


        databaseReference = FirebaseDatabase.getInstance().getReference("users").child("photos");
        FirebaseRecyclerOptions<Post> options = new FirebaseRecyclerOptions.Builder<Post>()
                .setQuery(databaseReference, Post.class)
                .setLifecycleOwner(this)
                .build();

        FirebaseRecyclerAdapter<Post, PostImage> firebase_adapter = new FirebaseRecyclerAdapter<Post, PostImage>(
                options) {
            @NonNull
            @Override
            public PostImage onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                return new PostImage(LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.single_post, parent, false));
            }

            @Override
            protected void onBindViewHolder(@NonNull PostImage viewHolder, int position, @NonNull Post model) {
                final String postKey = getRef(position).getKey();
                viewHolder.setListingDetails(model);
                viewHolder.setDescription(model.getDescription());
                viewHolder.setRoom(model.getBuildingName());
                viewHolder.setBuildName(model.getRoomNum());
                viewHolder.setImage(model.getImage());
                viewHolder.setDate(model.getDate());
                viewHolder.view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent clickPost = new Intent(PostedImages.this,ClaimReport.class);
                        clickPost.putExtra("postKey",postKey);
                        startActivity(clickPost);
                    }
                });
            }

            @Override
            public void onError(@NonNull DatabaseError error) {
                Log.w(TAG, "Could not load listings", error.toException());
                Toast.makeText(PostedImages.this, R.string.listing_feed_unavailable, Toast.LENGTH_LONG).show();
            }

        };
        recyclerView.setAdapter(firebase_adapter);
    }

    public static class PostImage extends RecyclerView.ViewHolder{
        View view;

        public PostImage(View _view) {
            super(_view);
            view = _view;
        }

        public void setRoom(String room_title) {
            TextView post_title = view.findViewById(R.id.post_room_num);
            post_title.setText("Building Name: "+room_title);
        }
        public void setDescription(String _des) {
            TextView post_title = view.findViewById(R.id.post_description);
            post_title.setText("Description: "+_des);
        }
        public void setListingDetails(Post post) {
            setOptionalText(R.id.post_title, post.getTitle(), 0);
            setOptionalText(R.id.post_category, post.getCategory(), R.string.listing_feed_category);
            setOptionalText(R.id.post_food_notes, post.getFoodNotes(), R.string.listing_feed_food_notes);
        }

        private void setOptionalText(int id, String value, int format) {
            TextView label = view.findViewById(id);
            if (TextUtils.isEmpty(value)) {
                label.setText("");
                label.setVisibility(View.GONE);
            } else {
                label.setText(format == 0 ? value : view.getResources().getString(format, value));
                label.setVisibility(View.VISIBLE);
            }
        }

        public void setBuildName(String build_name) {
            TextView post_title = view.findViewById(R.id.post_building_name);
            post_title.setText("Room#: "+build_name);
        }
        public void setDate(String postedDate){
            TextView postedDat = view.findViewById(R.id.postedDate);
            postedDat.setText("Posted on: "+postedDate);

        }
        public void setImage(String image){
            ImageView imageView =view.findViewById(R.id.post_image);
            Picasso.get().load(image).into(imageView);

        }
    }
}



