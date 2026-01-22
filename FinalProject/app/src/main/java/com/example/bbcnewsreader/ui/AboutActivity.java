package com.example.bbcnewsreader.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bbcnewsreader.BuildConfig;
import com.example.bbcnewsreader.R;

/** About screen (requirement: multiple activities + help menu). */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle(getString(R.string.nav_about));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Show version
        findViewById(R.id.tvAbout).setContentDescription("Version " + BuildConfig.VERSION_NAME);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(getString(R.string.help));
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (getString(R.string.help).contentEquals(item.getTitle())) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.help))
                    .setMessage(getString(R.string.help_about))
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
