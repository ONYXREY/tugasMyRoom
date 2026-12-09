package com.kevin.tugasmyroom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.kevin.tugasmyroom.database.Note
import com.kevin.tugasmyroom.database.NoteRoomDatabase
import com.kevin.tugasmyroom.databinding.ActivityTambahDataBinding
import com.kevin.tugasmyroom.helper.DataHelper.getCurrentDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {

    private lateinit var binding: ActivityTambahDataBinding
    private lateinit var DB: NoteRoomDatabase
    private var tanggal: String = getCurrentDate()
    private var iID: Int = 0
    private var iAddEdit: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)

        iID = intent.getIntExtra("noteId", 0)
        iAddEdit = intent.getIntExtra("addEdit", 0)

        if (iAddEdit == 0) {
            binding.btnTambah.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
            binding.etJudul.isEnabled = true
        } else {
            binding.btnTambah.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etJudul.isEnabled = false

            CoroutineScope(Dispatchers.IO).launch {
                val noteItem: Note = DB.noteDao().getNote(iID)
                withContext(Dispatchers.Main) {
                    binding.etJudul.setText(noteItem.judul)
                    binding.etDeskripsi.setText(noteItem.deskripsi)
                }
            }
        }

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal = tanggal
                    )
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }

        binding.btnUpdate.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                DB.noteDao().update(
                    isi_judul = binding.etJudul.text.toString(),
                    isi_deskripsi = binding.etDeskripsi.text.toString(),
                    isi_id = iID
                )
                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}