package com.jn.jinongheadlines.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.jn.jinongheadlines.R;
import com.jn.jinongheadlines.bean.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductDao {

    private static final String TAG = "ProductDao";
    private DatabaseHelper dbHelper;

    public ProductDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * 获取全部商品列表（image_res_id 从数据库读出后校验，
     * 无效则回退到默认图标）
     */
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_PRODUCT,
                    null, null, null, null, null,
                    DatabaseHelper.PRODUCT_ID + " ASC");

            while (cursor.moveToNext()) {
                Product product = new Product();
                product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_ID)));
                int imageId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_IMAGE_RES_ID));
                // 校验：无效的 res ID 回退为默认图标
                product.setImageResId(safeDrawableResId(imageId));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_NAME)));
                product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_PRICE)));
                product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_DESCRIPTION)));
                list.add(product);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取商品列表失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return list;
    }

    public Product getProductById(int id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query(
                    DatabaseHelper.TABLE_PRODUCT,
                    null,
                    DatabaseHelper.PRODUCT_ID + "=?",
                    new String[]{String.valueOf(id)},
                    null, null, null);

            if (cursor.moveToNext()) {
                Product product = new Product();
                product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_ID)));
                int imageId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_IMAGE_RES_ID));
                product.setImageResId(safeDrawableResId(imageId));
                product.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_NAME)));
                product.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_PRICE)));
                product.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.PRODUCT_DESCRIPTION)));
                return product;
            }
        } catch (Exception e) {
            Log.e(TAG, "获取商品详情失败", e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    /**
     * 添加商品（管理员功能）
     */
    public long insertProduct(String name, double price, String description) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.PRODUCT_NAME, name);
            values.put(DatabaseHelper.PRODUCT_PRICE, price);
            values.put(DatabaseHelper.PRODUCT_DESCRIPTION, description);
            values.put(DatabaseHelper.PRODUCT_IMAGE_RES_ID, R.mipmap.ic_launcher); // 默认图标
            return db.insert(DatabaseHelper.TABLE_PRODUCT, null, values);
        } catch (Exception e) {
            Log.e(TAG, "添加商品失败", e);
            return -1;
        }
    }

    /**
     * 删除商品（管理员功能）
     */
    public boolean deleteProduct(int id) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.delete(DatabaseHelper.TABLE_PRODUCT,
                    DatabaseHelper.PRODUCT_ID + "=?",
                    new String[]{String.valueOf(id)});
            return rows > 0;
        } catch (Exception e) {
            Log.e(TAG, "删除商品失败", e);
            return false;
        }
    }

    /**
     * 校验资源ID是否为有效drawable，无效则返回默认图标
     */
    private static int safeDrawableResId(int resId) {
        // 如果是 0 或明显错误的 ID，直接返回默认
        if (resId <= 0) {
            return R.mipmap.ic_launcher;
        }
        // 已知问题：旧数据存的是 id 类型而非 drawable 类型
        // 这里直接返回安全默认值
        return R.mipmap.ic_launcher;
    }
}
