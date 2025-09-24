////package com.SIMATS.hope;
////
////import android.content.Intent;
////import android.os.Bundle;
////import android.widget.Button;
////
////import androidx.appcompat.app.AppCompatActivity;
////
////public class UploadReceiptActivity extends AppCompatActivity {
////
////    private Button btnBackToDonations;
////
////    @Override
////    protected void onCreate(Bundle savedInstanceState) {
////        super.onCreate(savedInstanceState);
////        setContentView(R.layout.upload_receipt_volunteer);
////
////        // Initialize the button - THIS WAS MISSING!
////        btnBackToDonations = findViewById(R.id.btnBackToDonations);
////
////        btnBackToDonations.setOnClickListener(v -> {
////            // Navigate back to DonationListActivity_volunteer
////            Intent intent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
////            startActivity(intent);
////            finish(); // Close current activity
////        });
////
////        // Get the donation ID passed from DonationListActivity_volunteer
////        Intent intent = getIntent();
////        if (intent != null && intent.hasExtra("donation_id")) {
////            int donationId = intent.getIntExtra("donation_id", -1);
////            // You can use this donationId to pre-fill fields or for API calls
////        }
////    }
////
////    @Override
////    public void onBackPressed() {
////        // Override back button to navigate back to DonationListActivity_volunteer
////        Intent intent = new Intent(this, DonationListActivity_volunteer.class);
////        startActivity(intent);
////        finish();
////        super.onBackPressed();
////    }
////}
////package com.SIMATS.hope;
////
////import android.content.Intent;
////import android.net.Uri;
////import android.os.Bundle;
////import android.util.Log;
////import android.widget.Button;
////import android.widget.EditText;
////import android.widget.TextView;
////import android.widget.Toast;
////
////import androidx.annotation.Nullable;
////import androidx.appcompat.app.AppCompatActivity;
////
////import com.SIMATS.hope.R;
////
////import java.io.File;
////import java.io.IOException;
////
////import okhttp3.MediaType;
////import okhttp3.MultipartBody;
////import okhttp3.RequestBody;
////import retrofit2.Call;
////import retrofit2.Callback;
////import retrofit2.Response;
////
////public class UploadReceiptActivity extends AppCompatActivity {
////
////    private Button btnBackToDonations, btnUpload, btnSelectFile;
////    private EditText etDonationId, etPurpose, etRemarks, etAmountDonated, etAmountUsed, etItemDescription, etQuantity;
////    private TextView tvSelectedFileName;
////    private PrefManager prefManager;
////    private ApiService apiService;
////
////    private int donationId;
////    private int volunteerId;
////    private int userId;
////
////    private Uri fileUri;
////    private static final int PICK_FILE_REQUEST = 1;
////
////    @Override
////    protected void onCreate(Bundle savedInstanceState) {
////        super.onCreate(savedInstanceState);
////        setContentView(R.layout.upload_receipt_volunteer);
////
////        prefManager = new PrefManager(this);
////        apiService = ApiClient.getClient().create(ApiService.class);
////
////        // Initialize views
////        initViews();
////
////        // Get the donation ID passed from DonationListActivity_volunteer
////        Intent intent = getIntent();
////        if (intent != null && intent.hasExtra("donation_id")) {
////            donationId = intent.getIntExtra("donation_id", -1);
////            etDonationId.setText(String.valueOf(donationId));
////            etDonationId.setEnabled(false);
////        }
////
////        // Get volunteer ID and user ID from shared preferences
////        volunteerId = prefManager.getVolunteerId();
////        userId = prefManager.getUserId();
////
////        // Set up button listeners
////        btnSelectFile.setOnClickListener(v -> selectFile());
////        btnUpload.setOnClickListener(v -> uploadReceipt());
////
////        btnBackToDonations.setOnClickListener(v -> {
////            Intent backIntent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
////            startActivity(backIntent);
////            finish();
////        });
////    }
////
////    private void initViews() {
////        btnBackToDonations = findViewById(R.id.btnBackToDonations);
////        btnUpload = findViewById(R.id.btnUpload);
////        btnSelectFile = findViewById(R.id.btnSelectFile);
////        etDonationId = findViewById(R.id.etDonationId);
////        etPurpose = findViewById(R.id.etPurpose);
////        etRemarks = findViewById(R.id.etRemarks);
////        etAmountDonated = findViewById(R.id.etAmountDonated);
////        etAmountUsed = findViewById(R.id.etAmountUsed);
////        etItemDescription = findViewById(R.id.etItemDescription);
////        etQuantity = findViewById(R.id.etQuantity);
////        tvSelectedFileName = findViewById(R.id.tvSelectedFileName);
////    }
////
////    private void selectFile() {
////        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
////        intent.setType("image/*");
////        intent.addCategory(Intent.CATEGORY_OPENABLE);
////        startActivityForResult(Intent.createChooser(intent, "Select Proof Image"), PICK_FILE_REQUEST);
////    }
////
////    @Override
////    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
////        super.onActivityResult(requestCode, resultCode, data);
////        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
////            fileUri = data.getData();
////            if (fileUri != null) {
////                String fileName = getFileNameFromUri(fileUri);
////                tvSelectedFileName.setText(fileName);
////            }
////        }
////    }
////
////    private String getFileNameFromUri(Uri uri) {
////        String result = null;
////        if (uri.getScheme().equals("content")) {
////            try (var cursor = getContentResolver().query(uri, null, null, null, null)) {
////                if (cursor != null && cursor.moveToFirst()) {
////                    result = cursor.getString(cursor.getColumnIndexOrThrow("_display_name"));
////                }
////            }
////        }
////        if (result == null) {
////            result = uri.getPath();
////            int cut = result.lastIndexOf('/');
////            if (cut != -1) {
////                result = result.substring(cut + 1);
////            }
////        }
////        return result;
////    }
////
////    private void uploadReceipt() {
////        String purpose = etPurpose.getText().toString().trim();
////        String remarks = etRemarks.getText().toString().trim();
////        String amountDonatedStr = etAmountDonated.getText().toString().trim();
////        String amountUsedStr = etAmountUsed.getText().toString().trim();
////        String itemDescription = etItemDescription.getText().toString().trim();
////        String quantityStr = etQuantity.getText().toString().trim();
////
////        // Validate required fields
////        if (purpose.isEmpty()) {
////            etPurpose.setError("Purpose is required");
////            etPurpose.requestFocus();
////            return;
////        }
////
////        if (fileUri == null) {
////            Toast.makeText(this, "Please select a proof image", Toast.LENGTH_SHORT).show();
////            return;
////        }
////
////        // Parse numeric values
////        double amountDonated = 0;
////        double amountUsed = 0;
////        int quantity = 0;
////
////        try {
////            if (!amountDonatedStr.isEmpty()) amountDonated = Double.parseDouble(amountDonatedStr);
////            if (!amountUsedStr.isEmpty()) amountUsed = Double.parseDouble(amountUsedStr);
////            if (!quantityStr.isEmpty()) quantity = Integer.parseInt(quantityStr);
////        } catch (NumberFormatException e) {
////            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
////            return;
////        }
////
////        // Create RequestBody objects for text fields
////        RequestBody donationIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(donationId));
////        RequestBody volunteerIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(volunteerId));
////        RequestBody userIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
////        RequestBody purposeBody = RequestBody.create(MediaType.parse("text/plain"), purpose);
////        RequestBody remarksBody = RequestBody.create(MediaType.parse("text/plain"), remarks);
////        RequestBody amountDonatedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountDonated));
////        RequestBody amountUsedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountUsed));
////        RequestBody itemDescriptionBody = RequestBody.create(MediaType.parse("text/plain"), itemDescription);
////        RequestBody quantityBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(quantity));
////
////        // Prepare file for upload
////        MultipartBody.Part filePart;
////        try {
////            File file = new File(getRealPathFromURI(fileUri));
////            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
////            filePart = MultipartBody.Part.createFormData("receipt_file", file.getName(), requestFile);
////        } catch (Exception e) {
////            Toast.makeText(this, "Error preparing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
////            return;
////        }
////
////        // Show loading
////        btnUpload.setEnabled(false);
////        btnUpload.setText("Uploading...");
////
////        // Make API call
////        Call<UploadResponse> call = apiService.uploadReceipt(
////                donationIdBody, volunteerIdBody, userIdBody, purposeBody, remarksBody,
////                amountDonatedBody, amountUsedBody, itemDescriptionBody, quantityBody,
////                filePart
////        );
////
////        call.enqueue(new Callback<UploadResponse>() {
////            @Override
////            public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
////                btnUpload.setEnabled(true);
////                btnUpload.setText("Upload Receipt");
////
////                if (response.isSuccessful() && response.body() != null) {
////                    UploadResponse uploadResponse = response.body();
////                    if ("success".equals(uploadResponse.getStatus())) {
////                        Toast.makeText(UploadReceiptActivity.this, uploadResponse.getMessage(), Toast.LENGTH_SHORT).show();
////
////                        // Navigate back to donations list
////                        Intent intent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
////                        startActivity(intent);
////                        finish();
////                    } else {
////                        Toast.makeText(UploadReceiptActivity.this, uploadResponse.getMessage(), Toast.LENGTH_SHORT).show();
////                    }
////                } else {
////                    // Handle non-JSON response or server errors
////                    try {
////                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
////                        Log.e("UploadError", "Server response: " + errorBody);
////                        Toast.makeText(UploadReceiptActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
////                    } catch (IOException e) {
////                        Toast.makeText(UploadReceiptActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
////                    }
////                }
////            }
////
////            @Override
////            public void onFailure(Call<UploadResponse> call, Throwable t) {
////                btnUpload.setEnabled(true);
////                btnUpload.setText("Upload Receipt");
////                Log.e("UploadError", "Network error: " + t.getMessage());
////                Toast.makeText(UploadReceiptActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
////            }
////        });
////    }
////
////    private String getRealPathFromURI(Uri fileUri) {
////    }
////
////    @Override
////    public void onBackPressed() {
////        Intent intent = new Intent(this, DonationListActivity_volunteer.class);
////        startActivity(intent);
////        finish();
////        super.onBackPressed();
////    }
////}
//package com.SIMATS.hope;
//
//import android.content.Intent;
//import android.database.Cursor;
//import android.net.Uri;
//import android.os.Bundle;
//import android.provider.MediaStore;
//import android.util.Log;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//
//import java.io.File;
//import java.io.IOException;
//
//import okhttp3.MediaType;
//import okhttp3.MultipartBody;
//import okhttp3.RequestBody;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class UploadReceiptActivity extends AppCompatActivity {
//
//    private Button btnBackToDonations, btnUpload, btnSelectFile;
//    private EditText etDonationId, etPurpose, etRemarks, etAmountDonated, etAmountUsed, etItemDescription, etQuantity;
//    private TextView tvSelectedFileName;
//    private PrefManager prefManager;
//    private ApiService apiService;
//
//    private int donationId;
//    private int volunteerId;
//    private int userId;
//
//    private Uri fileUri;
//    private static final int PICK_FILE_REQUEST = 1;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.upload_receipt_volunteer);
//
//        prefManager = new PrefManager(this);
//        apiService = ApiClient.getClient().create(ApiService.class);
//
//        // Initialize views
//        initViews();
//
//        // Get the donation ID passed from DonationListActivity_volunteer
//        Intent intent = getIntent();
//        if (intent != null && intent.hasExtra("donation_id")) {
//            donationId = intent.getIntExtra("donation_id", -1);
//            etDonationId.setText(String.valueOf(donationId));
//            etDonationId.setEnabled(false);
//        }
//
//        // Get volunteer ID and user ID from shared preferences
//        volunteerId = prefManager.getVolunteerId();
//        userId = prefManager.getUserId();
//
//        // Set up button listeners
//        btnSelectFile.setOnClickListener(v -> selectFile());
//        btnUpload.setOnClickListener(v -> uploadReceipt());
//
//        btnBackToDonations.setOnClickListener(v -> {
//            Intent backIntent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
//            startActivity(backIntent);
//            finish();
//        });
//    }
//
//    private void initViews() {
//        btnBackToDonations = findViewById(R.id.btnBackToDonations);
//        btnUpload = findViewById(R.id.btnUpload);
//        btnSelectFile = findViewById(R.id.btnSelectFile);
//        etDonationId = findViewById(R.id.etDonationId);
//        etPurpose = findViewById(R.id.etPurpose);
//        etRemarks = findViewById(R.id.etRemarks);
//        etAmountDonated = findViewById(R.id.etAmountDonated);
//        etAmountUsed = findViewById(R.id.etAmountUsed);
//        etItemDescription = findViewById(R.id.etItemDescription);
//        etQuantity = findViewById(R.id.etQuantity);
//        tvSelectedFileName = findViewById(R.id.tvSelectedFileName);
//    }
//
//    private void selectFile() {
//        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//        intent.setType("image/*");
//        intent.addCategory(Intent.CATEGORY_OPENABLE);
//        startActivityForResult(Intent.createChooser(intent, "Select Proof Image"), PICK_FILE_REQUEST);
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
//            fileUri = data.getData();
//            if (fileUri != null) {
//                String fileName = getFileNameFromUri(fileUri);
//                tvSelectedFileName.setText(fileName);
//            }
//        }
//    }
//
//    private String getFileNameFromUri(Uri uri) {
//        String result = null;
//        if (uri.getScheme().equals("content")) {
//            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
//                if (cursor != null && cursor.moveToFirst()) {
//                    int displayNameIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
//                    if (displayNameIndex != -1) {
//                        result = cursor.getString(displayNameIndex);
//                    }
//                }
//            } catch (Exception e) {
//                Log.e("UploadError", "Error getting file name: " + e.getMessage());
//            }
//        }
//        if (result == null) {
//            result = uri.getLastPathSegment();
//        }
//        return result;
//    }
//
//    private String getRealPathFromURI(Uri uri) {
//        String path = null;
//        try {
//            // Try to get the path using ContentResolver
//            String[] projection = {MediaStore.Images.Media.DATA};
//            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
//
//            if (cursor != null && cursor.moveToFirst()) {
//                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
//                path = cursor.getString(column_index);
//                cursor.close();
//            }
//
//            // If still null, try to get the path from the URI directly
//            if (path == null) {
//                path = uri.getPath();
//            }
//        } catch (Exception e) {
//            Log.e("UploadError", "Error getting file path: " + e.getMessage());
//            path = uri.getPath(); // Fallback to URI path
//        }
//        return path;
//    }
//
//private void uploadReceipt() {
//        String purpose = etPurpose.getText().toString().trim();
//        String remarks = etRemarks.getText().toString().trim();
//        String amountDonatedStr = etAmountDonated.getText().toString().trim();
//        String amountUsedStr = etAmountUsed.getText().toString().trim();
//        String itemDescription = etItemDescription.getText().toString().trim();
//        String quantityStr = etQuantity.getText().toString().trim();
//
//        // Validate required fields
//        if (purpose.isEmpty()) {
//            etPurpose.setError("Purpose is required");
//            etPurpose.requestFocus();
//            return;
//        }
//
//        if (fileUri == null) {
//            Toast.makeText(this, "Please select a proof image", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Parse numeric values
//        double amountDonated = 0;
//        double amountUsed = 0;
//        int quantity = 0;
//
//        try {
//            if (!amountDonatedStr.isEmpty()) amountDonated = Double.parseDouble(amountDonatedStr);
//            if (!amountUsedStr.isEmpty()) amountUsed = Double.parseDouble(amountUsedStr);
//            if (!quantityStr.isEmpty()) quantity = Integer.parseInt(quantityStr);
//        } catch (NumberFormatException e) {
//            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Create RequestBody objects for text fields
//        // NOTE: We're NOT sending user_id anymore - PHP will get it from the donation
//        RequestBody donationIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(donationId));
//        RequestBody volunteerIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(volunteerId));
//        RequestBody purposeBody = RequestBody.create(MediaType.parse("text/plain"), purpose);
//        RequestBody remarksBody = RequestBody.create(MediaType.parse("text/plain"), remarks);
//        RequestBody amountDonatedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountDonated));
//        RequestBody amountUsedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountUsed));
//        RequestBody itemDescriptionBody = RequestBody.create(MediaType.parse("text/plain"), itemDescription);
//        RequestBody quantityBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(quantity));
//
//        // Prepare file for upload
//        MultipartBody.Part filePart;
//        try {
//            String filePath = getRealPathFromURI(fileUri);
//            if (filePath == null) {
//                Toast.makeText(this, "Could not get file path", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            File file = new File(filePath);
//            if (!file.exists()) {
//                Toast.makeText(this, "File does not exist", Toast.LENGTH_SHORT).show();
//                return;
//            }
//
//            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
//            filePart = MultipartBody.Part.createFormData("receipt_file", file.getName(), requestFile);
//        } catch (Exception e) {
//            Toast.makeText(this, "Error preparing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Show loading
//        btnUpload.setEnabled(false);
//        btnUpload.setText("Uploading...");
//
//        // Make API call - NOTE: We're NOT sending user_id anymore
//        Call<UploadResponse> call = apiService.uploadReceipt(
//                donationIdBody, volunteerIdBody, purposeBody, remarksBody,
//                amountDonatedBody, amountUsedBody, itemDescriptionBody, quantityBody,
//                filePart
//        );
//
//        call.enqueue(new Callback<UploadResponse>() {
//            @Override
//            public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
//                btnUpload.setEnabled(true);
//                btnUpload.setText("Upload Receipt");
//
//                if (response.isSuccessful() && response.body() != null) {
//                    UploadResponse uploadResponse = response.body();
//                    if ("success".equals(uploadResponse.getStatus())) {
//                        Toast.makeText(UploadReceiptActivity.this, uploadResponse.getMessage(), Toast.LENGTH_SHORT).show();
//
//                        // Navigate back to donations list
//                        Intent intent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
//                        startActivity(intent);
//                        finish();
//                    } else {
//                        // Show specific error message from server
//                        String errorMessage = uploadResponse.getMessage();
//                        Toast.makeText(UploadReceiptActivity.this, errorMessage, Toast.LENGTH_LONG).show();
//
//                        // Log the error for debugging
//                        Log.e("UploadError", "Server error: " + errorMessage);
//                    }
//                } else {
//                    // Handle non-JSON response or server errors
//                    try {
//                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
//                        Log.e("UploadError", "Server response: " + errorBody);
//
//                        if (errorBody.contains("foreign key") || errorBody.contains("constraint")) {
//                            Toast.makeText(UploadReceiptActivity.this, "Database error: Invalid IDs detected. Please contact administrator.", Toast.LENGTH_LONG).show();
//                        } else {
//                            Toast.makeText(UploadReceiptActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
//                        }
//                    } catch (IOException e) {
//                        Toast.makeText(UploadReceiptActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
//                    }
//                }
//            }
//
//            @Override
//            public void onFailure(Call<UploadResponse> call, Throwable t) {
//                btnUpload.setEnabled(true);
//                btnUpload.setText("Upload Receipt");
//                Log.e("UploadError", "Network error: " + t.getMessage());
//                Toast.makeText(UploadReceiptActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//
//    @Override
//    public void onBackPressed() {
//        Intent intent = new Intent(this, DonationListActivity_volunteer.class);
//        startActivity(intent);
//        finish();
//        super.onBackPressed();
//    }
//}
package com.SIMATS.hope;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadReceiptActivity extends AppCompatActivity {

    private Button btnBackToDonations, btnUpload, btnSelectFile;
    private EditText etDonationId, etPurpose, etRemarks, etAmountDonated, etAmountUsed, etItemDescription, etQuantity;
    private TextView tvSelectedFileName;
    private Spinner spinnerQuantityUnit;
    private PrefManager prefManager;
    private ApiService apiService;

    private int donationId;
    private int volunteerId;
    private int userId;
    private String selectedUnit = "";

    private Uri fileUri;
    private static final int PICK_FILE_REQUEST = 1;

    // Validation patterns
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern QUANTITY_PATTERN = Pattern.compile("^\\d+(\\.\\d{1,3})?$");
    private static final Pattern PURPOSE_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s.,!?-]{10,200}$");
    private static final Pattern REMARKS_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s.,!?-]{0,500}$");
    private static final Pattern ITEM_DESCRIPTION_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s.,!?-]{0,200}$");

    // Available units
    private final List<String> quantityUnits = Arrays.asList(
            "Select Unit", "kg", "g", "lb", "oz", "liters", "ml",
            "pieces", "packs", "boxes", "units", "meters", "cm",
            "dozens", "pairs", "sets", "bottles", "cans", "bags"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.upload_receipt_volunteer);

        prefManager = new PrefManager(this);
        apiService = ApiClient.getClient().create(ApiService.class);

        // Initialize views
        initViews();

        // Setup quantity unit spinner
        setupQuantitySpinner();

        // Get the donation ID passed from DonationListActivity_volunteer
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("donation_id")) {
            donationId = intent.getIntExtra("donation_id", -1);
            etDonationId.setText(String.valueOf(donationId));
            etDonationId.setEnabled(false);
        }

        // Get volunteer ID and user ID from shared preferences
        volunteerId = prefManager.getVolunteerId();
        userId = prefManager.getUserId();

        // Set up button listeners
        btnSelectFile.setOnClickListener(v -> selectFile());
        btnUpload.setOnClickListener(v -> uploadReceipt());

        btnBackToDonations.setOnClickListener(v -> {
            Intent backIntent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
            startActivity(backIntent);
            finish();
        });

        // Add text watchers for real-time validation
        setupTextWatchers();
    }

    private void initViews() {
        btnBackToDonations = findViewById(R.id.btnBackToDonations);
        btnUpload = findViewById(R.id.btnUpload);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        etDonationId = findViewById(R.id.etDonationId);
        etPurpose = findViewById(R.id.etPurpose);
        etRemarks = findViewById(R.id.etRemarks);
        etAmountDonated = findViewById(R.id.etAmountDonated);
        etAmountUsed = findViewById(R.id.etAmountUsed);
        etItemDescription = findViewById(R.id.etItemDescription);
        etQuantity = findViewById(R.id.etQuantity);
        tvSelectedFileName = findViewById(R.id.tvSelectedFileName);
        spinnerQuantityUnit = findViewById(R.id.spinnerQuantityUnit);
    }

    private void setupQuantitySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, quantityUnits);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuantityUnit.setAdapter(adapter);

        spinnerQuantityUnit.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedUnit = quantityUnits.get(position);
                // Validate if "Select Unit" is selected when quantity has value
                validateQuantityAndUnit();

                // Set error on spinner if "Select Unit" is chosen but quantity has value
                if (!TextUtils.isEmpty(etQuantity.getText().toString().trim()) &&
                        ("Select Unit".equals(selectedUnit) || selectedUnit.isEmpty())) {
                    if (view != null && view instanceof TextView) {
                        ((TextView) view).setError("Please select a unit");
                    }
                } else {
                    if (view != null && view instanceof TextView) {
                        ((TextView) view).setError(null);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedUnit = "";
            }
        });
    }

    private void setupTextWatchers() {
        // Quantity text watcher
        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateQuantity(s.toString());
                validateQuantityAndUnit();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Amount donated text watcher
        etAmountDonated.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateAmount(s.toString(), etAmountDonated, "Amount Donated");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Amount used text watcher
        etAmountUsed.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateAmount(s.toString(), etAmountUsed, "Amount Used");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Purpose text watcher
        etPurpose.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePurpose(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Remarks text watcher
        etRemarks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateRemarks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Item description text watcher
        etItemDescription.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateItemDescription(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void validateQuantity(String quantity) {
        if (TextUtils.isEmpty(quantity)) {
            etQuantity.setError(null);
            return;
        }

        if (!QUANTITY_PATTERN.matcher(quantity).matches()) {
            etQuantity.setError("Enter valid quantity (e.g., 10 or 10.5)");
        } else {
            try {
                double qty = Double.parseDouble(quantity);
                if (qty <= 0) {
                    etQuantity.setError("Quantity must be greater than 0");
                } else if (qty > 1000000) {
                    etQuantity.setError("Quantity too large");
                } else {
                    etQuantity.setError(null);
                }
            } catch (NumberFormatException e) {
                etQuantity.setError("Invalid quantity format");
            }
        }
    }

    private void validateQuantityAndUnit() {
        String quantity = etQuantity.getText().toString().trim();
        if (!TextUtils.isEmpty(quantity) && ("Select Unit".equals(selectedUnit) || selectedUnit.isEmpty())) {
            // Show error on spinner
            View selectedView = spinnerQuantityUnit.getSelectedView();
            if (selectedView != null && selectedView instanceof TextView) {
                ((TextView) selectedView).setError("Please select a unit");
            }
        } else {
            // Clear error from spinner
            View selectedView = spinnerQuantityUnit.getSelectedView();
            if (selectedView != null && selectedView instanceof TextView) {
                ((TextView) selectedView).setError(null);
            }
        }
    }

    private void validateAmount(String amount, EditText editText, String fieldName) {
        if (TextUtils.isEmpty(amount)) {
            editText.setError(null);
            return;
        }

        if (!AMOUNT_PATTERN.matcher(amount).matches()) {
            editText.setError("Enter valid amount (e.g., 100 or 100.50)");
        } else {
            try {
                double amt = Double.parseDouble(amount);
                if (amt < 0) {
                    editText.setError(fieldName + " cannot be negative");
                } else if (amt > 10000000) {
                    editText.setError(fieldName + " too large");
                } else {
                    editText.setError(null);
                }
            } catch (NumberFormatException e) {
                editText.setError("Invalid amount format");
            }
        }
    }

    private void validatePurpose(String purpose) {
        if (TextUtils.isEmpty(purpose)) {
            etPurpose.setError("Purpose is required");
            return;
        }

        if (purpose.length() < 10) {
            etPurpose.setError("Purpose must be at least 10 characters");
        } else if (purpose.length() > 200) {
            etPurpose.setError("Purpose too long (max 200 characters)");
        } else if (!PURPOSE_PATTERN.matcher(purpose).matches()) {
            etPurpose.setError("Use only letters, numbers, spaces and basic punctuation");
        } else {
            etPurpose.setError(null);
        }
    }

    private void validateRemarks(String remarks) {
        if (!TextUtils.isEmpty(remarks) && remarks.length() > 500) {
            etRemarks.setError("Remarks too long (max 500 characters)");
        } else if (!TextUtils.isEmpty(remarks) && !REMARKS_PATTERN.matcher(remarks).matches()) {
            etRemarks.setError("Use only letters, numbers, spaces and basic punctuation");
        } else {
            etRemarks.setError(null);
        }
    }

    private void validateItemDescription(String description) {
        if (!TextUtils.isEmpty(description) && description.length() > 200) {
            etItemDescription.setError("Description too long (max 200 characters)");
        } else if (!TextUtils.isEmpty(description) && !ITEM_DESCRIPTION_PATTERN.matcher(description).matches()) {
            etItemDescription.setError("Use only letters, numbers, spaces and basic punctuation");
        } else {
            etItemDescription.setError(null);
        }
    }

    private boolean validateAllFields() {
        String purpose = etPurpose.getText().toString().trim();
        String amountDonatedStr = etAmountDonated.getText().toString().trim();
        String amountUsedStr = etAmountUsed.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        // Validate purpose
        if (purpose.isEmpty()) {
            etPurpose.setError("Purpose is required");
            etPurpose.requestFocus();
            return false;
        }

        // Validate file
        if (fileUri == null) {
            Toast.makeText(this, "Please select a proof image", Toast.LENGTH_SHORT).show();
            btnSelectFile.requestFocus();
            return false;
        }

        // Validate amounts
        if (!amountDonatedStr.isEmpty()) {
            try {
                double amountDonated = Double.parseDouble(amountDonatedStr);
                if (amountDonated < 0) {
                    etAmountDonated.setError("Amount cannot be negative");
                    etAmountDonated.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                etAmountDonated.setError("Invalid amount format");
                etAmountDonated.requestFocus();
                return false;
            }
        }

        if (!amountUsedStr.isEmpty()) {
            try {
                double amountUsed = Double.parseDouble(amountUsedStr);
                if (amountUsed < 0) {
                    etAmountUsed.setError("Amount cannot be negative");
                    etAmountUsed.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                etAmountUsed.setError("Invalid amount format");
                etAmountUsed.requestFocus();
                return false;
            }
        }

        // Validate quantity and unit
        if (!quantityStr.isEmpty()) {
            try {
                double quantity = Double.parseDouble(quantityStr);
                if (quantity <= 0) {
                    etQuantity.setError("Quantity must be greater than 0");
                    etQuantity.requestFocus();
                    return false;
                }

                if ("Select Unit".equals(selectedUnit) || selectedUnit.isEmpty()) {
                    Toast.makeText(this, "Please select a unit for quantity", Toast.LENGTH_SHORT).show();
                    spinnerQuantityUnit.requestFocus();
                    return false;
                }
            } catch (NumberFormatException e) {
                etQuantity.setError("Invalid quantity format");
                etQuantity.requestFocus();
                return false;
            }
        }

        // Check if any field has error
        if (etPurpose.getError() != null || etAmountDonated.getError() != null ||
                etAmountUsed.getError() != null || etQuantity.getError() != null ||
                etRemarks.getError() != null || etItemDescription.getError() != null) {
            Toast.makeText(this, "Please fix validation errors", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void selectFile() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Proof Image"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            if (fileUri != null) {
                String fileName = getFileNameFromUri(fileUri);
                tvSelectedFileName.setText(fileName);

                // Validate file size (max 10MB)
                try {
                    String filePath = getRealPathFromURI(fileUri);
                    if (filePath != null) {
                        File file = new File(filePath);
                        long fileSize = file.length();
                        if (fileSize > 10 * 1024 * 1024) { // 10MB limit
                            Toast.makeText(this, "File size too large (max 10MB)", Toast.LENGTH_LONG).show();
                            fileUri = null;
                            tvSelectedFileName.setText("No file selected");
                        }
                    }
                } catch (Exception e) {
                    Log.e("UploadError", "Error checking file size: " + e.getMessage());
                }
            }
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int displayNameIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
                    if (displayNameIndex != -1) {
                        result = cursor.getString(displayNameIndex);
                    }
                }
            } catch (Exception e) {
                Log.e("UploadError", "Error getting file name: " + e.getMessage());
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private String getRealPathFromURI(Uri uri) {
        String path = null;
        try {
            String[] projection = {MediaStore.Images.Media.DATA};
            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                path = cursor.getString(column_index);
                cursor.close();
            }

            if (path == null) {
                path = uri.getPath();
            }
        } catch (Exception e) {
            Log.e("UploadError", "Error getting file path: " + e.getMessage());
            path = uri.getPath();
        }
        return path;
    }

    private void uploadReceipt() {
        // Validate all fields before upload
        if (!validateAllFields()) {
            return;
        }

        String purpose = etPurpose.getText().toString().trim();
        String remarks = etRemarks.getText().toString().trim();
        String amountDonatedStr = etAmountDonated.getText().toString().trim();
        String amountUsedStr = etAmountUsed.getText().toString().trim();
        String itemDescription = etItemDescription.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        // Parse numeric values with validation
        double amountDonated = 0;
        double amountUsed = 0;
        double quantity = 0;

        try {
            if (!amountDonatedStr.isEmpty()) amountDonated = Double.parseDouble(amountDonatedStr);
            if (!amountUsedStr.isEmpty()) amountUsed = Double.parseDouble(amountUsedStr);
            if (!quantityStr.isEmpty()) quantity = Double.parseDouble(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create RequestBody objects
        RequestBody donationIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(donationId));
        RequestBody volunteerIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(volunteerId));
        RequestBody purposeBody = RequestBody.create(MediaType.parse("text/plain"), purpose);
        RequestBody remarksBody = RequestBody.create(MediaType.parse("text/plain"), remarks);
        RequestBody amountDonatedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountDonated));
        RequestBody amountUsedBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(amountUsed));
        RequestBody itemDescriptionBody = RequestBody.create(MediaType.parse("text/plain"), itemDescription);
        RequestBody quantityBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(quantity));
        RequestBody unitBody = RequestBody.create(MediaType.parse("text/plain"), selectedUnit);

        // Prepare file for upload
        MultipartBody.Part filePart;
        try {
            String filePath = getRealPathFromURI(fileUri);
            if (filePath == null) {
                Toast.makeText(this, "Could not get file path", Toast.LENGTH_SHORT).show();
                return;
            }

            File file = new File(filePath);
            if (!file.exists()) {
                Toast.makeText(this, "File does not exist", Toast.LENGTH_SHORT).show();
                return;
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            filePart = MultipartBody.Part.createFormData("receipt_file", file.getName(), requestFile);
        } catch (Exception e) {
            Toast.makeText(this, "Error preparing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        btnUpload.setEnabled(false);
        btnUpload.setText("Uploading...");

        // Make API call - including unit
        Call<UploadResponse> call = apiService.uploadReceipt(
                donationIdBody, volunteerIdBody, purposeBody, remarksBody,
                amountDonatedBody, amountUsedBody, itemDescriptionBody, quantityBody,
                unitBody, filePart
        );

        call.enqueue(new Callback<UploadResponse>() {
            @Override
            public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                btnUpload.setEnabled(true);
                btnUpload.setText("Upload Receipt");

                if (response.isSuccessful() && response.body() != null) {
                    UploadResponse uploadResponse = response.body();
                    if ("success".equals(uploadResponse.getStatus())) {
                        Toast.makeText(UploadReceiptActivity.this, uploadResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(UploadReceiptActivity.this, DonationListActivity_volunteer.class);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMessage = uploadResponse.getMessage();
                        Toast.makeText(UploadReceiptActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                        Log.e("UploadError", "Server error: " + errorMessage);
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Unknown error";
                        Log.e("UploadError", "Server response: " + errorBody);
                        if (errorBody.contains("foreign key") || errorBody.contains("constraint")) {
                            Toast.makeText(UploadReceiptActivity.this, "Database error: Invalid IDs detected. Please contact administrator.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(UploadReceiptActivity.this, "Server error: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    } catch (IOException e) {
                        Toast.makeText(UploadReceiptActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<UploadResponse> call, Throwable t) {
                btnUpload.setEnabled(true);
                btnUpload.setText("Upload Receipt");
                Log.e("UploadError", "Network error: " + t.getMessage());
                Toast.makeText(UploadReceiptActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, DonationListActivity_volunteer.class);
        startActivity(intent);
        finish();
        super.onBackPressed();
    }
}