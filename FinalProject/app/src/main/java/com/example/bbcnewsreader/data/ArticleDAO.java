package com.example.bbcnewsreader.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.bbcnewsreader.model.Article;

import java.util.ArrayList;

public class ArticleDAO {

    private final ArticleDatabaseHelper dbHelper;

    public ArticleDAO(Context context) {
        dbHelper = new ArticleDatabaseHelper(context);
    }


    public long insertFavourite(Article a) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(ArticleDatabaseHelper.COL_TITLE, a.getTitle());
        values.put(ArticleDatabaseHelper.COL_DESC, a.getDescription());
        values.put(ArticleDatabaseHelper.COL_DATE, a.getPubDate());
        values.put(ArticleDatabaseHelper.COL_LINK, a.getLink());


        return db.insert(ArticleDatabaseHelper.TABLE_NAME, null, values);
    }


    public int deleteFavourite(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(ArticleDatabaseHelper.TABLE_NAME,
                ArticleDatabaseHelper.COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }


    public ArrayList<Article> getAllFavourites() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        ArrayList<Article> list = new ArrayList<>();

        Cursor c = db.query(
                ArticleDatabaseHelper.TABLE_NAME,
                null,
                null, null, null, null,
                ArticleDatabaseHelper.COL_ID + " DESC"
        );

        while (c.moveToNext()) {
            Article a = new Article();
            a.setId(c.getLong(c.getColumnIndexOrThrow(ArticleDatabaseHelper.COL_ID)));
            a.setTitle(c.getString(c.getColumnIndexOrThrow(ArticleDatabaseHelper.COL_TITLE)));
            a.setDescription(c.getString(c.getColumnIndexOrThrow(ArticleDatabaseHelper.COL_DESC)));
            a.setPubDate(c.getString(c.getColumnIndexOrThrow(ArticleDatabaseHelper.COL_DATE)));
            a.setLink(c.getString(c.getColumnIndexOrThrow(ArticleDatabaseHelper.COL_LINK)));
            list.add(a);
        }

        c.close();
        return list;
    }
}
