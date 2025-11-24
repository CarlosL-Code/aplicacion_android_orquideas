package com.carlos.frutipro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText txtUsuario, txtPass;
    private Button btnIngresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        txtUsuario = findViewById(R.id.txtUsuario);
        txtPass = findViewById(R.id.txtPass);

        btnIngresar = findViewById(R.id.btnIngresar);
    }


    public void ingresar(View view) {
        String usuario = txtUsuario.getText().toString().trim();
        String pass = txtPass.getText().toString().trim();


        if (usuario.equalsIgnoreCase("carlos@gmail.com") && pass.equalsIgnoreCase("123456")) {
            Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show();
            Intent ingresarP = new Intent(this, MainPrincipal.class);
            startActivity(ingresarP);
        } else if (usuario.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa usuario y contraseña", Toast.LENGTH_SHORT).show();
            return;
        } else {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }

}