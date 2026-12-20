package com.carlyonapps.lendrecord.core.database.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.carlyonapps.lendrecord.core.database.Converters;
import com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity;
import com.carlyonapps.lendrecord.core.database.entity.ActivityType;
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
public final class ActivityLogDao_Impl implements ActivityLogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ActivityLogEntryEntity> __insertionAdapterOfActivityLogEntryEntity;

  private final Converters __converters = new Converters();

  public ActivityLogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfActivityLogEntryEntity = new EntityInsertionAdapter<ActivityLogEntryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `activity_log` (`id`,`loanRecordId`,`personId`,`type`,`previousValue`,`newValue`,`timestamp`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ActivityLogEntryEntity entity) {
        statement.bindString(1, entity.getId());
        if (entity.getLoanRecordId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getLoanRecordId());
        }
        if (entity.getPersonId() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPersonId());
        }
        final String _tmp = __converters.fromActivityType(entity.getType());
        statement.bindString(4, _tmp);
        if (entity.getPreviousValue() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getPreviousValue());
        }
        if (entity.getNewValue() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getNewValue());
        }
        statement.bindLong(7, entity.getTimestamp());
      }
    };
  }

  @Override
  public Object insert(final ActivityLogEntryEntity entry,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfActivityLogEntryEntity.insert(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ActivityLogEntryEntity>> observeForLoan(final String loanRecordId) {
    final String _sql = "SELECT * FROM activity_log WHERE loanRecordId = ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, loanRecordId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"activity_log"}, new Callable<List<ActivityLogEntryEntity>>() {
      @Override
      @NonNull
      public List<ActivityLogEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPreviousValue = CursorUtil.getColumnIndexOrThrow(_cursor, "previousValue");
          final int _cursorIndexOfNewValue = CursorUtil.getColumnIndexOrThrow(_cursor, "newValue");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<ActivityLogEntryEntity> _result = new ArrayList<ActivityLogEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityLogEntryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            if (_cursor.isNull(_cursorIndexOfLoanRecordId)) {
              _tmpLoanRecordId = null;
            } else {
              _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            }
            final String _tmpPersonId;
            if (_cursor.isNull(_cursorIndexOfPersonId)) {
              _tmpPersonId = null;
            } else {
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            }
            final ActivityType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toActivityType(_tmp);
            final String _tmpPreviousValue;
            if (_cursor.isNull(_cursorIndexOfPreviousValue)) {
              _tmpPreviousValue = null;
            } else {
              _tmpPreviousValue = _cursor.getString(_cursorIndexOfPreviousValue);
            }
            final String _tmpNewValue;
            if (_cursor.isNull(_cursorIndexOfNewValue)) {
              _tmpNewValue = null;
            } else {
              _tmpNewValue = _cursor.getString(_cursorIndexOfNewValue);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new ActivityLogEntryEntity(_tmpId,_tmpLoanRecordId,_tmpPersonId,_tmpType,_tmpPreviousValue,_tmpNewValue,_tmpTimestamp);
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
  public Flow<List<ActivityLogEntryEntity>> observeRecent(final int limit) {
    final String _sql = "SELECT * FROM activity_log ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"activity_log"}, new Callable<List<ActivityLogEntryEntity>>() {
      @Override
      @NonNull
      public List<ActivityLogEntryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfLoanRecordId = CursorUtil.getColumnIndexOrThrow(_cursor, "loanRecordId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfPreviousValue = CursorUtil.getColumnIndexOrThrow(_cursor, "previousValue");
          final int _cursorIndexOfNewValue = CursorUtil.getColumnIndexOrThrow(_cursor, "newValue");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<ActivityLogEntryEntity> _result = new ArrayList<ActivityLogEntryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityLogEntryEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            if (_cursor.isNull(_cursorIndexOfLoanRecordId)) {
              _tmpLoanRecordId = null;
            } else {
              _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            }
            final String _tmpPersonId;
            if (_cursor.isNull(_cursorIndexOfPersonId)) {
              _tmpPersonId = null;
            } else {
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            }
            final ActivityType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toActivityType(_tmp);
            final String _tmpPreviousValue;
            if (_cursor.isNull(_cursorIndexOfPreviousValue)) {
              _tmpPreviousValue = null;
            } else {
              _tmpPreviousValue = _cursor.getString(_cursorIndexOfPreviousValue);
            }
            final String _tmpNewValue;
            if (_cursor.isNull(_cursorIndexOfNewValue)) {
              _tmpNewValue = null;
            } else {
              _tmpNewValue = _cursor.getString(_cursorIndexOfNewValue);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new ActivityLogEntryEntity(_tmpId,_tmpLoanRecordId,_tmpPersonId,_tmpType,_tmpPreviousValue,_tmpNewValue,_tmpTimestamp);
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
  public Flow<List<ActivityLogWithNamesRow>> observeRecentWithNames(final int limit) {
    final String _sql = "\n"
            + "        SELECT activity_log.id, activity_log.loanRecordId, activity_log.personId, activity_log.type,\n"
            + "               activity_log.previousValue, activity_log.newValue, activity_log.timestamp,\n"
            + "               items.name AS itemName, people.name AS personName\n"
            + "        FROM activity_log\n"
            + "        LEFT JOIN loan_records ON loan_records.id = activity_log.loanRecordId\n"
            + "        LEFT JOIN items ON items.id = loan_records.itemId\n"
            + "        LEFT JOIN people ON people.id = activity_log.personId\n"
            + "        ORDER BY activity_log.timestamp DESC\n"
            + "        LIMIT ?\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"activity_log", "loan_records",
        "items", "people"}, new Callable<List<ActivityLogWithNamesRow>>() {
      @Override
      @NonNull
      public List<ActivityLogWithNamesRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfLoanRecordId = 1;
          final int _cursorIndexOfPersonId = 2;
          final int _cursorIndexOfType = 3;
          final int _cursorIndexOfPreviousValue = 4;
          final int _cursorIndexOfNewValue = 5;
          final int _cursorIndexOfTimestamp = 6;
          final int _cursorIndexOfItemName = 7;
          final int _cursorIndexOfPersonName = 8;
          final List<ActivityLogWithNamesRow> _result = new ArrayList<ActivityLogWithNamesRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActivityLogWithNamesRow _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpLoanRecordId;
            if (_cursor.isNull(_cursorIndexOfLoanRecordId)) {
              _tmpLoanRecordId = null;
            } else {
              _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            }
            final String _tmpPersonId;
            if (_cursor.isNull(_cursorIndexOfPersonId)) {
              _tmpPersonId = null;
            } else {
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            }
            final ActivityType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toActivityType(_tmp);
            final String _tmpPreviousValue;
            if (_cursor.isNull(_cursorIndexOfPreviousValue)) {
              _tmpPreviousValue = null;
            } else {
              _tmpPreviousValue = _cursor.getString(_cursorIndexOfPreviousValue);
            }
            final String _tmpNewValue;
            if (_cursor.isNull(_cursorIndexOfNewValue)) {
              _tmpNewValue = null;
            } else {
              _tmpNewValue = _cursor.getString(_cursorIndexOfNewValue);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpItemName;
            if (_cursor.isNull(_cursorIndexOfItemName)) {
              _tmpItemName = null;
            } else {
              _tmpItemName = _cursor.getString(_cursorIndexOfItemName);
            }
            final String _tmpPersonName;
            if (_cursor.isNull(_cursorIndexOfPersonName)) {
              _tmpPersonName = null;
            } else {
              _tmpPersonName = _cursor.getString(_cursorIndexOfPersonName);
            }
            _item = new ActivityLogWithNamesRow(_tmpId,_tmpLoanRecordId,_tmpPersonId,_tmpType,_tmpPreviousValue,_tmpNewValue,_tmpTimestamp,_tmpItemName,_tmpPersonName);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
