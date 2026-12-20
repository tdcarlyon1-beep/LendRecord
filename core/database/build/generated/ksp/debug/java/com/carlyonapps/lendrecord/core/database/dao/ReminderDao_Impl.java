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
import com.carlyonapps.lendrecord.core.database.entity.ReminderEntity;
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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ReminderDao_Impl implements ReminderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ReminderEntity> __insertionAdapterOfReminderEntity;

  private final SharedSQLiteStatement __preparedStmtOfCancelAllForLoan;

  private final EntityUpsertionAdapter<ReminderEntity> __upsertionAdapterOfReminderEntity;

  public ReminderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReminderEntity = new EntityInsertionAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reminders` (`id`,`loanRecordId`,`triggerAtMillis`,`workRequestId`,`isCancelled`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindLong(3, entity.getTriggerAtMillis());
        if (entity.getWorkRequestId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getWorkRequestId());
        }
        final int _tmp = entity.isCancelled() ? 1 : 0;
        statement.bindLong(5, _tmp);
      }
    };
    this.__preparedStmtOfCancelAllForLoan = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE reminders SET isCancelled = 1 WHERE loanRecordId = ?";
        return _query;
      }
    };
    this.__upsertionAdapterOfReminderEntity = new EntityUpsertionAdapter<ReminderEntity>(new EntityInsertionAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `reminders` (`id`,`loanRecordId`,`triggerAtMillis`,`workRequestId`,`isCancelled`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindLong(3, entity.getTriggerAtMillis());
        if (entity.getWorkRequestId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getWorkRequestId());
        }
        final int _tmp = entity.isCancelled() ? 1 : 0;
        statement.bindLong(5, _tmp);
      }
    }, new EntityDeletionOrUpdateAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `reminders` SET `id` = ?,`loanRecordId` = ?,`triggerAtMillis` = ?,`workRequestId` = ?,`isCancelled` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getLoanRecordId());
        statement.bindLong(3, entity.getTriggerAtMillis());
        if (entity.getWorkRequestId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getWorkRequestId());
        }
        final int _tmp = entity.isCancelled() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindString(6, entity.getId());
      }
    });
  }

  @Override
  public Object insertAllForRestore(final List<ReminderEntity> reminders,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfReminderEntity.insert(reminders);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object cancelAllForLoan(final String loanRecordId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfCancelAllForLoan.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, loanRecordId);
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
          __preparedStmtOfCancelAllForLoan.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final ReminderEntity reminder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfReminderEntity.upsert(reminder);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object activeForLoan(final String loanRecordId,
      final Continuation<? super List<ReminderEntity>> $completion) {
    final String _sql = "SELECT * FROM reminders WHERE loanRecordId = ? AND isCancelled = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, loanRecordId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReminderEntity>>() {
      @Override
      @NonNull
      public List<ReminderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfTriggerAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerAtMillis");
          final int _cursorIndexOfWorkRequestId = CursorUtil.getColumnIndexOrThrow(_cursor, "workRequestId");
          final int _cursorIndexOfIsCancelled = CursorUtil.getColumnIndexOrThrow(_cursor, "isCancelled");
          final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            final long _tmpTriggerAtMillis;
            _tmpTriggerAtMillis = _cursor.getLong(_cursorIndexOfTriggerAtMillis);
            final String _tmpWorkRequestId;
            if (_cursor.isNull(_cursorIndexOfWorkRequestId)) {
              _tmpWorkRequestId = null;
            } else {
              _tmpWorkRequestId = _cursor.getString(_cursorIndexOfWorkRequestId);
            }
            final boolean _tmpIsCancelled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCancelled);
            _tmpIsCancelled = _tmp != 0;
            _item = new ReminderEntity(_tmpId,_tmpLoanRecordId,_tmpTriggerAtMillis,_tmpWorkRequestId,_tmpIsCancelled);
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

  @Override
  public Object getAllForBackup(final Continuation<? super List<ReminderEntity>> $completion) {
    final String _sql = "SELECT * FROM reminders";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReminderEntity>>() {
      @Override
      @NonNull
      public List<ReminderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfTriggerAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "triggerAtMillis");
          final int _cursorIndexOfWorkRequestId = CursorUtil.getColumnIndexOrThrow(_cursor, "workRequestId");
          final int _cursorIndexOfIsCancelled = CursorUtil.getColumnIndexOrThrow(_cursor, "isCancelled");
          final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            final long _tmpTriggerAtMillis;
            _tmpTriggerAtMillis = _cursor.getLong(_cursorIndexOfTriggerAtMillis);
            final String _tmpWorkRequestId;
            if (_cursor.isNull(_cursorIndexOfWorkRequestId)) {
              _tmpWorkRequestId = null;
            } else {
              _tmpWorkRequestId = _cursor.getString(_cursorIndexOfWorkRequestId);
            }
            final boolean _tmpIsCancelled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCancelled);
            _tmpIsCancelled = _tmp != 0;
            _item = new ReminderEntity(_tmpId,_tmpLoanRecordId,_tmpTriggerAtMillis,_tmpWorkRequestId,_tmpIsCancelled);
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
