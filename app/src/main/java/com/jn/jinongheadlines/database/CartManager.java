package com.jn.jinongheadlines.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.jn.jinongheadlines.bean.Product;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    private static final String TAG = "CartManager";
    private static CartManager instance;
    private DatabaseHelper dbHelper;

    private CartManager(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context.getApplicationContext());
        }
        return instance;
    }

    public void addProductToCart(Product product) {
        if (product == null) {
            Log.w(TAG, "addProductToCart: product is null");
            return;
        }
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getWritableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_CART,
                    null,
                    DatabaseHelper.CART_PRODUCT_ID + "=?",
                    new String[]{String.valueOf(product.getId())},
                    null, null, null);

            if (cursor.moveToNext()) {
                int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.CART_QUANTITY));
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.CART_QUANTITY, currentQty + 1);
                db.update(DatabaseHelper.TABLE_CART, values,
                        DatabaseHelper.CART_PRODUCT_ID + "=?",
                        new String[]{String.valueOf(product.getId())});
            } else {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.CART_PRODUCT_ID, product.getId());
                values.put(DatabaseHelper.CART_QUANTITY, 1);
                db.insert(DatabaseHelper.TABLE_CART, null, values);
            }
        } catch (Exception e) {
            Log.e(TAG, "加入购物车失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    public List<Product> getCartProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();

            String sql = "SELECT c." + DatabaseHelper.CART_QUANTITY
                    + ", p." + DatabaseHelper.PRODUCT_ID
                    + ", p." + DatabaseHelper.PRODUCT_IMAGE_RES_ID
                    + ", p." + DatabaseHelper.PRODUCT_NAME
                    + ", p." + DatabaseHelper.PRODUCT_PRICE
                    + ", p." + DatabaseHelper.PRODUCT_DESCRIPTION
                    + " FROM " + DatabaseHelper.TABLE_CART + " c"
                    + " JOIN " + DatabaseHelper.TABLE_PRODUCT + " p"
                    + " ON c." + DatabaseHelper.CART_PRODUCT_ID + "=p." + DatabaseHelper.PRODUCT_ID;

            cursor = db.rawQuery(sql, null);
            while (cursor.moveToNext()) {
                Product product = new Product();
                product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_ID)));
                product.setImageResId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_IMAGE_RES_ID)));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_NAME)));
                product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_PRICE)));
                product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_DESCRIPTION)));
                product.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.CART_QUANTITY)));
                list.add(product);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取购物车列表失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public void updateQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            removeProductFromCart(productId);
        } else {
            SQLiteDatabase db = null;
            try {
                db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.CART_QUANTITY, quantity);
                db.update(DatabaseHelper.TABLE_CART, values,
                        DatabaseHelper.CART_PRODUCT_ID + "=?",
                        new String[]{String.valueOf(productId)});
            } catch (Exception e) {
                Log.e(TAG, "更新数量失败", e);
            }
        }
    }

    public void removeProductFromCart(int productId) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete(DatabaseHelper.TABLE_CART,
                    DatabaseHelper.CART_PRODUCT_ID + "=?",
                    new String[]{String.valueOf(productId)});
        } catch (Exception e) {
            Log.e(TAG, "移除商品失败", e);
        }
    }

    public double getTotalPrice() {
        double total = 0;
        for (Product p : getCartProducts()) {
            total += p.getPrice() * p.getQuantity();
        }
        return total;
    }

    public int getCartCount() {
        int count = 0;
        for (Product p : getCartProducts()) {
            count += p.getQuantity();
        }
        return count;
    }

    public void clearCart() {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete(DatabaseHelper.TABLE_CART, null, null);
        } catch (Exception e) {
            Log.e(TAG, "清空购物车失败", e);
        }
    }
}
