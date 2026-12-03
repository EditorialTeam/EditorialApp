package com.vladusecho.editorialapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vladusecho.editorialapp.core.database.dao.ArticleDao
import com.vladusecho.editorialapp.core.database.dao.BookmarkDao
import com.vladusecho.editorialapp.core.database.dao.CommentDao
import com.vladusecho.editorialapp.core.database.dao.MyArticleDao
import com.vladusecho.editorialapp.core.database.entity.ArticleEntity
import com.vladusecho.editorialapp.core.database.entity.BookmarkEntity
import com.vladusecho.editorialapp.core.database.entity.CommentEntity
import com.vladusecho.editorialapp.core.database.entity.MyArticleEntity

@Database(
    entities = [
        ArticleEntity::class,
        MyArticleEntity::class,
        BookmarkEntity::class,
        CommentEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class EditorialDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun myArticleDao(): MyArticleDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun commentDao(): CommentDao
}
