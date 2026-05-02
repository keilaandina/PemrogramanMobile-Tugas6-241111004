package com.example.fixmyfit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fixmyfit.databinding.FragmentListBinding
import com.google.android.material.textfield.TextInputEditText


class ListFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: PenjahitRepository
    private lateinit var adapter: PenjahitAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = PenjahitRepository(requireContext())

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Load awal: semua penjahit dari SQLite
        loadPenjahit(repository.getAllPenjahit())

        // ===== Filter Chips =====
        binding.chipSemua.setOnClickListener     { loadPenjahit(repository.getAllPenjahit()) }
        binding.chipTerdekat.setOnClickListener  { loadPenjahit(repository.getAllPenjahit()) } // sudah urut jarak
        binding.chipRating.setOnClickListener    { loadPenjahit(repository.getUrutRating()) }
        binding.chipHarga.setOnClickListener     { loadPenjahit(repository.getUrutHarga()) }
        binding.chipBuka.setOnClickListener      { loadPenjahit(repository.getYangBuka()) }

        // ===== FAB: Tambah Penjahit Baru (SQLite INSERT) =====
        binding.fabTambah.setOnClickListener { showDialogTambah() }
    }

    private fun loadPenjahit(list: List<Penjahit>) {
        binding.tvJumlahHasil.text = "Menampilkan ${list.size} hasil"
        adapter = PenjahitAdapter(list) { penjahit ->
            showDialogDetail(penjahit)
        }
        binding.recyclerView.adapter = adapter
    }

    // ===== Dialog Detail + Hapus (SQLite DELETE) =====
    private fun showDialogDetail(p: Penjahit) {
        val fmt = java.text.NumberFormat.getNumberInstance(java.util.Locale("id", "ID"))
        val statusText = if (p.isOpen) "🟢 Buka" else "🔴 Tutup"
        AlertDialog.Builder(requireContext())
            .setTitle("${p.emoji} ${p.nama}")
            .setMessage(
                "📍 ${p.alamat}\n" +
                        "🏷️ Kategori : ${p.kategori}\n" +
                        "⭐ Rating   : ${p.rating}\n" +
                        "📏 Jarak    : ${p.jarakKm} km\n" +
                        "💰 Harga    : Mulai Rp ${fmt.format(p.hargaMulai)}\n" +
                        "🕐 Status   : $statusText"
            )
            .setNegativeButton("🗑️ Hapus") { _, _ ->
                // SQLite DELETE
                repository.deletePenjahit(p.id)
                loadPenjahit(repository.getAllPenjahit())
                Toast.makeText(requireContext(), "${p.nama} dihapus", Toast.LENGTH_SHORT).show()
            }
            .setPositiveButton("Tutup", null)
            .show()
    }

    // ===== Dialog Tambah Penjahit (SQLite INSERT) =====
    private fun showDialogTambah() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_tambah_penjahit, null)

        AlertDialog.Builder(requireContext())
            .setTitle("➕ Tambah Penjahit Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val nama     = dialogView.findViewById<TextInputEditText>(R.id.etNamaPenjahit).text.toString().trim()
                val alamat   = dialogView.findViewById<TextInputEditText>(R.id.etAlamat).text.toString().trim()
                val kategori = dialogView.findViewById<TextInputEditText>(R.id.etKategori).text.toString().trim()
                val hargaStr = dialogView.findViewById<TextInputEditText>(R.id.etHarga).text.toString().trim()
                val jarakStr = dialogView.findViewById<TextInputEditText>(R.id.etJarak).text.toString().trim()

                if (nama.isEmpty() || alamat.isEmpty() || kategori.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama, alamat, dan kategori wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val emoji = when (kategori.lowercase()) {
                    "jahit"   -> "🧵"
                    "bordir"  -> "🪡"
                    "laundry" -> "👔"
                    else      -> "✂️"  // default: permak
                }

                val penjahitBaru = Penjahit(
                    id         = 0,
                    nama       = nama,
                    alamat     = alamat,
                    kategori   = kategori,
                    hargaMulai = hargaStr.toIntOrNull() ?: 0,
                    rating     = 0.0,
                    jarakKm    = jarakStr.toDoubleOrNull() ?: 0.0,
                    emoji      = emoji,
                    isOpen     = true
                )

                // SQLite INSERT
                repository.addPenjahit(penjahitBaru)
                loadPenjahit(repository.getAllPenjahit())
                Toast.makeText(requireContext(), "$nama berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}