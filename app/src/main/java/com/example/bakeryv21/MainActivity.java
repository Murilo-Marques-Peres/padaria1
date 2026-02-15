package com.example.bakeryv21;

import android.content.ContentValues;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.NumberPicker;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;


public class MainActivity extends AppCompatActivity {

    Conexao conexao = new Conexao(this);
    LinearLayout panelAdd1, panelRemove, panelAdd2;
    NumberPicker addNumber1;
    MaterialButton buttonAdd1,buttonRemove, buttonAdd2, buttonAddConfirm;
    TextView fieldProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        fieldProduct = findViewById(R.id.textFieldAdd);

        panelAdd1 = findViewById(R.id.linearAdd);
        panelRemove = findViewById(R.id.linearLayout2);
        panelAdd2 = findViewById(R.id.layout3);

        buttonAdd1 = findViewById(R.id.addButton);
        buttonRemove = findViewById(R.id.removerButton);
        buttonAdd2 = findViewById(R.id.addItemButton);
        buttonAddConfirm = findViewById(R.id.addProductButton);



        addNumber1 = findViewById(R.id.addNumber);

        addNumber1.setMaxValue(25);
        addNumber1.setMinValue(0);

        buttonAdd1.setOnClickListener(v -> {
            if(panelAdd1.getVisibility() == View.GONE){
                panelAdd1.setVisibility(View.VISIBLE);
                panelRemove.setVisibility(View.GONE);
                panelAdd2.setVisibility(View.GONE);

            } else {
                panelAdd1.setVisibility(View.GONE);
            }
        });

        buttonRemove.setOnClickListener(v -> {
            if(panelRemove.getVisibility() == View.GONE){
                panelRemove.setVisibility(View.VISIBLE);
                panelAdd1.setVisibility(View.GONE);
                panelAdd2.setVisibility(View.GONE);

            } else {
                panelRemove.setVisibility(View.GONE);
            }
        });
        buttonAdd2.setOnClickListener(v -> {
            if(panelAdd2.getVisibility() == View.GONE){
                panelAdd2.setVisibility(View.VISIBLE);
                panelRemove.setVisibility(View.GONE);
                panelAdd1.setVisibility(View.GONE);

            } else {
                panelAdd2.setVisibility(View.GONE);
            }
        });

        buttonAddConfirm.setOnClickListener(v -> {
            String nome = fieldProduct.getText().toString();
            float quantidade2 = 0;

            adicionarProdutos(nome, quantidade2);
            fieldProduct.setText("");
        });

    }
    public void adicionarProdutos(String nome, float quantidade1){
        /// Area Banco de Dados ///
        SQLiteDatabase db = conexao.getWritableDatabase();


        ContentValues values = new ContentValues();
        values.put("produto", nome);
        values.put("quantidade", quantidade1);

        db.insert("bakery", null, values); // Insere o registro
        db.close(); // Fecha o banco de dados

        Toast.makeText(MainActivity.this, "Ação de Adicionar Realizada", Toast.LENGTH_LONG).show();

    }
}