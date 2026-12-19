package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val folder: String = "General",
    val accentHex: String = "#007A78",
    val isPinnedOnStart: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "extensions")
data class ExtensionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val version: String = "1.0.0",
    val author: String = "Custom",
    val category: String = "Productivity",
    val matchPattern: String = "*://*/*",
    val runAt: String = "document_end", // document_start | document_end
    val jsCode: String = "",
    val cssCode: String = "",
    val enabled: Boolean = false,
    val builtIn: Boolean = false,
    val modifiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ad_rules")
data class AdRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val sourceLabel: String = "Custom File",
    val content: String,
    val ruleCount: Int = 0,
    val enabled: Boolean = true,
    val builtIn: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "proxy_profiles")
data class ProxyProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val protocol: String = "HTTP", // HTTP | HTTPS | SOCKS5
    val host: String,
    val port: Int,
    val bypassList: String = "localhost,127.0.0.1",
    val notes: String = "",
    val active: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dict_entries")
data class DictEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val burmese: String,
    val pronunciation: String,
    val partOfSpeech: String,
    val category: String,
    val exampleEn: String,
    val exampleMy: String
)
