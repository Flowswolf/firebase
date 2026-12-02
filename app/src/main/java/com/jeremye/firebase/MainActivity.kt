package com.jeremye.firebase

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.jeremye.firebase.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    var dataProvinsi = ArrayList<dtProvinsi>()
    lateinit var lvAdapter: ArrayAdapter<dtProvinsi>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val db = Firebase.firestore

        lvAdapter = ArrayAdapter<dtProvinsi>(
            this,
            android.R.layout.simple_list_item_1,
            dataProvinsi
        )
        binding.lvData.adapter = lvAdapter

        readData(db)

        binding.btSimpan.setOnClickListener {
            val provinsi = binding.etProvinsi.text.toString().trim()
            val ibukota = binding.etIbukota.text.toString().trim()

            if (provinsi.isEmpty() || ibukota.isEmpty()) {
                Toast.makeText(this, "Provinsi dan Ibukota Tidak Boleh Kosong", Toast.LENGTH_SHORT).show()
            }else{
                tambahanData(db, provinsi, ibukota)
            }
        }

    }

    fun tambahanData(db: FirebaseFirestore, provinsi: String, ibukota: String){
        val dataBaru = dtProvinsi(provinsi, ibukota)
        db.collection("tbprovinsi")
            .add(dataBaru)
            .addOnSuccessListener {
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")
                Log.d("Firebase", dataBaru.provinsi + " Berhasil ditemukan")
                readData(db)
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString()
                )
            }
    }

    fun readData(db: FirebaseFirestore){
        db.collection("tbprovinsi").get()
            .addOnSuccessListener {
                result ->
                dataProvinsi.clear()
                for (item in result) {
                    val itemdata = dtProvinsi(
                        item.data["provinsi"].toString(),
                        item.data["ibukota"].toString()
                    )
                    dataProvinsi.add(itemdata)
                }
                lvAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }

    }
}