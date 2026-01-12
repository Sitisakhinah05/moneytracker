package com.example.moneytracker.main

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.moneytracker.R
import com.example.moneytracker.adapter.TransactionAdapter
import com.example.moneytracker.databinding.FragmentHomeBinding
import com.example.moneytracker.model.Transaction
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseReference
    private val list = mutableListOf<Transaction>()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        db = FirebaseDatabase.getInstance().getReference("transactions")

        adapter = TransactionAdapter(
            requireContext(),
            list,
            onEdit = { trx ->
                val bundle = Bundle().apply {
                    putString("id", trx.id)
                    putString("title", trx.title)
                    putInt("amount", trx.amount)
                    putString("type", trx.type)
                }

                val fragment = AddTransactionFragment()
                fragment.arguments = bundle

                parentFragmentManager.beginTransaction()
                    .replace(R.id.container, fragment)
                    .addToBackStack(null)
                    .commit()
            },
            onDelete = { trx ->
                db.child(trx.id).removeValue()
                Toast.makeText(requireContext(), "Data dihapus", Toast.LENGTH_SHORT).show()
            }
        )

        binding.listView.adapter = adapter

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                for (data in snapshot.children) {
                    data.getValue(Transaction::class.java)?.let {
                        list.add(it)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
