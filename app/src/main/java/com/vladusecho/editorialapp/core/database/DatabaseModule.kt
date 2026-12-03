package com.vladusecho.editorialapp.core.database

import android.content.Context
import androidx.room.Room
import com.vladusecho.editorialapp.core.database.dao.ArticleDao
import com.vladusecho.editorialapp.core.database.dao.BookmarkDao
import com.vladusecho.editorialapp.core.database.dao.CommentDao
import com.vladusecho.editorialapp.core.database.dao.MyArticleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EditorialDatabase {
        return Room.databaseBuilder(
            context,
            EditorialDatabase::class.java,
            "editorial_app.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideArticleDao(db: EditorialDatabase): ArticleDao = db.articleDao()

    @Provides
    fun provideMyArticleDao(db: EditorialDatabase): MyArticleDao = db.myArticleDao()

    @Provides
    fun provideBookmarkDao(db: EditorialDatabase): BookmarkDao = db.bookmarkDao()

    @Provides
    fun provideCommentDao(db: EditorialDatabase): CommentDao = db.commentDao()
}
