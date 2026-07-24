package com.example.hall_management_app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileFragment extends Fragment {

    private ImageView ivProfile;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);

        ivProfile = view.findViewById(R.id.ivProfileImage);
        FloatingActionButton fabEdit = view.findViewById(R.id.fabEditPhoto);
        TextView tvName = view.findViewById(R.id.tvProfileName);
        TextView tvId = view.findViewById(R.id.tvProfileId);
        TextView tvHall = view.findViewById(R.id.tvProfileHall);
        TextView tvRoom = view.findViewById(R.id.tvProfileRoom);
        SwitchMaterial switchDark = view.findViewById(R.id.switchDarkMode);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        // Load saved photo
        String base64Image = prefs.getString("profile_image", "");
        if (!base64Image.isEmpty()) {
            byte[] decodedString = Base64.decode(base64Image, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            ivProfile.setImageBitmap(decodedByte);
        }

        // Set user data
        tvName.setText(prefs.getString("full_name", "N/A"));
        tvId.setText("ID: " + prefs.getString("student_id", "N/A"));
        tvHall.setText("Hall: " + prefs.getString("hall_name", "Pending"));
        tvRoom.setText("Room: " + prefs.getString("room_no", "N/A"));

        // Image Picker Initialization
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            InputStream inputStream = getActivity().getContentResolver().openInputStream(imageUri);
                            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                            ivProfile.setImageBitmap(bitmap);
                            
                            // Save as Base64
                            String encodedImage = encodeImage(bitmap);
                            prefs.edit().putString("profile_image", encodedImage).apply();
                            Toast.makeText(getContext(), "Profile photo updated!", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
        );

        fabEdit.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Dark Mode Logic
        SharedPreferences settings = getActivity().getSharedPreferences("Settings", Context.MODE_PRIVATE);
        boolean isDarkMode = settings.getBoolean("dark_mode", false);
        switchDark.setChecked(isDarkMode);

        switchDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.edit().putBoolean("dark_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent intent = new Intent(getActivity(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private String encodeImage(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos); // compress to reduce size
        byte[] b = baos.toByteArray();
        return Base64.encodeToString(b, Base64.DEFAULT);
    }
}