package com.launcherfay.app.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "space")
data class Space(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String = "",
    @ColumnInfo(name = "order_column")
    val order: Int = 0,
    val apps: List<AppLink> = emptyList()
)

@Entity(
    tableName = "app_link",
    foreignKeys = [
        ForeignKey(
            entity = Space::class,
            parentColumns = ["id"],
            childColumns = ["space_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["space_id"])]
)
data class AppLink(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "space_id")
    val spaceId: Long = 0,
    val packageName: String = "",
    val launchIntent: String = "",
    val icon: String? = null,
    val annotation: String? = null,
    val enabled: Boolean = true
)

fun createDefaultSpaces(): List<Space> {
    return listOf(
        Space(
            id = 1,
            name = "Communication",
            order = 0,
            apps = listOf(
                AppLink(packageName = "com.whatsapp", launchIntent = "whatsapp", enabled = true),
                AppLink(packageName = "org.telegram.messenger", launchIntent = "telegram", enabled = true),
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 2,
            name = "Ideas",
            order = 1,
            apps = listOf(
                AppLink(packageName = "com.google.android.youtube", launchIntent = "youtube", enabled = true),
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 3,
            name = "Work",
            order = 2,
            apps = listOf(
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 4,
            name = "Finance",
            order = 3,
            apps = listOf(
                AppLink(packageName = "com.google.android.gm", launchIntent = "gmail", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true)
            )
        ),
        Space(
            id = 10,
            name = "Household",
            order = 4,
            apps = listOf(
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 5,
            name = "Kitchen",
            order = 5,
            apps = listOf(
                AppLink(packageName = "com.google.android.youtube", launchIntent = "youtube", enabled = true),
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 6,
            name = "Health",
            order = 6,
            apps = listOf(
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 7,
            name = "Hobbies",
            order = 7,
            apps = listOf(
                AppLink(packageName = "com.pinterest", launchIntent = "pinterest", enabled = true),
                AppLink(packageName = "com.linerfay.app", launchIntent = "linerfay", annotation = "by launcherfay author", enabled = true),
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 8,
            name = "Learning",
            order = 8,
            apps = listOf(
                AppLink(packageName = "com.google.android.youtube", launchIntent = "youtube", enabled = true),
                AppLink(packageName = "com.google.android.apps.translate", launchIntent = "translate", enabled = true),
                AppLink(packageName = "com.android.chrome", launchIntent = "chrome", enabled = true),
                AppLink(packageName = "com.google.android.apps.bard", launchIntent = "gemini", enabled = true),
                AppLink(packageName = "com.google.android.keep", launchIntent = "keep", enabled = true),
                AppLink(packageName = "com.google.android.calendar", launchIntent = "calendar", enabled = true),
                AppLink(packageName = "com.google.android.apps.tasks", launchIntent = "tasks", enabled = true),
                AppLink(packageName = "com.google.android.apps.nbu.files", launchIntent = "files", enabled = true)
            )
        ),
        Space(
            id = 11,
            name = "Entertainment",
            order = 10,
            apps = listOf(
                AppLink(packageName = "com.linerfay.app", launchIntent = "linerfay", annotation = "by launcherfay author", enabled = true)
            )
        ), // by launcherfay author
        Space(
            id = 9,
            name = "Distractions",
            order = 9,
            apps = listOf(
                AppLink(packageName = "com.instagram.android", launchIntent = "instagram", enabled = true),
                AppLink(packageName = "com.zhiliaoapp.musically", launchIntent = "tiktok", enabled = true),
                AppLink(packageName = "com.google.android.youtube", launchIntent = "youtube", enabled = true),
                AppLink(packageName = "com.facebook.katana", launchIntent = "facebook", enabled = true)
            )
        )
    )
}
