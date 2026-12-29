package com.launcherfay.app.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recent_app",
    indices = [Index(value = ["space_id"])],
    primaryKeys = ["space_id", "package_name"]
)
data class RecentAppEntity(
    @ColumnInfo(name = "space_id")
    val spaceId: Long,
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "label")
    val label: String,
    @ColumnInfo(name = "position")
    val position: Int,
    @ColumnInfo(name = "annotation")
    val annotation: String? = null
) {
    fun toDomain(): RecentAppEntry {
        return RecentAppEntry(
            packageName = packageName,
            label = label,
            spaceId = spaceId,
            spaceName = null,
            annotation = annotation
        )
    }
}