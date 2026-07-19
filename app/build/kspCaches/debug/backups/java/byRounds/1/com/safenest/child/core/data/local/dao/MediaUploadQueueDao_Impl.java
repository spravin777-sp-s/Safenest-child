package com.safenest.child.core.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.safenest.child.core.data.local.entity.MediaUploadQueueEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MediaUploadQueueDao_Impl implements MediaUploadQueueDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MediaUploadQueueEntity> __insertionAdapterOfMediaUploadQueueEntity;

  private final EntityDeletionOrUpdateAdapter<MediaUploadQueueEntity> __updateAdapterOfMediaUploadQueueEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOldUploaded;

  public MediaUploadQueueDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMediaUploadQueueEntity = new EntityInsertionAdapter<MediaUploadQueueEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `media_upload_queue` (`id`,`childId`,`localFilePath`,`folder`,`resourceType`,`uploadedAt`,`cloudinaryUrl`,`retryCount`,`isUploaded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MediaUploadQueueEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getChildId());
        statement.bindString(3, entity.getLocalFilePath());
        statement.bindString(4, entity.getFolder());
        statement.bindString(5, entity.getResourceType());
        if (entity.getUploadedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getUploadedAt());
        }
        if (entity.getCloudinaryUrl() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCloudinaryUrl());
        }
        statement.bindLong(8, entity.getRetryCount());
        final int _tmp = entity.isUploaded() ? 1 : 0;
        statement.bindLong(9, _tmp);
      }
    };
    this.__updateAdapterOfMediaUploadQueueEntity = new EntityDeletionOrUpdateAdapter<MediaUploadQueueEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `media_upload_queue` SET `id` = ?,`childId` = ?,`localFilePath` = ?,`folder` = ?,`resourceType` = ?,`uploadedAt` = ?,`cloudinaryUrl` = ?,`retryCount` = ?,`isUploaded` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MediaUploadQueueEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getChildId());
        statement.bindString(3, entity.getLocalFilePath());
        statement.bindString(4, entity.getFolder());
        statement.bindString(5, entity.getResourceType());
        if (entity.getUploadedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getUploadedAt());
        }
        if (entity.getCloudinaryUrl() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCloudinaryUrl());
        }
        statement.bindLong(8, entity.getRetryCount());
        final int _tmp = entity.isUploaded() ? 1 : 0;
        statement.bindLong(9, _tmp);
        statement.bindLong(10, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteOldUploaded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM media_upload_queue WHERE isUploaded = 1 AND uploadedAt < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final MediaUploadQueueEntity entry,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMediaUploadQueueEntity.insertAndReturnId(entry);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final MediaUploadQueueEntity entry,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMediaUploadQueueEntity.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOldUploaded(final long cutoff, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOldUploaded.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, cutoff);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOldUploaded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getPendingUploads(
      final Continuation<? super List<MediaUploadQueueEntity>> $completion) {
    final String _sql = "SELECT * FROM media_upload_queue WHERE isUploaded = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MediaUploadQueueEntity>>() {
      @Override
      @NonNull
      public List<MediaUploadQueueEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
          final int _cursorIndexOfLocalFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "localFilePath");
          final int _cursorIndexOfFolder = CursorUtil.getColumnIndexOrThrow(_cursor, "folder");
          final int _cursorIndexOfResourceType = CursorUtil.getColumnIndexOrThrow(_cursor, "resourceType");
          final int _cursorIndexOfUploadedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "uploadedAt");
          final int _cursorIndexOfCloudinaryUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "cloudinaryUrl");
          final int _cursorIndexOfRetryCount = CursorUtil.getColumnIndexOrThrow(_cursor, "retryCount");
          final int _cursorIndexOfIsUploaded = CursorUtil.getColumnIndexOrThrow(_cursor, "isUploaded");
          final List<MediaUploadQueueEntity> _result = new ArrayList<MediaUploadQueueEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MediaUploadQueueEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpChildId;
            _tmpChildId = _cursor.getString(_cursorIndexOfChildId);
            final String _tmpLocalFilePath;
            _tmpLocalFilePath = _cursor.getString(_cursorIndexOfLocalFilePath);
            final String _tmpFolder;
            _tmpFolder = _cursor.getString(_cursorIndexOfFolder);
            final String _tmpResourceType;
            _tmpResourceType = _cursor.getString(_cursorIndexOfResourceType);
            final Long _tmpUploadedAt;
            if (_cursor.isNull(_cursorIndexOfUploadedAt)) {
              _tmpUploadedAt = null;
            } else {
              _tmpUploadedAt = _cursor.getLong(_cursorIndexOfUploadedAt);
            }
            final String _tmpCloudinaryUrl;
            if (_cursor.isNull(_cursorIndexOfCloudinaryUrl)) {
              _tmpCloudinaryUrl = null;
            } else {
              _tmpCloudinaryUrl = _cursor.getString(_cursorIndexOfCloudinaryUrl);
            }
            final int _tmpRetryCount;
            _tmpRetryCount = _cursor.getInt(_cursorIndexOfRetryCount);
            final boolean _tmpIsUploaded;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsUploaded);
            _tmpIsUploaded = _tmp != 0;
            _item = new MediaUploadQueueEntity(_tmpId,_tmpChildId,_tmpLocalFilePath,_tmpFolder,_tmpResourceType,_tmpUploadedAt,_tmpCloudinaryUrl,_tmpRetryCount,_tmpIsUploaded);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
