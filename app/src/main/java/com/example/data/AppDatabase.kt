package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.NewsArticle
import com.example.model.NewsCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_articles")
data class CachedArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val url: String,
    val imageUrl: String?,
    val sourceName: String,
    val publishedAtMillis: Long,
    val areaTagEn: String,
    val areaTagMr: String,
    val categoryId: String,
    val language: String,
    val isBookmarked: Boolean = false,
    val cachedAtMillis: Long = System.currentTimeMillis()
) {
    fun toModel(): NewsArticle = NewsArticle(
        id = id,
        title = title,
        description = description,
        url = url,
        imageUrl = imageUrl,
        sourceName = sourceName,
        publishedAtMillis = publishedAtMillis,
        areaTagEn = areaTagEn,
        areaTagMr = areaTagMr,
        category = NewsCategory.fromId(categoryId),
        language = language,
        isBookmarked = isBookmarked
    )

    companion object {
        fun fromModel(article: NewsArticle): CachedArticleEntity = CachedArticleEntity(
            id = article.id,
            title = article.title,
            description = article.description,
            url = article.url,
            imageUrl = article.imageUrl,
            sourceName = article.sourceName,
            publishedAtMillis = article.publishedAtMillis,
            areaTagEn = article.areaTagEn,
            areaTagMr = article.areaTagMr,
            categoryId = article.category.id,
            language = article.language,
            isBookmarked = article.isBookmarked
        )
    }
}

@Dao
interface ArticleDao {
    @Query("SELECT * FROM cached_articles ORDER BY publishedAtMillis DESC")
    fun observeAllArticles(): Flow<List<CachedArticleEntity>>

    @Query("SELECT * FROM cached_articles WHERE isBookmarked = 1 ORDER BY publishedAtMillis DESC")
    fun observeBookmarks(): Flow<List<CachedArticleEntity>>

    @Query("SELECT id FROM cached_articles WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CachedArticleEntity>)

    @Query("UPDATE cached_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE cached_articles SET imageUrl = :imageUrl WHERE id = :id")
    suspend fun updateImageUrl(id: String, imageUrl: String)

    @Query("DELETE FROM cached_articles WHERE isBookmarked = 0")
    suspend fun clearNonBookmarkedCache()

    @Query("DELETE FROM cached_articles")
    suspend fun clearAll()
}

@Database(entities = [CachedArticleEntity::class], version = 1, exportSchema = false)
abstract class PunePulseDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao

    companion object {
        @Volatile
        private var INSTANCE: PunePulseDatabase? = null

        fun getInstance(context: Context): PunePulseDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PunePulseDatabase::class.java,
                    "pune_pulse_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
