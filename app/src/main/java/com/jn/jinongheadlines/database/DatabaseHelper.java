package com.jn.jinongheadlines.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "jinong_headlines.db";
    private static final int DATABASE_VERSION = 3;

    // 文章表
    public static final String TABLE_ARTICLE = "article";
    public static final String ARTICLE_ID = "id";
    public static final String ARTICLE_TITLE = "title";
    public static final String ARTICLE_SUMMARY = "summary";
    public static final String ARTICLE_AUTHOR = "author";
    public static final String ARTICLE_PUBLISH_TIME = "publish_time";
    public static final String ARTICLE_CONTENT = "content";

    // 商品表
    public static final String TABLE_PRODUCT = "product";
    public static final String PRODUCT_ID = "id";
    public static final String PRODUCT_IMAGE_RES_ID = "image_res_id";
    public static final String PRODUCT_NAME = "name";
    public static final String PRODUCT_PRICE = "price";
    public static final String PRODUCT_DESCRIPTION = "description";

    // 购物车表
    public static final String TABLE_CART = "cart";
    public static final String CART_PRODUCT_ID = "product_id";
    public static final String CART_QUANTITY = "quantity";

    // 订单表
    public static final String TABLE_ORDER = "order_info";
    public static final String ORDER_ID = "_id";
    public static final String ORDER_PRODUCT_ID = "product_id";
    public static final String ORDER_PRODUCT_NAME = "product_name";
    public static final String ORDER_PRODUCT_PRICE = "product_price";
    public static final String ORDER_QUANTITY = "quantity";
    public static final String ORDER_TOTAL_PRICE = "total_price";
    public static final String ORDER_STATUS = "status"; // 0=待发货 1=已发货 2=已完成
    public static final String ORDER_CREATE_TIME = "create_time";

    private volatile static DatabaseHelper instance;

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            createArticleTable(db);
            createProductTable(db);
            createCartTable(db);
            createOrderTable(db);
            insertArticleData(db);
            insertProductData(db);
            Log.i(TAG, "数据库创建成功");
        } catch (Exception e) {
            Log.e(TAG, "数据库初始化失败", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ARTICLE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER);
        onCreate(db);
    }

    private void createArticleTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ARTICLE + " ("
                + ARTICLE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ARTICLE_TITLE + " TEXT NOT NULL, "
                + ARTICLE_SUMMARY + " TEXT, "
                + ARTICLE_AUTHOR + " TEXT, "
                + ARTICLE_PUBLISH_TIME + " TEXT, "
                + ARTICLE_CONTENT + " TEXT)");
    }

    private void createProductTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PRODUCT + " ("
                + PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + PRODUCT_IMAGE_RES_ID + " INTEGER DEFAULT 2131230727, "
                + PRODUCT_NAME + " TEXT NOT NULL, "
                + PRODUCT_PRICE + " REAL NOT NULL, "
                + PRODUCT_DESCRIPTION + " TEXT)");
    }

    private void createCartTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CART + " ("
                + "_id" + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + CART_PRODUCT_ID + " INTEGER NOT NULL, "
                + CART_QUANTITY + " INTEGER DEFAULT 1)");
    }

    private void insertArticleData(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        values.put(ARTICLE_TITLE, "春耕备耕进行时：农资供应充足保障农业生产");
        values.put(ARTICLE_SUMMARY, "随着春耕季节的到来，各地农资企业积极组织货源，确保种子、化肥、农药等生产物资供应充足。农业部门表示，今年春耕物资储备量较去年同期增长15%...");
        values.put(ARTICLE_AUTHOR, "张小明");
        values.put(ARTICLE_PUBLISH_TIME, "2026-04-20 10:30");
        values.put(ARTICLE_CONTENT, "随着春季的到来，全国各地进入繁忙的春耕备耕阶段。据农业农村部最新数据显示，全国春播粮食面积预计将达到2.5亿亩，其中早稻播种面积稳定在7100万亩左右。\n\n目前，各地农资市场供应充足，价格总体保持平稳。化肥、种子等主要农资产品库存量均高于往年同期水平。农业农村部相关负责人表示，将继续加强农资市场监管，确保农民用上放心农资。\n\n此外，各级农业部门还积极推广新型农业技术和装备，提高农业生产效率。无人机植保、智能灌溉等新技术正在越来越多的农田中得到应用，为保障国家粮食安全提供了有力支撑。\n\n专家指出，今年的气候条件整体有利于农业生产，但仍需关注可能出现的极端天气影响，做好防灾减灾准备。");
        db.insert(TABLE_ARTICLE, null, values);

        values.clear();
        values.put(ARTICLE_TITLE, "智慧农业新突破：AI助力精准种植");
        values.put(ARTICLE_SUMMARY, "人工智能技术在农业领域的应用取得重大进展，通过大数据分析和机器学习算法，实现作物生长的精准预测和管理...");
        values.put(ARTICLE_AUTHOR, "李华强");
        values.put(ARTICLE_PUBLISH_TIME, "2026-04-19 14:20");
        values.put(ARTICLE_CONTENT, "近日，某农业大学研究团队宣布在智慧农业领域取得重要突破。该团队开发的AI种植系统已在国内多个大型农场成功试点应用。\n\n该系统通过部署在田间的各类传感器设备，实时采集土壤温度、湿度、光照强度、空气温湿度等环境数据，并结合卫星遥感和气象预报信息，利用深度学习模型对作物生长状态进行分析预测。\n\n试点结果表明，使用该系统的农场平均增产12%，同时化肥和农药使用量分别减少了20%和25%，实现了经济效益和环境效益的双赢。\n\n项目负责人表示，未来将进一步优化算法模型，降低系统成本，让更多中小农户也能享受到智慧农业带来的红利。");
        db.insert(TABLE_ARTICLE, null, values);

        values.clear();
        values.put(ARTICLE_TITLE, "农产品电商发展迅猛，农村电商成为新增长点");
        values.put(ARTICLE_SUMMARY, "近年来，农村电子商务快速发展，越来越多优质农产品通过网络渠道走向全国消费者，带动了农民增收和乡村振兴...");
        values.put(ARTICLE_AUTHOR, "王丽娟");
        values.put(ARTICLE_PUBLISH_TIME, "2026-04-18 09:15");
        values.put(ARTICLE_CONTENT, "商务部最新发布的数据显示，2025年全国农村网络零售额达到2.8万亿元，同比增长18.5%。其中，农产品网络零售额超过6000亿元。\n\n电商平台纷纷加大在农村市场的投入力度，通过建设产地仓、冷链物流等基础设施，打通农产品上行通道。直播带货、社区团购等新模式更是为农产品销售开辟了新渠道。\n\n\"以前种的苹果只能等着收购商来收，价格压得很低。现在通过直播平台直接卖给消费者，价格翻了好几倍。\"来自陕西的一位果农高兴地说道。\n\n业内分析认为，农村电商已成为推动乡村产业振兴的重要力量。未来随着5G网络的普及和物流体系的完善，农产品电商将迎来更大的发展空间。");
        db.insert(TABLE_ARTICLE, null, values);

        values.clear();
        values.put(ARTICLE_TITLE, "有机农业认证标准更新，更加注重可持续发展");
        values.put(ARTICLE_SUMMARY, "国家认监委发布新版有机产品认证标准，新增对生态环境保护的要求，推动有机农业向更可持续的方向发展...");
        values.put(ARTICLE_AUTHOR, "陈建国");
        values.put(ARTICLE_PUBLISH_TIME, "2026-04-17 16:45");
        values.put(ARTICLE_CONTENT, "国家市场监督管理总局近日发布了修订后的《有机产品认证管理办法》和配套标准文件，将于今年6月1日起正式实施。\n\n新版标准在原有基础上增加了多个与可持续发展相关的条款，包括：要求有机农场必须建立完整的生态循环体系，减少对外部投入品的依赖；鼓励采用生物多样性保护措施；强化对水资源保护和土壤健康的评估要求等。\n\n中国有机食品产业发展中心主任表示，此次标准修订是响应国际有机农业发展趋势的重要举措，有助于提升我国有机产品的国际认可度。\n\n据统计，截至去年底，全国获得有机认证的土地面积已达450万公顷，有机产品年销售额突破800亿元。新标准的实施有望进一步规范行业发展，保护消费者权益。");
        db.insert(TABLE_ARTICLE, null, values);

        values.clear();
        values.put(ARTICLE_TITLE, "农业机械化率创新高，智能化装备加速普及");
        values.put(ARTICLE_SUMMARY, "我国农业综合机械化率已达到75%以上，拖拉机、收割机等传统农机保有量持续增长，无人驾驶农机开始在田间作业...");
        values.put(ARTICLE_AUTHOR, "刘志伟");
        values.put(ARTICLE_PUBLISH_TIME, "2026-04-16 11:00");
        values.put(ARTICLE_CONTENT, "农业农村部发布的最新统计报告显示，2025年全国农作物耕种收综合机械化率达到76.05%，比上年提高1.28个百分点，创历史新高。\n\n分品种看，小麦、玉米、水稻三大主粮作物的机械化率均超过了85%。其中小麦机收率达到97.4%，基本实现全程机械化。经济作物的机械化水平也在稳步提升，棉花、花生等作物的机械化率增幅明显。\n\n值得关注的是，智能化农业装备的应用正在加速。北斗导航自动驾驶系统已在超过10万台拖拉机上安装使用；植保无人机保有量突破20万架，年作业面积超过20亿亩次；智能灌溉系统覆盖耕地面积达3000万亩。\n\n农业机械化司负责人表示，下一步将重点推进农机装备的智能化升级和薄弱环节机械化的攻关补短板工作，力争到2030年使全国农业机械化率突破85%的目标。");
        db.insert(TABLE_ARTICLE, null, values);
    }

    private void insertProductData(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        values.put(PRODUCT_NAME, "优质东北大米 5kg");
        values.put(PRODUCT_PRICE, 39.90);
        values.put(PRODUCT_DESCRIPTION, "产自黑龙江五常地区，选用优质稻种，采用传统农耕方式种植，颗粒饱满，口感香甜软糯。真空包装锁住新鲜，是您餐桌上的理想选择。");
        db.insert(TABLE_PRODUCT, null, values);

        values.clear();
        values.put(PRODUCT_NAME, "有机蔬菜礼盒");
        values.put(PRODUCT_PRICE, 68.00);
        values.put(PRODUCT_DESCRIPTION, "精选当季新鲜有机蔬菜，包含西兰花、胡萝卜、西红柿、黄瓜等8种时令蔬菜，无农药残留，健康美味。");
        db.insert(TABLE_PRODUCT, null, values);

        values.clear();
        values.put(PRODUCT_NAME, "土鸡蛋 30枚装");
        values.put(PRODUCT_PRICE, 45.00);
        values.put(PRODUCT_DESCRIPTION, "农家散养土鸡蛋，蛋黄饱满橙红，蛋清浓稠，营养丰富，适合各年龄段人群食用。每枚独立包装，便于保存。");
        db.insert(TABLE_PRODUCT, null, values);

        values.clear();
        values.put(PRODUCT_NAME, "纯天然蜂蜜 500g");
        values.put(PRODUCT_PRICE, 58.00);
        values.put(PRODUCT_DESCRIPTION, "采自深山野生花源，零添加零加工，保留蜂蜜最原始的营养和风味。具有润肺止咳、美容养颜之功效。");
        db.insert(TABLE_PRODUCT, null, values);

        values.clear();
        values.put(PRODUCT_NAME, "特级初榨橄榄油 1L");
        values.put(PRODUCT_PRICE, 128.00);
        values.put(PRODUCT_DESCRIPTION, "西班牙原装进口，冷榨工艺，酸度低于0.5%，富含单不饱和脂肪酸，适合烹饪、凉拌或直接饮用。");
        db.insert(TABLE_PRODUCT, null, values);

        values.clear();
        values.put(PRODUCT_NAME, "新疆阿克苏苹果 5斤装");
        values.put(PRODUCT_PRICE, 35.00);
        values.put(PRODUCT_DESCRIPTION, "产自新疆阿克苏核心产区，日照充足，昼夜温差大，果肉脆甜多汁，富含维生素C和多种矿物质。");
        db.insert(TABLE_PRODUCT, null, values);
    }

    private void createOrderTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ORDER + " ("
                + ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ORDER_PRODUCT_ID + " INTEGER NOT NULL, "
                + ORDER_PRODUCT_NAME + " TEXT NOT NULL, "
                + ORDER_PRODUCT_PRICE + " REAL NOT NULL, "
                + ORDER_QUANTITY + " INTEGER DEFAULT 1, "
                + ORDER_TOTAL_PRICE + " REAL NOT NULL, "
                + ORDER_STATUS + " INTEGER DEFAULT 0, "
                + ORDER_CREATE_TIME + " TEXT NOT NULL)");
    }
}
