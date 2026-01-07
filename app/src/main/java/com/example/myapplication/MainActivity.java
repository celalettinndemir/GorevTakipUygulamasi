package com.example.myapplication;


import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;

public class MainActivity extends AppCompatActivity {

    EditText edtGorev;
    Button btnEkle, btnSil, btnTarih;
    ListView listView;
    TextView txtGorevSayisi, txtTarih;

    ArrayList<String> gorevListesi;
    ArrayAdapter<String> adapter;

    SharedPreferences sp;
    int seciliPozisyon = -1;
    String secilenTarih = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtGorev = findViewById(R.id.edtGorev);
        btnEkle = findViewById(R.id.btnEkle);
        btnSil = findViewById(R.id.btnSil);
        btnTarih = findViewById(R.id.btnTarih);
        listView = findViewById(R.id.listView);
        txtGorevSayisi = findViewById(R.id.txtGorevSayisi);
        txtTarih = findViewById(R.id.txtTarih);

        gorevListesi = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_single_choice,
                gorevListesi
        );
        listView.setAdapter(adapter);

        sp = getSharedPreferences("TodoData", MODE_PRIVATE);

        gorevListesi.addAll(sp.getStringSet("gorevler", new HashSet<>()));
        adapter.notifyDataSetChanged();
        gorevSayisiniGuncelle();

        // Tarih seç
        btnTarih.setOnClickListener(v -> tarihSec());

        // Listeden seçim
        listView.setOnItemClickListener((parent, view, position, id) -> {
            seciliPozisyon = position;
        });

        // Ekle
        btnEkle.setOnClickListener(v -> {
            String gorev = edtGorev.getText().toString().trim();

            if (gorev.isEmpty() || secilenTarih.isEmpty()) {
                Toast.makeText(this, "Görev ve tarih seçmelisin", Toast.LENGTH_SHORT).show();
            } else {
                gorevListesi.add(gorev + " - " + secilenTarih);
                adapter.notifyDataSetChanged();
                edtGorev.setText("");
                txtTarih.setText("Seçilen tarih: -");
                secilenTarih = "";
                kaydet();
                gorevSayisiniGuncelle();
            }
        });

        // Sil
        btnSil.setOnClickListener(v -> {
            if (seciliPozisyon == -1) {
                Toast.makeText(this, "Önce görev seç", Toast.LENGTH_SHORT).show();
            } else {
                gorevListesi.remove(seciliPozisyon);
                seciliPozisyon = -1;
                adapter.notifyDataSetChanged();
                kaydet();
                gorevSayisiniGuncelle();
                Toast.makeText(this, "Görev silindi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void tarihSec() {
        Calendar c = Calendar.getInstance();

        int yil = c.get(Calendar.YEAR);
        int ay = c.get(Calendar.MONTH);
        int gun = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(
                this,
                (DatePicker view, int y, int a, int g) -> {
                    secilenTarih = g + "/" + (a + 1) + "/" + y;
                    txtTarih.setText("Seçilen tarih: " + secilenTarih);
                },
                yil, ay, gun
        );
        dpd.show();
    }

    void gorevSayisiniGuncelle() {
        txtGorevSayisi.setText("Toplam görev: " + gorevListesi.size());
    }

    void kaydet() {
        SharedPreferences.Editor editor = sp.edit();
        editor.putStringSet("gorevler", new HashSet<>(gorevListesi));
        editor.apply();
    }
}
