package malek.braham.findme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "FindMyFriends.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_FRIENDS = "friends";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PHONE = "phone";
    private static final String COLUMN_IMAGE_PATH = "image_path";
    private static final String COLUMN_LATITUDE = "latitude";
    private static final String COLUMN_LONGITUDE = "longitude";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_FRIENDS_TABLE = "CREATE TABLE " + TABLE_FRIENDS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_PHONE + " TEXT,"
                + COLUMN_IMAGE_PATH + " TEXT,"
                + COLUMN_LATITUDE + " REAL,"
                + COLUMN_LONGITUDE + " REAL)";
        db.execSQL(CREATE_FRIENDS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FRIENDS);
        onCreate(db);
    }

    public void addFriend(Friend friend) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, friend.getName());
        values.put(COLUMN_PHONE, friend.getPhone());
        values.put(COLUMN_IMAGE_PATH, friend.getImagePath());
        values.put(COLUMN_LATITUDE, friend.getLatitude());
        values.put(COLUMN_LONGITUDE, friend.getLongitude());
        db.insert(TABLE_FRIENDS, null, values);
        db.close();
    }

    public List<Friend> getAllFriends() {
        List<Friend> friendList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_FRIENDS;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Friend friend = new Friend();
                friend.setId(cursor.getInt(0));
                friend.setName(cursor.getString(1));
                friend.setPhone(cursor.getString(2));
                friend.setImagePath(cursor.getString(3));
                friend.setLatitude(cursor.getDouble(4));
                friend.setLongitude(cursor.getDouble(5));
                friendList.add(friend);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return friendList;
    }

    public void updateFriend(Friend friend) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, friend.getName());
        values.put(COLUMN_PHONE, friend.getPhone());
        values.put(COLUMN_IMAGE_PATH, friend.getImagePath());
        values.put(COLUMN_LATITUDE, friend.getLatitude());
        values.put(COLUMN_LONGITUDE, friend.getLongitude());
        db.update(TABLE_FRIENDS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(friend.getId())});
        db.close();
    }

    public void deleteFriend(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FRIENDS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public Friend getFriendById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FRIENDS, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Friend friend = new Friend();
            friend.setId(cursor.getInt(0));
            friend.setName(cursor.getString(1));
            friend.setPhone(cursor.getString(2));
            friend.setImagePath(cursor.getString(3));
            friend.setLatitude(cursor.getDouble(4));
            friend.setLongitude(cursor.getDouble(5));
            cursor.close();
            db.close();
            return friend;
        }
        if (cursor != null) cursor.close();
        db.close();
        return null;
    }
}