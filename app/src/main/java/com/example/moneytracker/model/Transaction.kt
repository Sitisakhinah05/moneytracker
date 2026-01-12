package com.example.moneytracker.model

data class Transaction(
    var id: String = "",
    var title: String = "",
    var amount: Int = 0,
    var type: String = ""
)
