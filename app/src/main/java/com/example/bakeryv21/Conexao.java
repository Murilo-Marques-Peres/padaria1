package com.example.bakeryv21;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class Conexao extends SQLiteOpenHelper{
    private static final String name = "bancoBakery";
    private static final int version = 1;

    public Conexao(Context context) {
        super(context, name, null, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE bakery (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "produto TEXT, " +
                "quantidade REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}
