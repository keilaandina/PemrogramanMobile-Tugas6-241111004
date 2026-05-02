package com.example.fixmyfit

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.fixmyfit.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())

        // ===== SharedPreferences: isi data profil dari sesi =====
        val nama    = sessionManager.getNama()
        val email   = sessionManager.getEmail()
        val telepon = sessionManager.getTelepon()

        // Inisial avatar (2 huruf pertama nama)
        val inisial = nama.split(" ")
            .take(2)
            .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
            .take(2)
        binding.tvInisial.text = inisial

        binding.tvNamaProfil.text  = nama
        binding.tvEmailProfil.text = email
        binding.tvTelepon.text     = if (telepon == "-") "Belum diisi" else telepon

        // ===== Logout: SharedPreferences clearSession =====
        binding.layoutLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Keluar")
                .setMessage("Apakah Anda yakin ingin keluar dari FixMyFit?")
                .setPositiveButton("Keluar") { _, _ ->
                    // Hapus semua data sesi dari SharedPreferences
                    sessionManager.clearSession()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Menu lainnya (toast placeholder)
        binding.layoutPengaturan.setOnClickListener {
            Toast.makeText(requireContext(), "Pengaturan Akun", Toast.LENGTH_SHORT).show()
        }
        binding.layoutNotifikasi.setOnClickListener {
            Toast.makeText(requireContext(), "Notifikasi", Toast.LENGTH_SHORT).show()
        }
        binding.layoutAlamat.setOnClickListener {
            Toast.makeText(requireContext(), "Alamat Saya", Toast.LENGTH_SHORT).show()
        }
        binding.layoutBantuan.setOnClickListener {
            Toast.makeText(requireContext(), "Bantuan & Dukungan", Toast.LENGTH_SHORT).show()
        }
        binding.layoutTentang.setOnClickListener {
            Toast.makeText(requireContext(), "FixMyFit v1.0\nAplikasi pencarian jasa permak pakaian", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}