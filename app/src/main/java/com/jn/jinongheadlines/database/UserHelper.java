package com.jn.jinongheadlines.database;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class UserHelper {

    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_ACCOUNTS = "accounts";
    private static final String KEY_ADMIN_MODE = "admin_mode";
    private static final String KEY_CURRENT_ACCOUNT = "current_account";
    private static final String KEY_AUTO_LOGIN = "auto_login";

    private SharedPreferences prefs;
    private static volatile UserHelper instance;

    public static synchronized UserHelper getInstance(Context context) {
        if (instance == null) {
            instance = new UserHelper(context.getApplicationContext());
        }
        return instance;
    }

    private UserHelper(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * 添加账号（注册时调用）
     */
    public boolean addAccount(String studentId, String password, String name, String phone) {
        try {
            JSONArray accounts = getAccountsJson();
            // 检查是否已存在
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.getJSONObject(i);
                if (obj.getString("studentId").equals(studentId)) {
                    return false; // 已存在
                }
            }

            JSONObject newAccount = new JSONObject();
            newAccount.put("studentId", studentId);
            newAccount.put("password", password);
            newAccount.put("name", name);
            newAccount.put("phone", phone);

            accounts.put(newAccount);
            prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取账号列表
     */
    public JSONArray getAccountsJson() throws JSONException {
        String raw = prefs.getString(KEY_ACCOUNTS, "[]");
        return new JSONArray(raw);
    }

    /**
     * 获取所有账号的简单描述（用于列表展示）
     * 返回字符串数组：["学号 - 姓名", ...]
     */
    public java.util.List<AccountItem> getAccountList() {
        java.util.List<AccountItem> list = new java.util.ArrayList<>();
        try {
            JSONArray arr = getAccountsJson();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new AccountItem(
                        obj.optString("studentId"),
                        obj.optString("name"),
                        obj.optString("password")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 根据学号获取单个账号信息（含密码）
     */
    public AccountItem getAccount(String studentId) {
        try {
            JSONArray arr = getAccountsJson();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (obj.getString("studentId").equals(studentId)) {
                    return new AccountItem(
                            obj.getString("studentId"),
                            obj.optString("name"),
                            obj.getString("password")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 修改密码（别名方法，与changePassword一致）
     */
    public boolean updatePassword(String studentId, String newPassword) {
        return changePassword(studentId, newPassword);
    }

    /**
     * 删除账号
     */
    public boolean removeAccount(String studentId) {
        try {
            JSONArray accounts = getAccountsJson();
            JSONArray newArr = new JSONArray();
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.getJSONObject(i);
                if (!obj.getString("studentId").equals(studentId)) {
                    newArr.put(obj);
                }
            }
            prefs.edit().putString(KEY_ACCOUNTS, newArr.toString()).apply();

            // 如果删除的是当前账号，清除当前登录状态
            if (studentId.equals(getCurrentAccount())) {
                setCurrentAccount(null);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 验证密码是否正确（修改密码时校验）
     */
    public boolean verifyPassword(String studentId, String oldPassword) {
        try {
            JSONArray accounts = getAccountsJson();
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.getJSONObject(i);
                if (obj.getString("studentId").equals(studentId)
                        && obj.getString("password").equals(oldPassword)) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 修改密码
     */
    public boolean changePassword(String studentId, String newPassword) {
        try {
            JSONArray accounts = getAccountsJson();
            for (int i = 0; i < accounts.length(); i++) {
                JSONObject obj = accounts.getJSONObject(i);
                if (obj.getString("studentId").equals(studentId)) {
                    obj.put("password", newPassword);
                    prefs.edit().putString(KEY_ACCOUNTS, accounts.toString()).apply();
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ========== 当前登录账号 ==========

    public void setCurrentAccount(String studentId) {
        prefs.edit().putString(KEY_CURRENT_ACCOUNT, studentId).apply();
    }

    public String getCurrentAccount() {
        return prefs.getString(KEY_CURRENT_ACCOUNT, null);
    }

    // ========== 自动登录偏好 ==========

    public void setAutoLoginEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_AUTO_LOGIN, enabled).apply();
    }

    public boolean isAutoLoginEnabled() {
        return prefs.getBoolean(KEY_AUTO_LOGIN, false);
    }

    // ========== 管理员模式 ==========

    public void setAdminMode(boolean enabled) {
        prefs.edit().putBoolean(KEY_ADMIN_MODE, enabled).apply();
    }

    public boolean isAdminMode() {
        return prefs.getBoolean(KEY_ADMIN_MODE, false);
    }

    // ========== 账号信息实体 ==========

    public static class AccountItem {
        public String studentId;
        public String name;
        public String password;

        public AccountItem(String studentId, String name) {
            this.studentId = studentId;
            this.name = name;
            this.password = "";
        }

        public AccountItem(String studentId, String name, String password) {
            this.studentId = studentId;
            this.name = name;
            this.password = password;
        }

        @Override
        public String toString() {
            if (name != null && !name.isEmpty()) {
                return studentId + " - " + name;
            }
            return studentId;
        }
    }
}
