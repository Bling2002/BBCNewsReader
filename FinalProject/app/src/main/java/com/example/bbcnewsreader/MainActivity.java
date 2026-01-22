package com.example.bbcnewsreader;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.bbcnewsreader.model.Article;
import com.example.bbcnewsreader.ui.AboutActivity;
import com.example.bbcnewsreader.ui.DetailsActivity;
import com.example.bbcnewsreader.ui.FavouritesActivity;
import com.example.bbcnewsreader.ui.SettingsActivity;
import com.google.android.material.navigation.NavigationView;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "bbc_prefs";
    private static final String KEY_LAST_SEARCH = "last_search";

    private EditText etSearch;
    private Button btnRefresh;
    private ProgressBar progressBar;
    private ListView lvHeadlines;

    private final ArrayList<Article> articles = new ArrayList<>();
    private final ArrayList<Article> shown = new ArrayList<>();
    private ArrayAdapter<Article> adapter;

    private static final String RSS_URL =
            "https://feeds.bbci.co.uk/news/world/us_and_canada/rss.xml";

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Toolbar + title + version
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_title_with_version, BuildConfig.VERSION_NAME));
        }

        // Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView nav = findViewById(R.id.navigationView);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.drawer_open, R.string.drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        nav.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            drawerLayout.closeDrawers();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_favourites) {
                startActivity(new Intent(this, FavouritesActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(this, AboutActivity.class));
                return true;
            }
            return false;
        });

        etSearch = findViewById(R.id.etSearch);
        btnRefresh = findViewById(R.id.btnRefresh);
        progressBar = findViewById(R.id.progressBar);
        lvHeadlines = findViewById(R.id.lvHeadlines);

        progressBar.setVisibility(View.GONE);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, shown);
        lvHeadlines.setAdapter(adapter);

        // Restore last search
        //SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        //etSearch.setText(sp.getString(KEY_LAST_SEARCH, ""));

        btnRefresh.setOnClickListener(v -> {
            hideKeyboard();
            etSearch.clearFocus();
            Toast.makeText(this, getString(R.string.loading), Toast.LENGTH_SHORT).show();
            new LoadRssTask().execute(RSS_URL);
        });

        lvHeadlines.setOnItemClickListener((parent, view, position, id) -> {
            Article a = adapter.getItem(position);
            if (a == null) return;

            Intent i = new Intent(this, DetailsActivity.class);
            i.putExtra("title", a.getTitle());
            i.putExtra("desc", a.getDescription());
            i.putExtra("date", a.getPubDate());
            i.putExtra("link", a.getLink());
            startActivity(i);
        });

        // Filter while typing
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s == null ? "" : s.toString());
            }
        });

        // Hide keyboard
        etSearch.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            boolean pressedEnter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;

            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE || pressedEnter) {
                hideKeyboard();
                etSearch.clearFocus();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Save last search
        getSharedPreferences(PREFS, MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_SEARCH, etSearch.getText() == null ? "" : etSearch.getText().toString())
                .apply();
    }

    private void applyFilter(String query) {
        String q = query.toLowerCase().trim();

        shown.clear();

        if (q.isEmpty()) {
            shown.addAll(articles);
        } else {
            for (Article a : articles) {
                String t = a.getTitle();
                if (t != null && t.toLowerCase().contains(q)) {
                    shown.add(a);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (!q.isEmpty() && shown.isEmpty()) {
            Toast.makeText(this, "No results for: " + query, Toast.LENGTH_SHORT).show();
        }
    }


    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view == null) view = etSearch;
        if (view == null) return;

        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    // Toolbar icons(favourites + help)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.top_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_help) {
            showHelp();
            return true;
        }
        if (item.getItemId() == R.id.action_favourites) {
            startActivity(new Intent(this, FavouritesActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showHelp() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.help))
                .setMessage(getString(R.string.help_main))
                .setPositiveButton("OK", null)
                .show();
    }

    private class LoadRssTask extends AsyncTask<String, Integer, ArrayList<Article>> {

        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setIndeterminate(true);
            btnRefresh.setEnabled(false);
        }

        @Override
        protected ArrayList<Article> doInBackground(String... strings) {
            String urlStr = strings[0];
            ArrayList<Article> result = new ArrayList<>();

            HttpURLConnection conn = null;
            InputStream in = null;

            try {
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setInstanceFollowRedirects(true);
                conn.connect();

                in = conn.getInputStream();

                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(false);

                XmlPullParser parser = factory.newPullParser();
                parser.setInput(new InputStreamReader(in));

                boolean insideItem = false;
                String title = "", desc = "", date = "", link = "";

                int eventType = parser.getEventType();
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    String tagName = parser.getName();

                    if (eventType == XmlPullParser.START_TAG) {
                        if ("item".equalsIgnoreCase(tagName)) {
                            insideItem = true;
                            title = desc = date = link = "";
                        } else if (insideItem) {
                            if ("title".equalsIgnoreCase(tagName)) title = parser.nextText();
                            else if ("description".equalsIgnoreCase(tagName)) desc = parser.nextText();
                            else if ("pubDate".equalsIgnoreCase(tagName)) date = parser.nextText();
                            else if ("link".equalsIgnoreCase(tagName)) link = parser.nextText();
                        }
                    } else if (eventType == XmlPullParser.END_TAG) {
                        if ("item".equalsIgnoreCase(tagName)) {
                            insideItem = false;
                            result.add(new Article(title, desc, date, link));
                        }
                    }

                    eventType = parser.next();
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try { if (in != null) in.close(); } catch (Exception ignored) {}
                if (conn != null) conn.disconnect();
            }

            return result;
        }

        @Override
        protected void onPostExecute(ArrayList<Article> data) {
            progressBar.setVisibility(View.GONE);
            btnRefresh.setEnabled(true);

            if (data == null || data.isEmpty()) {
                Toast.makeText(MainActivity.this, getString(R.string.no_data), Toast.LENGTH_LONG).show();
                return;
            }

            articles.clear();
            articles.addAll(data);

            String currentQuery = etSearch.getText() == null ? "" : etSearch.getText().toString();
            applyFilter(currentQuery);

            Toast.makeText(MainActivity.this, getString(R.string.loaded_n, data.size()), Toast.LENGTH_SHORT).show();
        }
    }
}
