package com.moneymap.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Wallet(val id: Long, val name: String, val balance: Long)

class MoneyDb(context: Context) : SQLiteOpenHelper(context, "moneymap.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE wallets (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, initial_balance INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "wallet_id INTEGER NOT NULL, type TEXT NOT NULL, amount INTEGER NOT NULL, " +
                "category TEXT NOT NULL, note TEXT NOT NULL, date INTEGER NOT NULL, " +
                "transfer_id INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun addWallet(name: String, initialBalance: Long) {
        val values = ContentValues().apply {
            put("name", name)
            put("initial_balance", initialBalance)
        }
        writableDatabase.insert("wallets", null, values)
    }

    fun getWallets(): List<Wallet> {
        val result = mutableListOf<Wallet>()
        val cursor = readableDatabase.rawQuery(
            "SELECT w.id, w.name, w.initial_balance + COALESCE(SUM(CASE " +
                "WHEN t.type IN ('IN','TRANSFER_IN') THEN t.amount " +
                "WHEN t.type IN ('OUT','TRANSFER_OUT') THEN -t.amount END), 0) " +
                "FROM wallets w LEFT JOIN transactions t ON t.wallet_id = w.id " +
                "GROUP BY w.id ORDER BY w.id", null
        )
        cursor.use {
            while (it.moveToNext()) {
                result.add(Wallet(it.getLong(0), it.getString(1), it.getLong(2)))
            }
        }
        return result
    }
}