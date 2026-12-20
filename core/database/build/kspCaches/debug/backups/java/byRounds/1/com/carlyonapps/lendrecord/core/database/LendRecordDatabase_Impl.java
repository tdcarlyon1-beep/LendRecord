package com.carlyonapps.lendrecord.core.database;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.carlyonapps.lendrecord.core.database.dao.AccessoryDao;
import com.carlyonapps.lendrecord.core.database.dao.AccessoryDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.ActivityLogDao;
import com.carlyonapps.lendrecord.core.database.dao.ActivityLogDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.CategoryDao;
import com.carlyonapps.lendrecord.core.database.dao.CategoryDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.ItemDao;
import com.carlyonapps.lendrecord.core.database.dao.ItemDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.LoanRecordDao;
import com.carlyonapps.lendrecord.core.database.dao.LoanRecordDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.PersonDao;
import com.carlyonapps.lendrecord.core.database.dao.PersonDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.PhotoDao;
import com.carlyonapps.lendrecord.core.database.dao.PhotoDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.PurchaseEntitlementDao;
import com.carlyonapps.lendrecord.core.database.dao.PurchaseEntitlementDao_Impl;
import com.carlyonapps.lendrecord.core.database.dao.ReminderDao;
import com.carlyonapps.lendrecord.core.database.dao.ReminderDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LendRecordDatabase_Impl extends LendRecordDatabase {
  private volatile PersonDao _personDao;

  private volatile ItemDao _itemDao;

  private volatile LoanRecordDao _loanRecordDao;

  private volatile AccessoryDao _accessoryDao;

  private volatile PhotoDao _photoDao;

  private volatile ReminderDao _reminderDao;

  private volatile ActivityLogDao _activityLogDao;

  private volatile CategoryDao _categoryDao;

  private volatile PurchaseEntitlementDao _purchaseEntitlementDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `people` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `phone` TEXT, `email` TEXT, `address` TEXT, `photoPath` TEXT, `notes` TEXT, `isFavourite` INTEGER NOT NULL, `isArchived` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `items` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `categoryId` TEXT, `description` TEXT, `brand` TEXT, `model` TEXT, `serialNumber` TEXT, `estimatedValue` REAL, `notes` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_items_categoryId` ON `items` (`categoryId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `loan_records` (`id` TEXT NOT NULL, `itemId` TEXT NOT NULL, `personId` TEXT NOT NULL, `direction` TEXT NOT NULL, `startDate` INTEGER NOT NULL, `expectedReturnDate` INTEGER, `expectedReturnTime` TEXT, `conditionAtHandover` TEXT NOT NULL, `handoverNotes` TEXT, `state` TEXT NOT NULL, `returnedDate` INTEGER, `conditionOnReturn` TEXT, `allAccessoriesReturned` INTEGER, `returnNotes` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`itemId`) REFERENCES `items`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`personId`) REFERENCES `people`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_loan_records_itemId` ON `loan_records` (`itemId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_loan_records_personId` ON `loan_records` (`personId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_loan_records_state` ON `loan_records` (`state`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_loan_records_expectedReturnDate` ON `loan_records` (`expectedReturnDate`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `accessories` (`id` TEXT NOT NULL, `loanRecordId` TEXT NOT NULL, `name` TEXT NOT NULL, `isReturned` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`loanRecordId`) REFERENCES `loan_records`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_accessories_loanRecordId` ON `accessories` (`loanRecordId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `photos` (`id` TEXT NOT NULL, `loanRecordId` TEXT, `personId` TEXT, `purpose` TEXT NOT NULL, `filePath` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`loanRecordId`) REFERENCES `loan_records`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_photos_loanRecordId` ON `photos` (`loanRecordId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` TEXT NOT NULL, `loanRecordId` TEXT NOT NULL, `triggerAtMillis` INTEGER NOT NULL, `workRequestId` TEXT, `isCancelled` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`loanRecordId`) REFERENCES `loan_records`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_loanRecordId` ON `reminders` (`loanRecordId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `activity_log` (`id` TEXT NOT NULL, `loanRecordId` TEXT, `personId` TEXT, `type` TEXT NOT NULL, `previousValue` TEXT, `newValue` TEXT, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `isUserDefined` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `purchase_entitlements` (`product` TEXT NOT NULL, `isOwned` INTEGER NOT NULL, `purchaseToken` TEXT, `lastVerifiedAt` INTEGER NOT NULL, PRIMARY KEY(`product`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '94f240bb5d81c5eb1bb167277b285c67')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `people`");
        db.execSQL("DROP TABLE IF EXISTS `items`");
        db.execSQL("DROP TABLE IF EXISTS `loan_records`");
        db.execSQL("DROP TABLE IF EXISTS `accessories`");
        db.execSQL("DROP TABLE IF EXISTS `photos`");
        db.execSQL("DROP TABLE IF EXISTS `reminders`");
        db.execSQL("DROP TABLE IF EXISTS `activity_log`");
        db.execSQL("DROP TABLE IF EXISTS `categories`");
        db.execSQL("DROP TABLE IF EXISTS `purchase_entitlements`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsPeople = new HashMap<String, TableInfo.Column>(10);
        _columnsPeople.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("phone", new TableInfo.Column("phone", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("email", new TableInfo.Column("email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("address", new TableInfo.Column("address", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("photoPath", new TableInfo.Column("photoPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("isFavourite", new TableInfo.Column("isFavourite", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("isArchived", new TableInfo.Column("isArchived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPeople.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPeople = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPeople = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPeople = new TableInfo("people", _columnsPeople, _foreignKeysPeople, _indicesPeople);
        final TableInfo _existingPeople = TableInfo.read(db, "people");
        if (!_infoPeople.equals(_existingPeople)) {
          return new RoomOpenHelper.ValidationResult(false, "people(com.carlyonapps.lendrecord.core.database.entity.PersonEntity).\n"
                  + " Expected:\n" + _infoPeople + "\n"
                  + " Found:\n" + _existingPeople);
        }
        final HashMap<String, TableInfo.Column> _columnsItems = new HashMap<String, TableInfo.Column>(10);
        _columnsItems.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("categoryId", new TableInfo.Column("categoryId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("brand", new TableInfo.Column("brand", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("model", new TableInfo.Column("model", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("serialNumber", new TableInfo.Column("serialNumber", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("estimatedValue", new TableInfo.Column("estimatedValue", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsItems.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysItems = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysItems.add(new TableInfo.ForeignKey("categories", "SET NULL", "NO ACTION", Arrays.asList("categoryId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesItems = new HashSet<TableInfo.Index>(1);
        _indicesItems.add(new TableInfo.Index("index_items_categoryId", false, Arrays.asList("categoryId"), Arrays.asList("ASC")));
        final TableInfo _infoItems = new TableInfo("items", _columnsItems, _foreignKeysItems, _indicesItems);
        final TableInfo _existingItems = TableInfo.read(db, "items");
        if (!_infoItems.equals(_existingItems)) {
          return new RoomOpenHelper.ValidationResult(false, "items(com.carlyonapps.lendrecord.core.database.entity.ItemEntity).\n"
                  + " Expected:\n" + _infoItems + "\n"
                  + " Found:\n" + _existingItems);
        }
        final HashMap<String, TableInfo.Column> _columnsLoanRecords = new HashMap<String, TableInfo.Column>(16);
        _columnsLoanRecords.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("itemId", new TableInfo.Column("itemId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("personId", new TableInfo.Column("personId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("direction", new TableInfo.Column("direction", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("startDate", new TableInfo.Column("startDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("expectedReturnDate", new TableInfo.Column("expectedReturnDate", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("expectedReturnTime", new TableInfo.Column("expectedReturnTime", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("conditionAtHandover", new TableInfo.Column("conditionAtHandover", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("handoverNotes", new TableInfo.Column("handoverNotes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("state", new TableInfo.Column("state", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("returnedDate", new TableInfo.Column("returnedDate", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("conditionOnReturn", new TableInfo.Column("conditionOnReturn", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("allAccessoriesReturned", new TableInfo.Column("allAccessoriesReturned", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("returnNotes", new TableInfo.Column("returnNotes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsLoanRecords.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysLoanRecords = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysLoanRecords.add(new TableInfo.ForeignKey("items", "CASCADE", "NO ACTION", Arrays.asList("itemId"), Arrays.asList("id")));
        _foreignKeysLoanRecords.add(new TableInfo.ForeignKey("people", "RESTRICT", "NO ACTION", Arrays.asList("personId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesLoanRecords = new HashSet<TableInfo.Index>(4);
        _indicesLoanRecords.add(new TableInfo.Index("index_loan_records_itemId", false, Arrays.asList("itemId"), Arrays.asList("ASC")));
        _indicesLoanRecords.add(new TableInfo.Index("index_loan_records_personId", false, Arrays.asList("personId"), Arrays.asList("ASC")));
        _indicesLoanRecords.add(new TableInfo.Index("index_loan_records_state", false, Arrays.asList("state"), Arrays.asList("ASC")));
        _indicesLoanRecords.add(new TableInfo.Index("index_loan_records_expectedReturnDate", false, Arrays.asList("expectedReturnDate"), Arrays.asList("ASC")));
        final TableInfo _infoLoanRecords = new TableInfo("loan_records", _columnsLoanRecords, _foreignKeysLoanRecords, _indicesLoanRecords);
        final TableInfo _existingLoanRecords = TableInfo.read(db, "loan_records");
        if (!_infoLoanRecords.equals(_existingLoanRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "loan_records(com.carlyonapps.lendrecord.core.database.entity.LoanRecordEntity).\n"
                  + " Expected:\n" + _infoLoanRecords + "\n"
                  + " Found:\n" + _existingLoanRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsAccessories = new HashMap<String, TableInfo.Column>(4);
        _columnsAccessories.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccessories.put("loanRecordId", new TableInfo.Column("loanRecordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccessories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAccessories.put("isReturned", new TableInfo.Column("isReturned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAccessories = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysAccessories.add(new TableInfo.ForeignKey("loan_records", "CASCADE", "NO ACTION", Arrays.asList("loanRecordId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesAccessories = new HashSet<TableInfo.Index>(1);
        _indicesAccessories.add(new TableInfo.Index("index_accessories_loanRecordId", false, Arrays.asList("loanRecordId"), Arrays.asList("ASC")));
        final TableInfo _infoAccessories = new TableInfo("accessories", _columnsAccessories, _foreignKeysAccessories, _indicesAccessories);
        final TableInfo _existingAccessories = TableInfo.read(db, "accessories");
        if (!_infoAccessories.equals(_existingAccessories)) {
          return new RoomOpenHelper.ValidationResult(false, "accessories(com.carlyonapps.lendrecord.core.database.entity.AccessoryEntity).\n"
                  + " Expected:\n" + _infoAccessories + "\n"
                  + " Found:\n" + _existingAccessories);
        }
        final HashMap<String, TableInfo.Column> _columnsPhotos = new HashMap<String, TableInfo.Column>(6);
        _columnsPhotos.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPhotos.put("loanRecordId", new TableInfo.Column("loanRecordId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPhotos.put("personId", new TableInfo.Column("personId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPhotos.put("purpose", new TableInfo.Column("purpose", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPhotos.put("filePath", new TableInfo.Column("filePath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPhotos.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPhotos = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysPhotos.add(new TableInfo.ForeignKey("loan_records", "CASCADE", "NO ACTION", Arrays.asList("loanRecordId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesPhotos = new HashSet<TableInfo.Index>(1);
        _indicesPhotos.add(new TableInfo.Index("index_photos_loanRecordId", false, Arrays.asList("loanRecordId"), Arrays.asList("ASC")));
        final TableInfo _infoPhotos = new TableInfo("photos", _columnsPhotos, _foreignKeysPhotos, _indicesPhotos);
        final TableInfo _existingPhotos = TableInfo.read(db, "photos");
        if (!_infoPhotos.equals(_existingPhotos)) {
          return new RoomOpenHelper.ValidationResult(false, "photos(com.carlyonapps.lendrecord.core.database.entity.PhotoEntity).\n"
                  + " Expected:\n" + _infoPhotos + "\n"
                  + " Found:\n" + _existingPhotos);
        }
        final HashMap<String, TableInfo.Column> _columnsReminders = new HashMap<String, TableInfo.Column>(5);
        _columnsReminders.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("loanRecordId", new TableInfo.Column("loanRecordId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("triggerAtMillis", new TableInfo.Column("triggerAtMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("workRequestId", new TableInfo.Column("workRequestId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("isCancelled", new TableInfo.Column("isCancelled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReminders = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysReminders.add(new TableInfo.ForeignKey("loan_records", "CASCADE", "NO ACTION", Arrays.asList("loanRecordId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesReminders = new HashSet<TableInfo.Index>(1);
        _indicesReminders.add(new TableInfo.Index("index_reminders_loanRecordId", false, Arrays.asList("loanRecordId"), Arrays.asList("ASC")));
        final TableInfo _infoReminders = new TableInfo("reminders", _columnsReminders, _foreignKeysReminders, _indicesReminders);
        final TableInfo _existingReminders = TableInfo.read(db, "reminders");
        if (!_infoReminders.equals(_existingReminders)) {
          return new RoomOpenHelper.ValidationResult(false, "reminders(com.carlyonapps.lendrecord.core.database.entity.ReminderEntity).\n"
                  + " Expected:\n" + _infoReminders + "\n"
                  + " Found:\n" + _existingReminders);
        }
        final HashMap<String, TableInfo.Column> _columnsActivityLog = new HashMap<String, TableInfo.Column>(7);
        _columnsActivityLog.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("loanRecordId", new TableInfo.Column("loanRecordId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("personId", new TableInfo.Column("personId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("previousValue", new TableInfo.Column("previousValue", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("newValue", new TableInfo.Column("newValue", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActivityLog.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysActivityLog = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesActivityLog = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoActivityLog = new TableInfo("activity_log", _columnsActivityLog, _foreignKeysActivityLog, _indicesActivityLog);
        final TableInfo _existingActivityLog = TableInfo.read(db, "activity_log");
        if (!_infoActivityLog.equals(_existingActivityLog)) {
          return new RoomOpenHelper.ValidationResult(false, "activity_log(com.carlyonapps.lendrecord.core.database.entity.ActivityLogEntryEntity).\n"
                  + " Expected:\n" + _infoActivityLog + "\n"
                  + " Found:\n" + _existingActivityLog);
        }
        final HashMap<String, TableInfo.Column> _columnsCategories = new HashMap<String, TableInfo.Column>(4);
        _columnsCategories.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("isUserDefined", new TableInfo.Column("isUserDefined", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("sortOrder", new TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategories = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCategories = new TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories);
        final TableInfo _existingCategories = TableInfo.read(db, "categories");
        if (!_infoCategories.equals(_existingCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "categories(com.carlyonapps.lendrecord.core.database.entity.CategoryEntity).\n"
                  + " Expected:\n" + _infoCategories + "\n"
                  + " Found:\n" + _existingCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsPurchaseEntitlements = new HashMap<String, TableInfo.Column>(4);
        _columnsPurchaseEntitlements.put("product", new TableInfo.Column("product", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPurchaseEntitlements.put("isOwned", new TableInfo.Column("isOwned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPurchaseEntitlements.put("purchaseToken", new TableInfo.Column("purchaseToken", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPurchaseEntitlements.put("lastVerifiedAt", new TableInfo.Column("lastVerifiedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPurchaseEntitlements = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPurchaseEntitlements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPurchaseEntitlements = new TableInfo("purchase_entitlements", _columnsPurchaseEntitlements, _foreignKeysPurchaseEntitlements, _indicesPurchaseEntitlements);
        final TableInfo _existingPurchaseEntitlements = TableInfo.read(db, "purchase_entitlements");
        if (!_infoPurchaseEntitlements.equals(_existingPurchaseEntitlements)) {
          return new RoomOpenHelper.ValidationResult(false, "purchase_entitlements(com.carlyonapps.lendrecord.core.database.entity.PurchaseEntitlementEntity).\n"
                  + " Expected:\n" + _infoPurchaseEntitlements + "\n"
                  + " Found:\n" + _existingPurchaseEntitlements);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "94f240bb5d81c5eb1bb167277b285c67", "2a324f8b38851b6df2f1ba6f2271ca96");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "people","items","loan_records","accessories","photos","reminders","activity_log","categories","purchase_entitlements");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `people`");
      _db.execSQL("DELETE FROM `items`");
      _db.execSQL("DELETE FROM `loan_records`");
      _db.execSQL("DELETE FROM `accessories`");
      _db.execSQL("DELETE FROM `photos`");
      _db.execSQL("DELETE FROM `reminders`");
      _db.execSQL("DELETE FROM `activity_log`");
      _db.execSQL("DELETE FROM `categories`");
      _db.execSQL("DELETE FROM `purchase_entitlements`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(PersonDao.class, PersonDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ItemDao.class, ItemDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LoanRecordDao.class, LoanRecordDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AccessoryDao.class, AccessoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PhotoDao.class, PhotoDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ReminderDao.class, ReminderDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ActivityLogDao.class, ActivityLogDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CategoryDao.class, CategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PurchaseEntitlementDao.class, PurchaseEntitlementDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public PersonDao personDao() {
    if (_personDao != null) {
      return _personDao;
    } else {
      synchronized(this) {
        if(_personDao == null) {
          _personDao = new PersonDao_Impl(this);
        }
        return _personDao;
      }
    }
  }

  @Override
  public ItemDao itemDao() {
    if (_itemDao != null) {
      return _itemDao;
    } else {
      synchronized(this) {
        if(_itemDao == null) {
          _itemDao = new ItemDao_Impl(this);
        }
        return _itemDao;
      }
    }
  }

  @Override
  public LoanRecordDao loanRecordDao() {
    if (_loanRecordDao != null) {
      return _loanRecordDao;
    } else {
      synchronized(this) {
        if(_loanRecordDao == null) {
          _loanRecordDao = new LoanRecordDao_Impl(this);
        }
        return _loanRecordDao;
      }
    }
  }

  @Override
  public AccessoryDao accessoryDao() {
    if (_accessoryDao != null) {
      return _accessoryDao;
    } else {
      synchronized(this) {
        if(_accessoryDao == null) {
          _accessoryDao = new AccessoryDao_Impl(this);
        }
        return _accessoryDao;
      }
    }
  }

  @Override
  public PhotoDao photoDao() {
    if (_photoDao != null) {
      return _photoDao;
    } else {
      synchronized(this) {
        if(_photoDao == null) {
          _photoDao = new PhotoDao_Impl(this);
        }
        return _photoDao;
      }
    }
  }

  @Override
  public ReminderDao reminderDao() {
    if (_reminderDao != null) {
      return _reminderDao;
    } else {
      synchronized(this) {
        if(_reminderDao == null) {
          _reminderDao = new ReminderDao_Impl(this);
        }
        return _reminderDao;
      }
    }
  }

  @Override
  public ActivityLogDao activityLogDao() {
    if (_activityLogDao != null) {
      return _activityLogDao;
    } else {
      synchronized(this) {
        if(_activityLogDao == null) {
          _activityLogDao = new ActivityLogDao_Impl(this);
        }
        return _activityLogDao;
      }
    }
  }

  @Override
  public CategoryDao categoryDao() {
    if (_categoryDao != null) {
      return _categoryDao;
    } else {
      synchronized(this) {
        if(_categoryDao == null) {
          _categoryDao = new CategoryDao_Impl(this);
        }
        return _categoryDao;
      }
    }
  }

  @Override
  public PurchaseEntitlementDao purchaseEntitlementDao() {
    if (_purchaseEntitlementDao != null) {
      return _purchaseEntitlementDao;
    } else {
      synchronized(this) {
        if(_purchaseEntitlementDao == null) {
          _purchaseEntitlementDao = new PurchaseEntitlementDao_Impl(this);
        }
        return _purchaseEntitlementDao;
      }
    }
  }
}
