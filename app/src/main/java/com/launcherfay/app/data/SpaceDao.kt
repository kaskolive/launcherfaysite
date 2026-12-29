package com.launcherfay.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.launcherfay.app.model.AppLink
import com.launcherfay.app.model.RecentAppEntity
import com.launcherfay.app.model.Space
import kotlinx.coroutines.flow.Flow

@Dao
interface SpaceDao {
    @Query("SELECT * FROM space ORDER BY order_column ASC")
    fun getAllSpaces(): Flow<List<Space>>

    @Query("SELECT * FROM space ORDER BY order_column ASC")
    suspend fun getAllSpacesOnce(): List<Space>

    @Query("SELECT * FROM space WHERE id = :spaceId")
    suspend fun getSpaceById(spaceId: Long): Space?

    @Query("SELECT * FROM space WHERE name = :name LIMIT 1")
    suspend fun getSpaceByName(name: String): Space?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpace(space: Space): Long

    @Update
    suspend fun updateSpace(space: Space)

    @Query("DELETE FROM space WHERE id = :spaceId")
    suspend fun deleteSpace(spaceId: Long)

    @Query("DELETE FROM space")
    suspend fun deleteAllSpaces()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppLink(appLink: AppLink)

    @Query("SELECT * FROM app_link WHERE space_id = :spaceId")
    suspend fun getAppLinksForSpace(spaceId: Long): List<AppLink>

    @Query("DELETE FROM app_link WHERE space_id = :spaceId")
    suspend fun deleteAppLinksForSpace(spaceId: Long)

    @Query("SELECT * FROM recent_app WHERE space_id = :spaceId ORDER BY position ASC")
    suspend fun getRecentAppsForSpace(spaceId: Long): List<RecentAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentApp(entry: RecentAppEntity)

    @Query("DELETE FROM recent_app WHERE space_id = :spaceId AND package_name = :packageName")
    suspend fun deleteRecentApp(spaceId: Long, packageName: String)

    @Query("DELETE FROM recent_app WHERE space_id = :spaceId")
    suspend fun deleteAllRecentAppsForSpace(spaceId: Long)

    @Transaction
    suspend fun insertSpaceWithApps(space: Space, apps: List<AppLink>) {
        val insertedId = insertSpace(space.copy(apps = apps))
        val targetSpaceId = if (space.id > 0L) space.id else insertedId
        deleteAppLinksForSpace(targetSpaceId)
        apps.forEach { appLink ->
            insertAppLink(appLink.copy(id = 0, spaceId = targetSpaceId))
        }
    }

    @Transaction
    suspend fun updateSpaceWithApps(space: Space, apps: List<AppLink>) {
        updateSpace(space.copy(apps = apps))
        deleteAppLinksForSpace(space.id)
        apps.forEach { appLink ->
            insertAppLink(appLink.copy(id = 0, spaceId = space.id))
        }
    }

    @Transaction
    suspend fun getSpaceWithApps(spaceId: Long): SpaceWithApps? {
        val space = getSpaceById(spaceId) ?: return null
        val apps = getAppLinksForSpace(spaceId)
        return SpaceWithApps(space, apps)
    }
}

data class SpaceWithApps(
    val space: Space,
    val apps: List<AppLink>
)
