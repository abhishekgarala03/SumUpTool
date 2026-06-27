package com.sumuptool.core.database

import app.cash.sqldelight.db.SqlDriver
import com.sumuptool.core.database.models.CollectionEntity
import com.sumuptool.core.database.models.ProviderEntity
import com.sumuptool.core.database.models.SummaryEntity

/** Public entity aliases — re-exported here for call-site convenience. */
public typealias ProviderEntityAlias = ProviderEntity
public typealias SummaryEntityAlias = SummaryEntity
public typealias CollectionEntityAlias = CollectionEntity

/** Obtains a [SqlDriver] appropriate for the current platform. */
public expect class DriverFactory {
    public fun createDriver(): SqlDriver
}