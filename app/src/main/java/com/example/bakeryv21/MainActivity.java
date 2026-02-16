package com.example.bakeryv21;

import android.content.ContentValues;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    Conexao conexao = new Conexao(this);
    SQLiteDatabase db;

    NumberPicker addNumber1;
    MaterialButton buttonAdd1,buttonRemove, buttonRemoverOK, buttonAdd2, buttonAddConfirm, buttonChange1;
    TextView fieldProduct;
    private ArrayList<InfoBakery> lista1;
    RecyclerView rvListagem;
    Spinner spinner1, spinner2;

    Adaptador adaptador;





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


        buttonAdd1 = findViewById(R.id.addButton);
        buttonRemove = findViewById(R.id.removerButton);
        buttonAdd2 = findViewById(R.id.addItemButton);
        buttonAddConfirm = findViewById(R.id.addProductButton);
        buttonRemoverOK = findViewById(R.id.removerOkButton);
        buttonChange1 = findViewById(R.id.changeButton);



        spinner1 = findViewById(R.id.spinner4);
        spinner2 = findViewById(R.id.spinner);

        addNumber1 = findViewById(R.id.addNumber);

        addNumber1.setMaxValue(25);
        addNumber1.setMinValue(0);


        lista1 = new ArrayList<>();

        db = conexao.getWritableDatabase();

        List<String> listaProducts = pegarTodosProducts();



        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.lay_spinner, listaProducts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the adapter to the spinner
        spinner1.setAdapter(adapter);
        spinner2.setAdapter(adapter);

        String query = "SELECT produto,quantidade FROM bakery ORDER BY produto ASC";
        Cursor cursor = db.rawQuery(query, null);

        if(cursor != null && cursor.moveToFirst()){
            do{
                String nomeProduto = cursor.getString(cursor.getColumnIndexOrThrow("produto"));

                float quantidade3 = cursor.getFloat(cursor.getColumnIndexOrThrow("quantidade"));

                lista1.add(new InfoBakery((nomeProduto + ":"), ("Quantidade: " + String.valueOf(quantidade3)).replace(".", ",").replace(",0"," ")));


            }while(cursor.moveToNext());
        }

        ////////

        rvListagem = findViewById(R.id.rvListagem);
        rvListagem.setHasFixedSize(true);

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvListagem.setLayoutManager(layoutManager);

        RecyclerView.ItemDecoration itemDecoration = new DividerItemDecoration(this, DividerItemDecoration.VERTICAL);
        rvListagem.addItemDecoration(itemDecoration);

        adaptador = new Adaptador();
        rvListagem.setAdapter(adaptador);
        adaptador.atualizarListagemCompleta(lista1);

        buttonAdd1.setOnClickListener(v -> {
            if(addNumber1.getVisibility() == View.GONE & spinner2.getVisibility() == View.GONE){
                addNumber1.setVisibility(View.VISIBLE);
                spinner2.setVisibility(View.VISIBLE);
                buttonChange1.setVisibility(View.VISIBLE);

                buttonRemoverOK.setVisibility(View.GONE);
                spinner1.setVisibility(View.GONE);
                buttonAddConfirm.setVisibility(View.GONE);
                fieldProduct.setVisibility(View.GONE);



            } else {
                addNumber1.setVisibility(View.GONE);
                spinner2.setVisibility(View.GONE);
                buttonChange1.setVisibility(View.GONE);
            }
        });

        buttonRemove.setOnClickListener(v -> {
            if(buttonRemoverOK.getVisibility() == View.GONE & spinner1.getVisibility() == View.GONE){
                buttonRemoverOK.setVisibility(View.VISIBLE);
                spinner1.setVisibility(View.VISIBLE);

                addNumber1.setVisibility(View.GONE);
                spinner2.setVisibility(View.GONE);
                buttonAddConfirm.setVisibility(View.GONE);
                fieldProduct.setVisibility(View.GONE);
                buttonChange1.setVisibility(View.GONE);

            } else {
                buttonRemoverOK.setVisibility(View.GONE);
                spinner1.setVisibility(View.GONE);
            }
        });
        buttonAdd2.setOnClickListener(v -> {
            if(fieldProduct.getVisibility() == View.GONE & buttonAddConfirm.getVisibility() == View.GONE){
                buttonAddConfirm.setVisibility(View.VISIBLE);
                fieldProduct.setVisibility(View.VISIBLE);

                buttonRemoverOK.setVisibility(View.GONE);
                spinner1.setVisibility(View.GONE);
                addNumber1.setVisibility(View.GONE);
                spinner2.setVisibility(View.GONE);
                buttonChange1.setVisibility(View.GONE);


            } else {
                buttonAddConfirm.setVisibility(View.GONE);
                fieldProduct.setVisibility(View.GONE);
            }
        });

        buttonAddConfirm.setOnClickListener(v -> {
            String nome = fieldProduct.getText().toString();
            float quantidade2 = 0;

            adicionarProdutos(nome, quantidade2);
            loadProducts();
            fieldProduct.setText("");
        });
        buttonRemoverOK.setOnClickListener(v -> {
            String nomeDelete = spinner1.getSelectedItem().toString();
            excluirProduto(nomeDelete);
            updateSpinner();
            loadProducts();
        });
        buttonChange1.setOnClickListener(v -> {
            String produtoSelecionado = spinner2.getSelectedItem().toString();

            int valorPicker = addNumber1.getValue();
            float valorPicker2 = valorPicker;

            atualizarQuantidade(produtoSelecionado, valorPicker2);
        });



    }
    public void adicionarProdutos(String nome, float quantidade1){
        /// Area Banco de Dados ///

        nome = capitalizeWords(nome);

        ContentValues values = new ContentValues();
        values.put("produto", nome);
        values.put("quantidade", quantidade1);

        db.insert("bakery", null, values); // Insere o registro
        //db.close(); // Fecha o banco de dados

        Toast.makeText(MainActivity.this, "Ação de Adicionar Realizada", Toast.LENGTH_LONG).show();
        updateSpinner();


    }
    public List<String> pegarTodosProducts() {
        List<String> products = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT produto FROM bakery ORDER BY produto ASC", null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("produto"));
                products.add(name);

            } while (cursor.moveToNext());
            cursor.close();
        }

        return products;
    }
    private void updateSpinner() {
        List<String> updatedProducts = pegarTodosProducts(); // Get the updated list from the database


        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.lay_spinner, updatedProducts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); // Apply the dropdown layout

        spinner1.setAdapter(adapter); // Set the adapter to the spinner
        spinner2.setAdapter(adapter);

    }
    private void loadProducts() {
        lista1.clear();

        Cursor cursor = db.rawQuery("SELECT * FROM bakery", null);

        while (cursor.moveToNext()) {
            String nomeProduto = cursor.getString(cursor.getColumnIndexOrThrow("produto"));
            float quantidade3 = cursor.getFloat(cursor.getColumnIndexOrThrow("quantidade"));

            lista1.add(new InfoBakery((nomeProduto + ":"), ("Quantidade: " + String.valueOf(quantidade3)).replace(".", ",").replace(",0"," ")));

        }

        cursor.close();
        adaptador.atualizarListagemCompleta(lista1);
    }
    public void excluirProduto(String nome){
        int rowsDeleted = db.delete("bakery", "produto = ?", new String[]{nome});
        if (rowsDeleted > 0) {
            Toast.makeText(MainActivity.this, "Produto excluída com sucesso", Toast.LENGTH_SHORT).show();
            updateSpinner(); // Refresh the spinner
        } else {
            Toast.makeText(MainActivity.this, "Falha ao excluir o produto", Toast.LENGTH_SHORT).show();
        }



    }
    public void atualizarQuantidade(String produto, float quantidade) {

        ContentValues values = new ContentValues();
        values.put("quantidade", quantidade);

        db.update(
                "bakery",
                values,
                "produto = ?",
                new String[]{produto}
        );

        loadProducts(); // refresh RecyclerView
    }
    public static String capitalizeWords(String text) {

        if (text == null || text.isEmpty()) return text;

        String[] words = text.toLowerCase().split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }

        return result.toString().trim();
    }



}