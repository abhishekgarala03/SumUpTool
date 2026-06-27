package com.sumuptool.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

public actual class DriverFactory {
    public actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(SumUpDatabase.Schema, "sumup.db")
}