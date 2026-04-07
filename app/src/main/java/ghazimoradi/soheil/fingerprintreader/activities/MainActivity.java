package ghazimoradi.soheil.fingerprintreader.activities;

import android.content.Intent;
import android.os.Bundle;
import ghazimoradi.soheil.fingerprintreader.databinding.ActivityMainBinding;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnAgain.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, AuthenticationActivity.class);
                    startActivity(intent);
                    finish();
                }
        );
    }
}