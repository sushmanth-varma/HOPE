package com.SIMATS.hope;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SubscriptionDialog extends AppCompatActivity implements BillingManager.BillingListener {

    private BillingManager billingManager;
    private Button subscribeButton;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_subscription);

        // Initialize UI elements
        subscribeButton = findViewById(R.id.subscribeButton);
        statusText = findViewById(R.id.statusText);

        subscribeButton.setEnabled(false);

        // Initialize BillingManager with listener
        billingManager = new BillingManager(this, this);
        billingManager.startConnection();

        subscribeButton.setOnClickListener(v -> billingManager.launchPurchaseFlow());
    }

    @Override
    public void onBillingSetupComplete() {
        runOnUiThread(() -> {
            statusText.setText("Ready to subscribe");
            subscribeButton.setEnabled(true);
        });
    }

    @Override
    public void onPurchaseSuccess() {
        runOnUiThread(() -> {
            Toast.makeText(this, "🎉 Welcome to Premium!", Toast.LENGTH_LONG).show();
            proceedToWelcome();
        });
    }

    @Override
    public void onPurchaseFailed(String error) {
        runOnUiThread(() -> Toast.makeText(this, error, Toast.LENGTH_LONG).show());
    }

    @Override
    public void onSubscriptionStatus(boolean isSubscribed) {
        runOnUiThread(() -> {
            if (isSubscribed) {
                statusText.setText("✅ You're a Premium member!");
                subscribeButton.setText("Manage Subscription");
                subscribeButton.setEnabled(true);

                new Handler().postDelayed(this::proceedToWelcome, 1000);
            } else {
                statusText.setText("Choose your plan:");
                subscribeButton.setText("Subscribe Monthly");
                subscribeButton.setEnabled(true);
            }
        });
    }

    private void proceedToWelcome() {
        Intent intent = new Intent(SubscriptionDialog.this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (billingManager != null) billingManager.destroy();
    }
}
