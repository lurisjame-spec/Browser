package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VelaDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY isPinnedOnStart DESC, createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isPinnedOnStart = 1 ORDER BY createdAt ASC LIMIT 8")
    fun observePinnedBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE url = :url LIMIT 1")
    suspend fun getBookmarkByUrl(url: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(bookmarks: List<BookmarkEntity>)

    @Update
    suspend fun updateBookmark(bookmark: BookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkEntity)

    @Query("SELECT COUNT(*) FROM bookmarks")
    suspend fun countBookmarks(): Int

    // History
    @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 200")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    // Extensions
    @Query("SELECT * FROM extensions ORDER BY builtIn DESC, enabled DESC, name ASC")
    fun observeExtensions(): Flow<List<ExtensionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtension(extension: ExtensionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtensions(extensions: List<ExtensionEntity>)

    @Update
    suspend fun updateExtension(extension: ExtensionEntity)

    @Query("UPDATE extensions SET enabled = :enabled, modifiedAt = :now WHERE id = :id")
    suspend fun setExtensionEnabled(id: Long, enabled: Boolean, now: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteExtension(extension: ExtensionEntity)

    @Query("SELECT COUNT(*) FROM extensions")
    suspend fun countExtensions(): Int

    // Ad Rules
    @Query("SELECT * FROM ad_rules ORDER BY builtIn DESC, enabled DESC, name ASC")
    fun observeAdRules(): Flow<List<AdRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdRule(rule: AdRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdRules(rules: List<AdRuleEntity>)

    @Update
    suspend fun updateAdRule(rule: AdRuleEntity)

    @Query("UPDATE ad_rules SET enabled = :enabled, updatedAt = :now WHERE id = :id")
    suspend fun setAdRuleEnabled(id: Long, enabled: Boolean, now: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteAdRule(rule: AdRuleEntity)

    @Query("SELECT COUNT(*) FROM ad_rules")
    suspend fun countAdRules(): Int

    // Proxy Profiles
    @Query("SELECT * FROM proxy_profiles ORDER BY active DESC, name ASC")
    fun observeProxyProfiles(): Flow<List<ProxyProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProxyProfile(profile: ProxyProfileEntity): Long

    @Update
    suspend fun updateProxyProfile(profile: ProxyProfileEntity)

    @Delete
    suspend fun deleteProxyProfile(profile: ProxyProfileEntity)

    @Query("UPDATE proxy_profiles SET active = 0")
    suspend fun deactivateAllProxies()

    @Query("UPDATE proxy_profiles SET active = 1 WHERE id = :id")
    suspend fun activateProxyById(id: Long)

    // Dictionary
    @Query("SELECT * FROM dict_entries ORDER BY word ASC")
    fun observeAllDictEntries(): Flow<List<DictEntryEntity>>

    @Query(
        "SELECT * FROM dict_entries WHERE " +
            "word LIKE '%' || :query || '%' OR " +
            "burmese LIKE '%' || :query || '%' OR " +
            "pronunciation LIKE '%' || :query || '%' " +
            "ORDER BY CASE WHEN LOWER(word) = LOWER(:query) THEN 0 " +
            "WHEN LOWER(word) LIKE LOWER(:query) || '%' THEN 1 ELSE 2 END, word ASC LIMIT 60"
    )
    fun searchDictEntries(query: String): Flow<List<DictEntryEntity>>

    @Query("SELECT * FROM dict_entries WHERE LOWER(word) = LOWER(:exact) LIMIT 1")
    suspend fun findExactWord(exact: String): DictEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDictEntries(entries: List<DictEntryEntity>)

    @Query("SELECT COUNT(*) FROM dict_entries")
    suspend fun countDictEntries(): Int
}
