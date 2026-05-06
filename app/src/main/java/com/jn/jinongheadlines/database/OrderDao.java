package com.jn.jinongheadlines.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.jn.jinongheadlines.bean.Order;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDao {

    private static final String TAG = "OrderDao";
    private DatabaseHelper dbHelper;

    public OrderDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * 创建订单（立即购买）
     */
    public long insertOrder(Order order) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.ORDER_PRODUCT_ID, order.getProductId());
            values.put(DatabaseHelper.ORDER_PRODUCT_NAME, order.getProductName());
            values.put(DatabaseHelper.ORDER_PRODUCT_PRICE, order.getProductPrice());
            values.put(DatabaseHelper.ORDER_QUANTITY, order.getQuantity());
            values.put(DatabaseHelper.ORDER_TOTAL_PRICE, order.getTotalPrice());
            values.put(DatabaseHelper.ORDER_STATUS, order.getStatus());
            values.put(DatabaseHelper.ORDER_CREATE_TIME, order.getCreateTime());

            long rowId = db.insert(DatabaseHelper.TABLE_ORDER, null, values);
            Log.i(TAG, "创建订单成功，id=" + rowId);
            return rowId;
        } catch (Exception e) {
            Log.e(TAG, "创建订单失败", e);
            return -1;
        }
    }

    /**
     * 获取所有订单（按时间倒序）
     */
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_ORDER,
                    null,
                    null, null, null, null,
                    DatabaseHelper.ORDER_ID + " DESC");

            while (cursor.moveToNext()) {
                Order order = new Order();
                order.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_ID)));
                order.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_PRODUCT_ID)));
                order.setProductName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_PRODUCT_NAME)));
                order.setProductPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_PRODUCT_PRICE)));
                order.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_QUANTITY)));
                order.setTotalPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_TOTAL_PRICE)));
                order.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_STATUS)));
                order.setCreateTime(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.ORDER_CREATE_TIME)));
                list.add(order);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取订单列表失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    /**
     * 退货/取消订单：删除订单记录
     */
    public boolean deleteOrder(int orderId) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.delete(
                    DatabaseHelper.TABLE_ORDER,
                    DatabaseHelper.ORDER_ID + "=?",
                    new String[]{String.valueOf(orderId)});
            if (rows > 0) {
                Log.i(TAG, "退货/删除订单成功，orderId=" + orderId);
                return true;
            }
        } catch (Exception e) {
            Log.e(TAG, "删除订单失败", e);
        }
        return false;
    }

    /**
     * 更新订单状态
     */
    public boolean updateOrderStatus(int orderId, int newStatus) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.ORDER_STATUS, newStatus);
            int rows = db.update(
                    DatabaseHelper.TABLE_ORDER, values,
                    DatabaseHelper.ORDER_ID + "=?",
                    new String[]{String.valueOf(orderId)});
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "更新订单状态失败", e);
            return false;
        }
    }

    /**
     * 获取当前时间格式字符串
     */
    public static String getCurrentTimeStr() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(new Date());
    }
}
