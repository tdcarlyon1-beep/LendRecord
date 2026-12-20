package com.carlyonapps.lendrecord.core.database.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.ArrayMap;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.EntityUpsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.carlyonapps.lendrecord.core.database.Converters;
import com.carlyonapps.lendrecord.core.database.entity.ItemCondition;
import com.carlyonapps.lendrecord.core.database.entity.ItemEntity;
import com.carlyonapps.lendrecord.core.database.entity.LoanDirection;
import com.carlyonapps.lendrecord.core.database.entity.LoanLifecycleState;
import com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity;
import com.carlyonapps.lendrecord.core.database.entity.PersonEntity;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.IllegalStateException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LoanRecordDao_Impl implements LoanRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LoanRecordEntity> __insertionAdapterOfLoanRecordEntity;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllForRestore;

  private final EntityUpsertionAdapter<LoanRecordEntity> __upsertionAdapterOfLoanRecordEntity;

  public LoanRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLoanRecordEntity = new EntityInsertionAdapter<LoanRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `loan_records` (`id`,`itemId`,`personId`,`direction`,`startDate`,`expectedReturnDate`,`expectedReturnTime`,`conditionAtHandover`,`handoverNotes`,`state`,`returnedDate`,`conditionOnReturn`,`allAccessoriesReturned`,`returnNotes`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LoanRecordEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getItemId());
        statement.bindString(3, entity.getPersonId());
        final String _tmp = __converters.fromLoanDirection(entity.getDirection());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getStartDate());
        if (entity.getExpectedReturnDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getExpectedReturnDate());
        }
        if (entity.getExpectedReturnTime() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getExpectedReturnTime());
        }
        final String _tmp_1 = __converters.fromItemCondition(entity.getConditionAtHandover());
        if (_tmp_1 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_1);
        }
        if (entity.getHandoverNotes() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getHandoverNotes());
        }
        final String _tmp_2 = __converters.fromLoanLifecycleState(entity.getState());
        statement.bindString(10, _tmp_2);
        if (entity.getReturnedDate() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getReturnedDate());
        }
        final String _tmp_3 = __converters.fromItemCondition(entity.getConditionOnReturn());
        if (_tmp_3 == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp_3);
        }
        final Integer _tmp_4 = entity.getAllAccessoriesReturned() == null ? null : (entity.getAllAccessoriesReturned() ? 1 : 0);
        if (_tmp_4 == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, _tmp_4);
        }
        if (entity.getReturnNotes() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getReturnNotes());
        }
        statement.bindLong(15, entity.getCreatedAt());
        statement.bindLong(16, entity.getUpdatedAt());
      }
    };
    this.__preparedStmtOfDeleteAllForRestore = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM loan_records";
        return _query;
      }
    };
    this.__upsertionAdapterOfLoanRecordEntity = new EntityUpsertionAdapter<LoanRecordEntity>(new EntityInsertionAdapter<LoanRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT INTO `loan_records` (`id`,`itemId`,`personId`,`direction`,`startDate`,`expectedReturnDate`,`expectedReturnTime`,`conditionAtHandover`,`handoverNotes`,`state`,`returnedDate`,`conditionOnReturn`,`allAccessoriesReturned`,`returnNotes`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LoanRecordEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getItemId());
        statement.bindString(3, entity.getPersonId());
        final String _tmp = __converters.fromLoanDirection(entity.getDirection());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getStartDate());
        if (entity.getExpectedReturnDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getExpectedReturnDate());
        }
        if (entity.getExpectedReturnTime() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getExpectedReturnTime());
        }
        final String _tmp_1 = __converters.fromItemCondition(entity.getConditionAtHandover());
        if (_tmp_1 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_1);
        }
        if (entity.getHandoverNotes() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getHandoverNotes());
        }
        final String _tmp_2 = __converters.fromLoanLifecycleState(entity.getState());
        statement.bindString(10, _tmp_2);
        if (entity.getReturnedDate() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getReturnedDate());
        }
        final String _tmp_3 = __converters.fromItemCondition(entity.getConditionOnReturn());
        if (_tmp_3 == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp_3);
        }
        final Integer _tmp_4 = entity.getAllAccessoriesReturned() == null ? null : (entity.getAllAccessoriesReturned() ? 1 : 0);
        if (_tmp_4 == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, _tmp_4);
        }
        if (entity.getReturnNotes() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getReturnNotes());
        }
        statement.bindLong(15, entity.getCreatedAt());
        statement.bindLong(16, entity.getUpdatedAt());
      }
    }, new EntityDeletionOrUpdateAdapter<LoanRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE `loan_records` SET `id` = ?,`itemId` = ?,`personId` = ?,`direction` = ?,`startDate` = ?,`expectedReturnDate` = ?,`expectedReturnTime` = ?,`conditionAtHandover` = ?,`handoverNotes` = ?,`state` = ?,`returnedDate` = ?,`conditionOnReturn` = ?,`allAccessoriesReturned` = ?,`returnNotes` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LoanRecordEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getItemId());
        statement.bindString(3, entity.getPersonId());
        final String _tmp = __converters.fromLoanDirection(entity.getDirection());
        statement.bindString(4, _tmp);
        statement.bindLong(5, entity.getStartDate());
        if (entity.getExpectedReturnDate() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getExpectedReturnDate());
        }
        if (entity.getExpectedReturnTime() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getExpectedReturnTime());
        }
        final String _tmp_1 = __converters.fromItemCondition(entity.getConditionAtHandover());
        if (_tmp_1 == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, _tmp_1);
        }
        if (entity.getHandoverNotes() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getHandoverNotes());
        }
        final String _tmp_2 = __converters.fromLoanLifecycleState(entity.getState());
        statement.bindString(10, _tmp_2);
        if (entity.getReturnedDate() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getReturnedDate());
        }
        final String _tmp_3 = __converters.fromItemCondition(entity.getConditionOnReturn());
        if (_tmp_3 == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, _tmp_3);
        }
        final Integer _tmp_4 = entity.getAllAccessoriesReturned() == null ? null : (entity.getAllAccessoriesReturned() ? 1 : 0);
        if (_tmp_4 == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, _tmp_4);
        }
        if (entity.getReturnNotes() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getReturnNotes());
        }
        statement.bindLong(15, entity.getCreatedAt());
        statement.bindLong(16, entity.getUpdatedAt());
        statement.bindString(17, entity.getId());
      }
    });
  }

  @Override
  public Object insertAllForRestore(final List<LoanRecordEntity> records,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLoanRecordEntity.insert(records);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllForRestore(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllForRestore.acquire();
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
          __preparedStmtOfDeleteAllForRestore.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object upsert(final LoanRecordEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __upsertionAdapterOfLoanRecordEntity.upsert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LoanRecordWithDetails>> observeByDirectionAndState(final LoanDirection direction,
      final LoanLifecycleState state) {
    final String _sql = "SELECT * FROM loan_records WHERE direction = ? AND state = ? ORDER BY expectedReturnDate IS NULL, expectedReturnDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    final String _tmp = __converters.fromLoanDirection(direction);
    _statement.bindString(_argIndex, _tmp);
    _argIndex = 2;
    final String _tmp_1 = __converters.fromLoanLifecycleState(state);
    _statement.bindString(_argIndex, _tmp_1);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"items", "people",
        "loan_records"}, new Callable<List<LoanRecordWithDetails>>() {
      @Override
      @NonNull
      public List<LoanRecordWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final List<LoanRecordWithDetails> _result = new ArrayList<LoanRecordWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final LoanRecordWithDetails _item;
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp_2;
              _tmp_2 = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp_2);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_3;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_3 = null;
              } else {
                _tmp_3 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_4 = __converters.toItemCondition(_tmp_3);
              if (_tmp_4 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_4;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_5;
              _tmp_5 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_5);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_6;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_6 = null;
              } else {
                _tmp_6 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_6);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_7;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_7 = null;
              } else {
                _tmp_7 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_7 == null ? null : _tmp_7 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _item = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<LoanRecordWithDetails> observeById(final String id) {
    final String _sql = "SELECT * FROM loan_records WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"items", "people",
        "loan_records"}, new Callable<LoanRecordWithDetails>() {
      @Override
      @Nullable
      public LoanRecordWithDetails call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final LoanRecordWithDetails _result;
            if (_cursor.moveToFirst()) {
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_1;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
              if (_tmp_2 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_2;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_3);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_4;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_4 = null;
              } else {
                _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_5;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _result = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<LoanRecordWithDetails>> observeByPersonId(final String personId) {
    final String _sql = "SELECT * FROM loan_records WHERE personId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, personId);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"items", "people",
        "loan_records"}, new Callable<List<LoanRecordWithDetails>>() {
      @Override
      @NonNull
      public List<LoanRecordWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final List<LoanRecordWithDetails> _result = new ArrayList<LoanRecordWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final LoanRecordWithDetails _item;
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_1;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
              if (_tmp_2 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_2;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_3);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_4;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_4 = null;
              } else {
                _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_5;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _item = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<LoanRecordWithDetails>> observeDueSoon(final long nowMillis,
      final long windowEndMillis) {
    final String _sql = "SELECT * FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate BETWEEN ? AND ? ORDER BY expectedReturnDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, nowMillis);
    _argIndex = 2;
    _statement.bindLong(_argIndex, windowEndMillis);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"items", "people",
        "loan_records"}, new Callable<List<LoanRecordWithDetails>>() {
      @Override
      @NonNull
      public List<LoanRecordWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final List<LoanRecordWithDetails> _result = new ArrayList<LoanRecordWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final LoanRecordWithDetails _item;
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_1;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
              if (_tmp_2 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_2;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_3);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_4;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_4 = null;
              } else {
                _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_5;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _item = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<LoanRecordWithDetails>> observeOverdue(final long nowMillis) {
    final String _sql = "SELECT * FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate < ? ORDER BY expectedReturnDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, nowMillis);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"items", "people",
        "loan_records"}, new Callable<List<LoanRecordWithDetails>>() {
      @Override
      @NonNull
      public List<LoanRecordWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final List<LoanRecordWithDetails> _result = new ArrayList<LoanRecordWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final LoanRecordWithDetails _item;
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_1;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
              if (_tmp_2 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_2;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_3);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_4;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_4 = null;
              } else {
                _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_5;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _item = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> observeActiveCount(final LoanDirection direction) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE direction = ? AND state = 'ACTIVE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromLoanDirection(direction);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"loan_records"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(0);
            _result = _tmp_1;
          } else {
            _result = 0;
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
  public Flow<Integer> observeOverdueCount(final long nowMillis) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate < ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, nowMillis);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"loan_records"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Flow<Integer> observeDueSoonCount(final long nowMillis, final long windowEndMillis) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE' AND expectedReturnDate IS NOT NULL AND expectedReturnDate BETWEEN ? AND ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, nowMillis);
    _argIndex = 2;
    _statement.bindLong(_argIndex, windowEndMillis);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"loan_records"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object countActiveRecords(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE state = 'ACTIVE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object countAllTime(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM loan_records";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object countAllTimeByDirection(final LoanDirection direction,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE direction = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromLoanDirection(direction);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(0);
            _result = _tmp_1;
          } else {
            _result = 0;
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
  public Object countReturnedOnTime(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE state = 'RETURNED' AND (expectedReturnDate IS NULL OR returnedDate <= expectedReturnDate)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object countReturnedLate(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM loan_records WHERE state = 'RETURNED' AND expectedReturnDate IS NOT NULL AND returnedDate > expectedReturnDate";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object sumEstimatedValueOfActiveLentItems(final Continuation<? super Double> $completion) {
    final String _sql = "SELECT SUM(i.estimatedValue) FROM loan_records lr JOIN items i ON lr.itemId = i.id WHERE lr.direction = 'LENT' AND lr.state = 'ACTIVE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @Nullable
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final Double _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getDouble(0);
            }
            _result = _tmp;
          } else {
            _result = null;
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
  public Object topPeopleByLoanCount(final int limit,
      final Continuation<? super List<PersonLoanCountRow>> $completion) {
    final String _sql = "SELECT p.name AS personName, COUNT(*) AS loanCount FROM loan_records lr JOIN people p ON lr.personId = p.id GROUP BY lr.personId ORDER BY loanCount DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PersonLoanCountRow>>() {
      @Override
      @NonNull
      public List<PersonLoanCountRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPersonName = 0;
          final int _cursorIndexOfLoanCount = 1;
          final List<PersonLoanCountRow> _result = new ArrayList<PersonLoanCountRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonLoanCountRow _item;
            final String _tmpPersonName;
            _tmpPersonName = _cursor.getString(_cursorIndexOfPersonName);
            final int _tmpLoanCount;
            _tmpLoanCount = _cursor.getInt(_cursorIndexOfLoanCount);
            _item = new PersonLoanCountRow(_tmpPersonName,_tmpLoanCount);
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
  public Object getAllWithDetailsForExport(
      final Continuation<? super List<LoanRecordWithDetails>> $completion) {
    final String _sql = "SELECT * FROM loan_records ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<LoanRecordWithDetails>>() {
      @Override
      @NonNull
      public List<LoanRecordWithDetails> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
            final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
            final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
            final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
            final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
            final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
            final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
            final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
            final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
            final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
            final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
            final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
            final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final ArrayMap<String, ItemEntity> _collectionItem = new ArrayMap<String, ItemEntity>();
            final ArrayMap<String, PersonEntity> _collectionPerson = new ArrayMap<String, PersonEntity>();
            while (_cursor.moveToNext()) {
              final String _tmpKey;
              _tmpKey = _cursor.getString(_cursorIndexOfItemId);
              _collectionItem.put(_tmpKey, null);
              final String _tmpKey_1;
              _tmpKey_1 = _cursor.getString(_cursorIndexOfPersonId);
              _collectionPerson.put(_tmpKey_1, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(_collectionItem);
            __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(_collectionPerson);
            final List<LoanRecordWithDetails> _result = new ArrayList<LoanRecordWithDetails>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final LoanRecordWithDetails _item;
              final LoanRecordEntity _tmpRecord;
              final String _tmpId;
              _tmpId = _cursor.getString(_cursorIndexOfId);
              final String _tmpItemId;
              _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
              final String _tmpPersonId;
              _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
              final LoanDirection _tmpDirection;
              final String _tmp;
              _tmp = _cursor.getString(_cursorIndexOfDirection);
              _tmpDirection = __converters.toLoanDirection(_tmp);
              final long _tmpStartDate;
              _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
              final Long _tmpExpectedReturnDate;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
                _tmpExpectedReturnDate = null;
              } else {
                _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
              }
              final String _tmpExpectedReturnTime;
              if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
                _tmpExpectedReturnTime = null;
              } else {
                _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
              }
              final ItemCondition _tmpConditionAtHandover;
              final String _tmp_1;
              if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
                _tmp_1 = null;
              } else {
                _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
              }
              final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
              if (_tmp_2 == null) {
                throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
              } else {
                _tmpConditionAtHandover = _tmp_2;
              }
              final String _tmpHandoverNotes;
              if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
                _tmpHandoverNotes = null;
              } else {
                _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
              }
              final LoanLifecycleState _tmpState;
              final String _tmp_3;
              _tmp_3 = _cursor.getString(_cursorIndexOfState);
              _tmpState = __converters.toLoanLifecycleState(_tmp_3);
              final Long _tmpReturnedDate;
              if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
                _tmpReturnedDate = null;
              } else {
                _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
              }
              final ItemCondition _tmpConditionOnReturn;
              final String _tmp_4;
              if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
                _tmp_4 = null;
              } else {
                _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
              }
              _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
              final Boolean _tmpAllAccessoriesReturned;
              final Integer _tmp_5;
              if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
                _tmp_5 = null;
              } else {
                _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
              }
              _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
              final String _tmpReturnNotes;
              if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
                _tmpReturnNotes = null;
              } else {
                _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
              }
              final long _tmpCreatedAt;
              _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
              final long _tmpUpdatedAt;
              _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
              _tmpRecord = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
              final ItemEntity _tmpItem;
              final String _tmpKey_2;
              _tmpKey_2 = _cursor.getString(_cursorIndexOfItemId);
              _tmpItem = _collectionItem.get(_tmpKey_2);
              final PersonEntity _tmpPerson;
              final String _tmpKey_3;
              _tmpKey_3 = _cursor.getString(_cursorIndexOfPersonId);
              _tmpPerson = _collectionPerson.get(_tmpKey_3);
              _item = new LoanRecordWithDetails(_tmpRecord,_tmpItem,_tmpPerson);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object accessoryNamesByLoanForExport(
      final Continuation<? super List<AccessoryNamesRow>> $completion) {
    final String _sql = "SELECT loanRecordId, GROUP_CONCAT(name, '; ') AS names FROM accessories GROUP BY loanRecordId";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AccessoryNamesRow>>() {
      @Override
      @NonNull
      public List<AccessoryNamesRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfLoanRecordId = 0;
          final int _cursorIndexOfNames = 1;
          final List<AccessoryNamesRow> _result = new ArrayList<AccessoryNamesRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AccessoryNamesRow _item;
            final String _tmpLoanRecordId;
            _tmpLoanRecordId = _cursor.getString(_cursorIndexOfLoanRecordId);
            final String _tmpNames;
            _tmpNames = _cursor.getString(_cursorIndexOfNames);
            _item = new AccessoryNamesRow(_tmpLoanRecordId,_tmpNames);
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
  public Object getAllForBackup(final Continuation<? super List<LoanRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM loan_records";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LoanRecordEntity>>() {
      @Override
      @NonNull
      public List<LoanRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfItemId = CursorUtil.getColumnIndexOrThrow(_cursor, "itemId");
          final int _cursorIndexOfPersonId = CursorUtil.getColumnIndexOrThrow(_cursor, "personId");
          final int _cursorIndexOfDirection = CursorUtil.getColumnIndexOrThrow(_cursor, "direction");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfExpectedReturnDate = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnDate");
          final int _cursorIndexOfExpectedReturnTime = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedReturnTime");
          final int _cursorIndexOfConditionAtHandover = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionAtHandover");
          final int _cursorIndexOfHandoverNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "handoverNotes");
          final int _cursorIndexOfState = CursorUtil.getColumnIndexOrThrow(_cursor, "state");
          final int _cursorIndexOfReturnedDate = CursorUtil.getColumnIndexOrThrow(_cursor, "returnedDate");
          final int _cursorIndexOfConditionOnReturn = CursorUtil.getColumnIndexOrThrow(_cursor, "conditionOnReturn");
          final int _cursorIndexOfAllAccessoriesReturned = CursorUtil.getColumnIndexOrThrow(_cursor, "allAccessoriesReturned");
          final int _cursorIndexOfReturnNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "returnNotes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<LoanRecordEntity> _result = new ArrayList<LoanRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LoanRecordEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpItemId;
            _tmpItemId = _cursor.getString(_cursorIndexOfItemId);
            final String _tmpPersonId;
            _tmpPersonId = _cursor.getString(_cursorIndexOfPersonId);
            final LoanDirection _tmpDirection;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfDirection);
            _tmpDirection = __converters.toLoanDirection(_tmp);
            final long _tmpStartDate;
            _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
            final Long _tmpExpectedReturnDate;
            if (_cursor.isNull(_cursorIndexOfExpectedReturnDate)) {
              _tmpExpectedReturnDate = null;
            } else {
              _tmpExpectedReturnDate = _cursor.getLong(_cursorIndexOfExpectedReturnDate);
            }
            final String _tmpExpectedReturnTime;
            if (_cursor.isNull(_cursorIndexOfExpectedReturnTime)) {
              _tmpExpectedReturnTime = null;
            } else {
              _tmpExpectedReturnTime = _cursor.getString(_cursorIndexOfExpectedReturnTime);
            }
            final ItemCondition _tmpConditionAtHandover;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfConditionAtHandover)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfConditionAtHandover);
            }
            final ItemCondition _tmp_2 = __converters.toItemCondition(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'com.carlyonapps.lendrecord.core.database.entity.ItemCondition', but it was NULL.");
            } else {
              _tmpConditionAtHandover = _tmp_2;
            }
            final String _tmpHandoverNotes;
            if (_cursor.isNull(_cursorIndexOfHandoverNotes)) {
              _tmpHandoverNotes = null;
            } else {
              _tmpHandoverNotes = _cursor.getString(_cursorIndexOfHandoverNotes);
            }
            final LoanLifecycleState _tmpState;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfState);
            _tmpState = __converters.toLoanLifecycleState(_tmp_3);
            final Long _tmpReturnedDate;
            if (_cursor.isNull(_cursorIndexOfReturnedDate)) {
              _tmpReturnedDate = null;
            } else {
              _tmpReturnedDate = _cursor.getLong(_cursorIndexOfReturnedDate);
            }
            final ItemCondition _tmpConditionOnReturn;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfConditionOnReturn)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfConditionOnReturn);
            }
            _tmpConditionOnReturn = __converters.toItemCondition(_tmp_4);
            final Boolean _tmpAllAccessoriesReturned;
            final Integer _tmp_5;
            if (_cursor.isNull(_cursorIndexOfAllAccessoriesReturned)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getInt(_cursorIndexOfAllAccessoriesReturned);
            }
            _tmpAllAccessoriesReturned = _tmp_5 == null ? null : _tmp_5 != 0;
            final String _tmpReturnNotes;
            if (_cursor.isNull(_cursorIndexOfReturnNotes)) {
              _tmpReturnNotes = null;
            } else {
              _tmpReturnNotes = _cursor.getString(_cursorIndexOfReturnNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new LoanRecordEntity(_tmpId,_tmpItemId,_tmpPersonId,_tmpDirection,_tmpStartDate,_tmpExpectedReturnDate,_tmpExpectedReturnTime,_tmpConditionAtHandover,_tmpHandoverNotes,_tmpState,_tmpReturnedDate,_tmpConditionOnReturn,_tmpAllAccessoriesReturned,_tmpReturnNotes,_tmpCreatedAt,_tmpUpdatedAt);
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

  private void __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(
      @NonNull final ArrayMap<String, ItemEntity> _map) {
    final Set<String> __mapKeySet = _map.keySet();
    if (__mapKeySet.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchArrayMap(_map, false, (map) -> {
        __fetchRelationshipitemsAscomCarlyonappsLendrecordCoreDatabaseEntityItemEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`name`,`categoryId`,`description`,`brand`,`model`,`serialNumber`,`estimatedValue`,`notes`,`createdAt` FROM `items` WHERE `id` IN (");
    final int _inputSize = __mapKeySet.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : __mapKeySet) {
      _stmt.bindString(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfCategoryId = 2;
      final int _cursorIndexOfDescription = 3;
      final int _cursorIndexOfBrand = 4;
      final int _cursorIndexOfModel = 5;
      final int _cursorIndexOfSerialNumber = 6;
      final int _cursorIndexOfEstimatedValue = 7;
      final int _cursorIndexOfNotes = 8;
      final int _cursorIndexOfCreatedAt = 9;
      while (_cursor.moveToNext()) {
        final String _tmpKey;
        _tmpKey = _cursor.getString(_itemKeyIndex);
        if (_map.containsKey(_tmpKey)) {
          final ItemEntity _item_1;
          final String _tmpId;
          _tmpId = _cursor.getString(_cursorIndexOfId);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final String _tmpCategoryId;
          if (_cursor.isNull(_cursorIndexOfCategoryId)) {
            _tmpCategoryId = null;
          } else {
            _tmpCategoryId = _cursor.getString(_cursorIndexOfCategoryId);
          }
          final String _tmpDescription;
          if (_cursor.isNull(_cursorIndexOfDescription)) {
            _tmpDescription = null;
          } else {
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
          }
          final String _tmpBrand;
          if (_cursor.isNull(_cursorIndexOfBrand)) {
            _tmpBrand = null;
          } else {
            _tmpBrand = _cursor.getString(_cursorIndexOfBrand);
          }
          final String _tmpModel;
          if (_cursor.isNull(_cursorIndexOfModel)) {
            _tmpModel = null;
          } else {
            _tmpModel = _cursor.getString(_cursorIndexOfModel);
          }
          final String _tmpSerialNumber;
          if (_cursor.isNull(_cursorIndexOfSerialNumber)) {
            _tmpSerialNumber = null;
          } else {
            _tmpSerialNumber = _cursor.getString(_cursorIndexOfSerialNumber);
          }
          final Double _tmpEstimatedValue;
          if (_cursor.isNull(_cursorIndexOfEstimatedValue)) {
            _tmpEstimatedValue = null;
          } else {
            _tmpEstimatedValue = _cursor.getDouble(_cursorIndexOfEstimatedValue);
          }
          final String _tmpNotes;
          if (_cursor.isNull(_cursorIndexOfNotes)) {
            _tmpNotes = null;
          } else {
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
          }
          final long _tmpCreatedAt;
          _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
          _item_1 = new ItemEntity(_tmpId,_tmpName,_tmpCategoryId,_tmpDescription,_tmpBrand,_tmpModel,_tmpSerialNumber,_tmpEstimatedValue,_tmpNotes,_tmpCreatedAt);
          _map.put(_tmpKey, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }

  private void __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(
      @NonNull final ArrayMap<String, PersonEntity> _map) {
    final Set<String> __mapKeySet = _map.keySet();
    if (__mapKeySet.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchArrayMap(_map, false, (map) -> {
        __fetchRelationshippeopleAscomCarlyonappsLendrecordCoreDatabaseEntityPersonEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`name`,`phone`,`email`,`address`,`photoPath`,`notes`,`isFavourite`,`isArchived`,`createdAt` FROM `people` WHERE `id` IN (");
    final int _inputSize = __mapKeySet.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (String _item : __mapKeySet) {
      _stmt.bindString(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "id");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfName = 1;
      final int _cursorIndexOfPhone = 2;
      final int _cursorIndexOfEmail = 3;
      final int _cursorIndexOfAddress = 4;
      final int _cursorIndexOfPhotoPath = 5;
      final int _cursorIndexOfNotes = 6;
      final int _cursorIndexOfIsFavourite = 7;
      final int _cursorIndexOfIsArchived = 8;
      final int _cursorIndexOfCreatedAt = 9;
      while (_cursor.moveToNext()) {
        final String _tmpKey;
        _tmpKey = _cursor.getString(_itemKeyIndex);
        if (_map.containsKey(_tmpKey)) {
          final PersonEntity _item_1;
          final String _tmpId;
          _tmpId = _cursor.getString(_cursorIndexOfId);
          final String _tmpName;
          _tmpName = _cursor.getString(_cursorIndexOfName);
          final String _tmpPhone;
          if (_cursor.isNull(_cursorIndexOfPhone)) {
            _tmpPhone = null;
          } else {
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
          }
          final String _tmpEmail;
          if (_cursor.isNull(_cursorIndexOfEmail)) {
            _tmpEmail = null;
          } else {
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
          }
          final String _tmpAddress;
          if (_cursor.isNull(_cursorIndexOfAddress)) {
            _tmpAddress = null;
          } else {
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
          }
          final String _tmpPhotoPath;
          if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
            _tmpPhotoPath = null;
          } else {
            _tmpPhotoPath = _cursor.getString(_cursorIndexOfPhotoPath);
          }
          final String _tmpNotes;
          if (_cursor.isNull(_cursorIndexOfNotes)) {
            _tmpNotes = null;
          } else {
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
          }
          final boolean _tmpIsFavourite;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfIsFavourite);
          _tmpIsFavourite = _tmp != 0;
          final boolean _tmpIsArchived;
          final int _tmp_1;
          _tmp_1 = _cursor.getInt(_cursorIndexOfIsArchived);
          _tmpIsArchived = _tmp_1 != 0;
          final long _tmpCreatedAt;
          _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
          _item_1 = new PersonEntity(_tmpId,_tmpName,_tmpPhone,_tmpEmail,_tmpAddress,_tmpPhotoPath,_tmpNotes,_tmpIsFavourite,_tmpIsArchived,_tmpCreatedAt);
          _map.put(_tmpKey, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
