package com.sumuptool.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import android.content.Context

public actual class DriverFactory(private val context: Context) {
    public actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(SumUpDatabase.Schema, context, "sumup.db")
}