package com.kevin.tugasmyroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.kevin.tugasmyroom.database.Note
import com.kevin.tugasmyroom.database.NoteRoomDatabase
import com.kevin.tugasmyroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var DB: NoteRoomDatabase
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        DB = NoteRoomDatabase.getDatabase(this)
        adapterN = adapterNote(mutableListOf())

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }
        adapterN.setOnItemClickCallback(object : adapterNote.OnItemClickCallback {
            override fun delData(note: Note) {
                CoroutineScope(Dispatchers.IO).launch {
                    DB.noteDao().delete(note)
                    val dataTerbaru = DB.noteDao().selectAll()
                    Log.d("data ROOM", dataTerbaru.toString())
                    withContext(Dispatchers.Main) {
                        arNote.clear()
                        arNote.addAll(dataTerbaru)
                        adapterN.isiData(arNote)
                    }
                }
            }
        })

        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(other = filter, ignoreCase = true) ||
                            item.deskripsi.orEmpty().contains(other = filter, ignoreCase = true)
                }
            }
            adapterN.isiData(hasilFilter)
        }

        adapterN.setOnItemClickCallback(object : adapterNote.OnItemClickCallback {
            override fun delData(note: Note) {
                CoroutineScope(Dispatchers.IO).launch {
                    DB.noteDao().delete(note)
                    val dataTerbaru = DB.noteDao().selectAll()
                    Log.d("data ROOM", dataTerbaru.toString())
                    withContext(Dispatchers.Main) {
                        arNote.clear()
                        arNote.addAll(dataTerbaru)
                        adapterN.isiData(arNote)
                    }
                }
            }
        })

        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            val filter = text?.toString().orEmpty().trim()
            val hasilFilter = if (filter.isEmpty()) {
                arNote
            } else {
                arNote.filter { item ->
                    item.judul.orEmpty().contains(other = filter, ignoreCase = true) ||
                            item.deskripsi.orEmpty().contains(other = filter, ignoreCase = true)
                }
            }
            adapterN.isiData(hasilFilter)
        }
    }

    override fun onStart() {
        super.onStart()
        CoroutineScope(Dispatchers.IO).launch {
            val dataTerbaru = DB.noteDao().selectAll()
            Log.d("data ROOM", dataTerbaru.toString())
            withContext(Dispatchers.Main) {
                arNote.clear()
                arNote.addAll(dataTerbaru)
                adapterN.isiData(arNote)
            }
        }
    }
}