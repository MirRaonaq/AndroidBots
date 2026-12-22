package com.example.fatin.foodbasket;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.fatin.foodbasket.notification.Notification;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ImageCapture extends AppCompatActivity {
    private static final String TAG = "ImageCapture";
    private static final int CAPTURE_PHOTO = 1;
    private static final int PICK_PHOTO = 2;
    private static final int NOTIFICATION_PERMISSION = 3;
    private static final int MAX_PHOTO_EDGE = 1024;
    private ImageView imageLabel;
    private EditText title;
    private EditText category;
    private EditText description;
    private EditText building;
    private EditText room;
    private EditText foodNotes;
    private TextView draftStatus;
    private Button share;
    private Bitmap photo;
    private boolean loadingPhoto;
    private boolean posting;
    private ProgressDialog progress;
    private AsyncTask<Bitmap, Void, ListingDraft> draftTask;
    private AsyncTask<Uri, Void, Bitmap> photoTask;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.capture_image);
        imageLabel = findViewById(R.id.imageView);
        title = findViewById(R.id.listingTitle);
        category = findViewById(R.id.listingCategory);
        description = findViewById(R.id.description);
        building = findViewById(R.id.buildingName);
        room = findViewById(R.id.roomNumber);
        foodNotes = findViewById(R.id.foodNotes);
        draftStatus = findViewById(R.id.draftStatus);
        share = findViewById(R.id.buttonShare);
        HideKeyBoard.hideKeyPad(imageLabel, this);
        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareListing();
            }
        });
        if (state != null) {
            photo = state.getParcelable("photo");
            if (photo != null) {
                imageLabel.setImageBitmap(photo);
            }
            for (EditText field : draftFields()) {
                field.setTag(state.getString("suggestion:" + field.getId()));
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id != R.id.action_camera_cature && id != R.id.action_pick_photo) {
            return super.onOptionsItemSelected(item);
        }
        if (posting || loadingPhoto) {
            return true;
        }
        if (id == R.id.action_camera_cature) {
            launchPicker(new Intent(MediaStore.ACTION_IMAGE_CAPTURE), CAPTURE_PHOTO);
        } else {
            Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            picker.addCategory(Intent.CATEGORY_OPENABLE);
            picker.setType("image/*");
            launchPicker(picker, PICK_PHOTO);
        }
        return true;
    }

    private void launchPicker(Intent intent, int requestCode) {
        try {
            startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException error) {
            Log.w(TAG, "No photo picker available", error);
            toast(R.string.photo_unavailable);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || (requestCode != CAPTURE_PHOTO && requestCode != PICK_PHOTO)) {
            return;
        }
        if (requestCode == CAPTURE_PHOTO) {
            Bundle extras = data == null ? null : data.getExtras();
            Object thumbnail = extras == null ? null : extras.get("data");
            acceptPhoto(thumbnail instanceof Bitmap ? (Bitmap) thumbnail : null);
        } else if (data != null && data.getData() != null) {
            loadingPhoto = true;
            share.setEnabled(false);
            photoTask = new AsyncTask<Uri, Void, Bitmap>() {
                @Override
                protected Bitmap doInBackground(Uri... uris) {
                    try {
                        return decodePhoto(uris[0]);
                    } catch (IOException | SecurityException error) {
                        Log.w(TAG, "Could not read the selected photo", error);
                        return null;
                    }
                }

                @Override
                protected void onPostExecute(Bitmap bitmap) {
                    photoTask = null;
                    loadingPhoto = false;
                    share.setEnabled(true);
                    acceptPhoto(bitmap);
                }
            };
            photoTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, data.getData());
        } else {
            toast(R.string.photo_unavailable);
        }
    }

    private Bitmap decodePhoto(Uri uri) throws IOException {
        ContentResolver resolver = getContentResolver();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = resolver.openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, options);
        }
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            throw new IOException("Unrecognized image");
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > MAX_PHOTO_EDGE) {
            options.inSampleSize *= 2;
        }
        try (InputStream input = resolver.openInputStream(uri)) {
            return BitmapFactory.decodeStream(input, null, options);
        }
    }

    private void acceptPhoto(Bitmap bitmap) {
        if (bitmap == null) {
            toast(R.string.photo_unavailable);
            return;
        }
        cancelDraft();
        for (EditText field : draftFields()) {
            if (field.getText().toString().equals(field.getTag())) {
                field.setText("");
            }
            field.setTag(null);
        }
        photo = bitmap;
        imageLabel.setImageBitmap(photo);
        if (BuildConfig.DEBUG) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.draft_prompt_title)
                    .setMessage(R.string.draft_prompt_message)
                    .setPositiveButton(R.string.draft_generate, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            requestDraft();
                        }
                    })
                    .setNegativeButton(R.string.draft_manual, null)
                    .show();
        }
    }

    private void requestDraft() {
        draftStatus.setText(R.string.draft_loading);
        draftTask = new AsyncTask<Bitmap, Void, ListingDraft>() {
            @Override
            protected ListingDraft doInBackground(Bitmap... photos) {
                try {
                    return ListingDraft.request(jpeg(photos[0]));
                } catch (IOException | JSONException error) {
                    Log.w(TAG, "Listing draft unavailable", error);
                    return null;
                }
            }

            @Override
            protected void onPostExecute(ListingDraft draft) {
                draftTask = null;
                if (draft == null) {
                    draftStatus.setText(R.string.draft_unavailable);
                    return;
                }
                fillBlank(title, draft.title);
                fillBlank(category, draft.category);
                fillBlank(description, draft.description);
                draftStatus.setText(R.string.draft_review);
            }
        };
        draftTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, photo);
    }

    private EditText[] draftFields() {
        return new EditText[]{title, category, description};
    }

    private void fillBlank(EditText field, String value) {
        if (text(field).isEmpty()) {
            field.setText(value);
            field.setTag(value);
        }
    }

    private void cancelDraft() {
        if (draftTask != null) {
            draftTask.cancel(true);
            draftTask = null;
        }
        draftStatus.setText("");
    }

    private static byte[] jpeg(Bitmap bitmap) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) {
            throw new IOException("Could not encode photo");
        }
        return output.toByteArray();
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }

    private void shareListing() {
        if (posting || loadingPhoto) {
            return;
        }
        if (photo == null) {
            toast(R.string.listing_photo_required);
            return;
        }
        if (text(title).isEmpty() || text(category).isEmpty() || text(description).isEmpty()
                || text(building).isEmpty() || text(room).isEmpty()) {
            toast(R.string.listing_fields_required);
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            toast(R.string.listing_sign_in_required);
            return;
        }
        byte[] image;
        try {
            image = jpeg(photo);
        } catch (IOException error) {
            postFailed(error);
            return;
        }
        cancelDraft();
        posting = true;
        share.setEnabled(false);
        progress = ProgressDialog.show(this, null, getString(R.string.listing_posting));
        final DatabaseReference listing = FirebaseDatabase.getInstance()
                .getReference("users").child("photos").push();
        final Map<String, Object> values = new HashMap<>();
        values.put("title", text(title));
        values.put("category", text(category));
        values.put("description", text(description));
        values.put("buildingName", text(building));
        values.put("roomNum", text(room));
        values.put("foodNotes", text(foodNotes));
        values.put("date", new SimpleDateFormat("MM-dd-yyyy hh:mm:ss a", Locale.US).format(new Date()));
        values.put("posted_by", user.getEmail().split("@")[0]);
        values.put("claimed", 0);
        values.put("reported", 0);

        StorageReference storage = FirebaseStorage.getInstance().getReference()
                .child("images").child(listing.getKey());
        StorageMetadata metadata = new StorageMetadata.Builder().setContentType("image/jpeg").build();
        storage.putBytes(image, metadata)
                .onSuccessTask(snapshot -> storage.getDownloadUrl())
                .onSuccessTask(download -> {
                    values.put("image", download.toString());
                    return listing.setValue(values);
                })
                .addOnFailureListener(this::postFailed)
                .addOnSuccessListener(unused -> {
                    FirebaseMessaging.getInstance().subscribeToTopic("all")
                            .addOnFailureListener(error -> Log.w(TAG, "Could not subscribe to listing updates", error));
                    if (!isFinishing() && !isDestroyed()) {
                        progress.dismiss();
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                                != PackageManager.PERMISSION_GRANTED
                                && !getPreferences(MODE_PRIVATE).getBoolean("askedForNotifications", false)) {
                            getPreferences(MODE_PRIVATE).edit().putBoolean("askedForNotifications", true).apply();
                            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                                    NOTIFICATION_PERMISSION);
                        } else {
                            openListings();
                        }
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION) {
            openListings();
        }
    }

    private void openListings() {
        Notification.showPostConfirmation(getApplicationContext());
        startActivity(new Intent(this, PostedImages.class));
        finish();
    }

    private void postFailed(Exception error) {
        Log.w(TAG, "Could not share listing", error);
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (progress != null) {
            progress.dismiss();
        }
        posting = false;
        share.setEnabled(true);
        toast(R.string.listing_post_failed);
    }

    private void toast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putParcelable("photo", photo);
        for (EditText field : draftFields()) {
            state.putString("suggestion:" + field.getId(), (String) field.getTag());
        }
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        cancelDraft();
        if (photoTask != null) {
            photoTask.cancel(true);
        }
        if (progress != null) {
            progress.dismiss();
        }
        super.onDestroy();
    }
}
