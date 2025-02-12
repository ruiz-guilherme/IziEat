package com.example.izieat

import androidx.appcompat.app.AppCompatActivity
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.izieat.databinding.ActivityPaginaReceitaBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaginaReceita : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var recyclerViewReceita: RecyclerView
    private lateinit var recyclerViewComentarios: RecyclerView
    private lateinit var receitas: ArrayList<Receita>
    private lateinit var comentarios: ArrayList<Comentario>
    private lateinit var databaseRef: DatabaseReference
    private lateinit var mMap: GoogleMap
    private lateinit var editComentario: EditText
    private var receitaSelecionada: String? = null
    private var nomeUsuario: String? = null
    private val REQUEST_CODE_LOCATION = 1001
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPaginaReceitaBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        // Inicializa o FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Prepara a RecyclerView da receita
        recyclerViewReceita = binding.recyclerViewReceita
        recyclerViewReceita.layoutManager = LinearLayoutManager(this)
        recyclerViewReceita.setHasFixedSize(true)

        // Prepara a RecyclerView dos comentários
        recyclerViewComentarios = binding.recyclerViewComentarios
        recyclerViewComentarios.layoutManager = LinearLayoutManager(this)
        recyclerViewComentarios.setHasFixedSize(true)

        receitas = arrayListOf()
        comentarios = arrayListOf()

        // Obtém o SupportMapFragment e é notificado quando o mapa está pronto para ser usado
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Recebe o nome da receita para buscar no banco de dados
        receitaSelecionada = intent.getStringExtra("receitaSelecionada")

        // Exibe as informações da receita e os comentários
        if (receitaSelecionada != null) {
            getReceitasData()
            getComentarios()
        }

        // Obtém o nome do usuário formatado para adicionar o comentário
        getNome()

        // Envia o comentário ao clicar no botão
        editComentario = binding.editComentario
        binding.addComentario.setOnClickListener {
            comentar()
        }

        // Verifica e solicita permissões de localização se necessário
        checkLocationPermission()

        binding.perfil3.setOnClickListener {
            perfil()
        }

        binding.home3.setOnClickListener {
            home()
        }
    }

    private fun getNome() {
        val authFirebase = FirebaseAuth.getInstance()
        val idUsuario = authFirebase.currentUser?.uid

        val databaseRef = FirebaseDatabase.getInstance().getReference("usuarios/$idUsuario")
        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nome = snapshot.child("nome").value.toString()
                val sobrenome = snapshot.child("sobrenome").value.toString()

                nomeUsuario = "$nome $sobrenome"
            }

            override fun onCancelled(error: DatabaseError) {
                // Não faz nada
            }
        })
    }

    private fun getReceitasData() {
        databaseRef = FirebaseDatabase.getInstance().getReference("receitas")

        databaseRef.orderByChild("nome").equalTo(receitaSelecionada).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                receitas.clear()
                if (snapshot.exists()) {
                    val receitaSnapshot = snapshot.children.first()

                    val receitaData = receitaSnapshot.getValue(Receita::class.java)
                    if (receitaData != null) {
                        val receitaList = mutableListOf(receitaData)
                        val rAdapter = ReceitaAdapter(receitaList as ArrayList<Receita>)
                        recyclerViewReceita.adapter = rAdapter
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@PaginaReceita,
                    "Erro ao acessar o banco de dados: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun getComentarios() {
        databaseRef = FirebaseDatabase.getInstance().getReference("comentarios")

        databaseRef.orderByChild("receita").equalTo(receitaSelecionada).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                comentarios.clear()
                if (snapshot.exists()) {
                    for (comentarioSnapshot in snapshot.children) {
                        val comentariosData = comentarioSnapshot.getValue(Comentario::class.java)
                        if (comentariosData != null) {
                            comentarios.add(comentariosData)
                        }
                    }

                    val rAdapter = ReceitaAdapter.ComentariosAdapter(comentarios)
                    recyclerViewComentarios.adapter = rAdapter
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@PaginaReceita,
                    "Erro ao acessar o banco de dados: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun comentar() {
        val comentario = editComentario.text.toString().trim()
        val firebaseAuth = FirebaseAuth.getInstance()
        val databaseReference = FirebaseDatabase.getInstance().reference.child("comentarios")

        if (comentario.isNotEmpty()) {
            val idUsuario = firebaseAuth.currentUser?.uid
            val nomeUsuario = nomeUsuario
            val receita = receitaSelecionada
            val dataHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            val novoComentarioId = databaseReference.push().key

            if (idUsuario != null && novoComentarioId != null) {
                val novoComentario = Comentario(
                    nomeUsuario,
                    comentario,
                    receita,
                    dataHora,
                    idUsuario
                )
                databaseReference.child(novoComentarioId).setValue(novoComentario)

                editComentario.text.clear()
                getComentarios()
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        addMarkerToCurrentLocation()
    }

    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_CODE_LOCATION
            )
        } else {
            addMarkerToCurrentLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CODE_LOCATION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    addMarkerToCurrentLocation()
                } else {
                    // Permissão negada
                }
            }
        }
    }

    private fun addMarkerToCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val userLocation = LatLng(location.latitude, location.longitude)

                mMap.addMarker(
                    MarkerOptions()
                        .position(userLocation)
                        .title("Sua localização")
                )

                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15f))
            }
        }
    }

    fun perfil() {
        val meuPerfilDialog = MeuPerfil(this)
        meuPerfilDialog.show()
    }

    fun home(){
        val intent = Intent(this, Menu::class.java)
        startActivity(intent)
        finish()
    }
}
