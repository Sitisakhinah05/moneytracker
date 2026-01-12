package com.example.moneytracker.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.moneytracker.databinding.FragmentAddTransactionBinding
import com.example.moneytracker.model.Transaction
import com.example.moneytracker.utils.NotificationHelper
import com.google.firebase.database.FirebaseDatabase

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!

    private var editId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)

        val db = FirebaseDatabase.getInstance().getReference("transactions")

        // ✅ SET SPINNER (WAJIB)
        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listOf("Masuk", "Keluar")
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerType.adapter = spinnerAdapter

        // 🔄 MODE EDIT
        arguments?.let {
            editId = it.getString("id")
            binding.etTitle.setText(it.getString("title"))
            binding.etAmount.setText(it.getInt("amount").toString())

            val type = it.getString("type")
            val position = if (type == "Masuk") 0 else 1
            binding.spinnerType.setSelection(position)

            binding.btnSave.text = "Update"
        }

        binding.btnSave.setOnClickListener {

            val title = binding.etTitle.text.toString().trim()
            val amountText = binding.etAmount.text.toString().trim()
            val type = binding.spinnerType.selectedItem.toString()

            // ✅ VALIDASI
            if (title.isEmpty() || amountText.isEmpty()) {
                Toast.makeText(requireContext(), "Data tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountText.toIntOrNull()
            if (amount == null) {
                Toast.makeText(requireContext(), "Nominal harus angka", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val id = editId ?: db.push().key
            if (id == null) {
                Toast.makeText(requireContext(), "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val trx = Transaction(
                id = id,
                title = title,
                amount = amount,
                type = type
            )

            db.child(id).setValue(trx)
                .addOnSuccessListener {
                    NotificationHelper.show(requireContext(), "Transaksi berhasil disimpan")
                    Toast.makeText(requireContext(), "Data tersimpan", Toast.LENGTH_SHORT).show()

                    parentFragmentManager.popBackStack()
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), it.message, Toast.LENGTH_SHORT).show()
                }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
