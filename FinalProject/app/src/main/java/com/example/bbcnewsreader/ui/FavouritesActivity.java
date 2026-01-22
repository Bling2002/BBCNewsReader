package com.example.bbcnewsreader.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bbcnewsreader.R;
import com.example.bbcnewsreader.data.ArticleDAO;
import com.example.bbcnewsreader.model.Article;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class FavouritesActivity extends AppCompatActivity {

    private ListView lvFav;
    private ArrayAdapter<Article> adapter;
    private ArrayList<Article> favourites;

    private ArticleDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);

        lvFav = findViewById(R.id.lvFav);
        dao = new ArticleDAO(this);

        favourites = dao.getAllFavourites();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, favourites);
        lvFav.setAdapter(adapter);

        lvFav.setOnItemClickListener((parent, view, position, id) -> {
            Article a = adapter.getItem(position);
            if (a == null) return;

            Intent i = new Intent(this, DetailsActivity.class);
            i.putExtra("title", a.getTitle());
            i.putExtra("desc", a.getDescription());
            i.putExtra("date", a.getPubDate());
            i.putExtra("link", a.getLink());
            startActivity(i);
        });

        lvFav.setOnItemLongClickListener((parent, view, position, id) -> {
            Article a = adapter.getItem(position);
            if (a == null) return true;

            long deletedId = a.getId();
            int rows = dao.deleteFavourite(deletedId);

            if (rows > 0) {
                favourites.remove(position);
                adapter.notifyDataSetChanged();
                Snackbar.make(view, "Deleted from favourites", Snackbar.LENGTH_LONG).show();
            }

            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        favourites.clear();
        favourites.addAll(dao.getAllFavourites());
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add("Help");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if ("Help".contentEquals(item.getTitle())) {
            showHelp();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showHelp() {
        new AlertDialog.Builder(this)
                .setTitle("Help")
                .setMessage("This page shows your saved favourites.\n\nTap an item to see details.\n\nLong press an item to delete it.")
                .setPositiveButton("OK", null)
                .show();
    }
}
