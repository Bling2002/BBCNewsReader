package com.example.bbcnewsreader.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bbcnewsreader.R;
import com.example.bbcnewsreader.data.ArticleDAO;
import com.example.bbcnewsreader.model.Article;
import com.google.android.material.snackbar.Snackbar;

public class DetailsActivity extends AppCompatActivity {

    private String title, desc, date, link;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvDate  = findViewById(R.id.tvDate);
        TextView tvDesc  = findViewById(R.id.tvDesc);

        Button btnOpen    = findViewById(R.id.btnOpen);
        Button btnSaveFav = findViewById(R.id.btnSaveFav);


        title = getIntent().getStringExtra("title");
        desc  = getIntent().getStringExtra("desc");
        date  = getIntent().getStringExtra("date");
        link  = getIntent().getStringExtra("link");

        tvTitle.setText(title);
        tvDate.setText(date);
        tvDesc.setText(desc);

        btnOpen.setOnClickListener(v -> {
            if (link == null || link.trim().isEmpty()) {
                Toast.makeText(this, "No link available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, WebViewActivity.class);
            i.putExtra("url", link);
            startActivity(i);
        });

        btnSaveFav.setOnClickListener(v -> {
            ArticleDAO dao = new ArticleDAO(this);
            Article a = new Article(title, desc, date, link);
            long result = dao.insertFavourite(a);

            if (result == -1) Toast.makeText(this, "Already saved", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Saved to favourites", Toast.LENGTH_SHORT).show();

            Snackbar.make(findViewById(android.R.id.content),
                    getString(R.string.saved_snackbar),
                    Snackbar.LENGTH_LONG).show();

        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Help");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if ("Help".contentEquals(item.getTitle())) {
            new AlertDialog.Builder(this)
                    .setTitle("Help")
                    .setMessage("This page shows details.\nOpen Article = WebView.\nSave Fav = store in DB.")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
