package com.example.moneytracker.adapter

import android.content.Context
import android.view.*
import android.widget.*
import com.example.moneytracker.R
import com.example.moneytracker.model.Transaction

class TransactionAdapter(
    private val context: Context,
    private val list: List<Transaction>,
    private val onEdit: (Transaction) -> Unit,
    private val onDelete: (Transaction) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = list.size
    override fun getItem(position: Int): Transaction = list[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_transaction, parent, false)

        val trx = list[position]

        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvAmount = view.findViewById<TextView>(R.id.tvAmount)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        tvTitle.text = trx.title
        tvAmount.text = "Rp ${trx.amount}"

        // ✏️ EDIT
        btnEdit.setOnClickListener {
            onEdit(trx)
        }

        // 🗑️ DELETE
        btnDelete.setOnClickListener {
            onDelete(trx)
        }

        return view
    }
}
