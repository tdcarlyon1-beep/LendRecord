package com.carlyonapps.lendrecord.core.database.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity;
import java.lang.Class;
import java.lang.Exception;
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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AccessoryDao_Impl implements AccessoryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AccessoryEntity> __insertionAdapterOfAccessoryEntity;

  private final SharedSQLiteStatement __preparedStmtOfSetReturned;

  private final EntityUpsertionAdapter<AccessoryEntity> __upsertionAdapterOfAccessoryEntity;

  public AccessoryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAccessoryEntity = new EntityInsertionAdapter<AccessoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `accessories` (`id`,`loanRecordId`,`name`,`isReturned`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccessoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindString(3, entity.getName());
        final int _tmp = entity.isReturned() ? 1 : 0;
        statement.bindLong(4, _tmp);
      }
    };
    this.__preparedStmtOfSetReturned = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE accessories SET isReturned = ? WHERE id = ?";
        return _query;
      }
    };
    this.__upsertionAdapterOfAccessoryEntity = new EntityUpsertionAdapter<AccessoryEntity>(new EntityInsertionAdapter<AccessoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `accessories` (`id`,`loanRecordId`,`name`,`isReturned`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccessoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindString(3, entity.getName());
        final int _tmp = entity.isReturned() ? 1 : 0;
        statement.bindLong(4, _tmp);
      }
    }, new EntityDeletionOrUpdateAdapter<AccessoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `accessories` SET `id` = ?,`loanRecordId` = ?,`name` = ?,`isReturned` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AccessoryEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindString(3, entity.getName());
        final int _tmp = entity.isReturned() ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindString(5, entity.getId());
      }
    });
  }

  @Override
  public Object insertAllForRestore(final List<AccessoryEntity> accessories,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAccessoryEntity.insert(accessories);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setReturned(final String id, final boolean returned,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetReturned.acquire();
        int _argIndex = 1;
        final int _tmp = returned ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfSetReturned.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertAll(final List<AccessoryEntity> accessories,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfAccessoryEntity.upsert(accessories);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AccessoryEntity>> observeForLoan(final String loanRecordId) {
    final String _sql = "SELECT * FROM accessories WHERE loanRecordId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, loanRecordId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"accessories"}, new Callable<List<AccessoryEntity>>() {
      @Override
      @NonNull
      public List<AccessoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIsReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "isReturned");
          final List<AccessoryEntity> _result = new ArrayList<AccessoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccessoryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final boolean _tmpIsReturned;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsReturned);
            _tmpIsReturned = _tmp != 0;
            _item = new AccessoryEntity(_tmpId,_tmpLoanRecordId,_tmpName,_tmpIsReturned);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllForBackup(final Continuation<? super List<AccessoryEntity>> $completion) {
    final String _sql = "SELECT * FROM accessories";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AccessoryEntity>>() {
      @Override
      @NonNull
      public List<AccessoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfIsReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "isReturned");
          final List<AccessoryEntity> _result = new ArrayList<AccessoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccessoryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final boolean _tmpIsReturned;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsReturned);
            _tmpIsReturned = _tmp != 0;
            _item = new AccessoryEntity(_tmpId,_tmpLoanRecordId,_tmpName,_tmpIsReturned);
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
