package dev.app.benqapitest;

import android.content.Context;
import android.util.Log;


/**
 * Created by Peter.K.Tseng on 2018/8/21.
 */

public class CommandManager {

    private final static String TAG = CommandManager.class.getSimpleName();
//    private static String API_SELECTOR = BuildConfig.VENDOR;
//    private static String DEVICE_VERSION = BuildConfig.DEVICE_VERSION;
    public static boolean isRecentTaskOn = false;
    public static final String IST_VALUE = "IST";
    public static final String KTC_VALUE = "KTC";
    public static final String CVTE_VALUE = "CVTE";
    public static final String BENQ_VALUE = "BENQ";
    public static final String LANGO_VALUE = "LANGO";
    //device version
    public static final String DEVICE_VERSION_CP = "CP";
    public static final String DEVICE_VERSION_CS = "CS";
    public static final String DEVICE_VERSION_E800 = "E800";
    public static final String DEVICE_VERSION_RM = "RM";
    public static final String DEVICE_VERSION_RP = "RP";
    public static final String DEVICE_VERSION_RP02 = "RP02";

    private static CommandManager instance = null;
    private IsidebarAction commandAction;
    private int ACTION_TYPE = 0;

    public static CommandManager getInstance(Context context) {
        int actionType = CommandTypeValue.IST.getValue();
//        if (API_SELECTOR.equals(Constant.IST_VALUE)) {
//            actionType = CommandTypeValue.IST.getValue();
//        } else if (API_SELECTOR.equals(Constant.KTC_VALUE)) {
//            actionType = CommandTypeValue.KTC.getValue();
//        } else if (API_SELECTOR.equals(Constant.BENQ_VALUE)) {
//            actionType = CommandTypeValue.BENQ.getValue();
//        }else {
//            actionType = CommandTypeValue.CVTE.getValue();
//        }

        actionType = CommandTypeValue.BENQ.getValue();
        if (instance == null) {
            synchronized (CommandManager.class) {
                if (instance == null) {
                    instance = new CommandManager(actionType, context);
                }
            }
        }
        return instance;
    }

    private CommandManager(int actionType, Context context) {
        ACTION_TYPE = actionType;
        if (ACTION_TYPE == CommandTypeValue.IST.getValue()) {
            Log.d(TAG, "init sidebar actionType  : " + actionType + " IST ");
//            commandAction = new IstAction();
        } else if (ACTION_TYPE == CommandTypeValue.KTC.getValue()) {
            Log.d(TAG, "init sidebar actionType  : " + actionType + " KTC ");
//            commandAction = new IstAction();//KTC
        } else if (ACTION_TYPE == CommandTypeValue.BENQ.getValue()) {
            Log.d(TAG, "init sidebar actionType  : " + actionType + " BENQ ");
            commandAction = new BenQAction(context);//BENQ
        } else if(ACTION_TYPE == CommandTypeValue.LANGO.getValue()) {
            Log.d(TAG, "init sidebar actionType  : " + actionType + " LANGO ");
            commandAction = new LangoAction(context);//Lango
        } else {
            Log.d(TAG, "init sidebar actionType  : " + actionType + " CVTE ");
//            commandAction = new CvteAction();
//            OpenSDK.getInstance().connect(context);
        }
    }

    //for send command`s object
    public IsidebarAction getCommandAction() {
        if (commandAction == null) {
            Log.e(TAG, "commandAction == null , please check");
        }
        return commandAction;
    }

    //For CVTE to disconnect API
    public void destroyCommandAction() {
        if (ACTION_TYPE == CommandTypeValue.IST.getValue()) {
            Log.d(TAG, " destroyCommandAction actionType  : " + ACTION_TYPE + " IST ");
        } else if (ACTION_TYPE == CommandTypeValue.KTC.getValue()) {
            Log.d(TAG, " destroyCommandAction actionType  : " + ACTION_TYPE + " KTC ");
        } else if (ACTION_TYPE == CommandTypeValue.BENQ.getValue()) {
            Log.d(TAG, " destroyCommandAction actionType  : " + ACTION_TYPE + " BENQ ");
        } else {
            Log.d(TAG, " destroyCommandAction actionType  : " + ACTION_TYPE + " CVTE ");
//            OpenSDK.getInstance().disconnect();
            commandAction = null;
        }
    }

//    public static boolean isLandScape() {
//        Log.d(TAG,"VVV_isLandScape DEVICE_VERSION : "+DEVICE_VERSION);
//        boolean isLandScape = false;
//        if (DEVICE_VERSION.equals(DEVICE_VERSION_CP)) {
//            isLandScape = true;
//        } else if (DEVICE_VERSION.equals(DEVICE_VERSION_CS)) {
//            isLandScape = true;
//        } else if (DEVICE_VERSION.equals(DEVICE_VERSION_E800)) {
//            isLandScape = true;
//        } else if (DEVICE_VERSION.equals(DEVICE_VERSION_RM)) {
//            isLandScape = false;
//        } else if (DEVICE_VERSION.equals(DEVICE_VERSION_RP)) {
//            isLandScape = false;
//        } else if (DEVICE_VERSION.equals(DEVICE_VERSION_RP02)) {
//            isLandScape = false;
//        } else {
//            Log.d(TAG, "Unknown DEVICE_VERSION :" + DEVICE_VERSION);
//            isLandScape = false;
//        }
//        return isLandScape;
//    }

    public enum CommandTypeValue {
        IST(0),
        KTC(1),
        CVTE(2),
        BENQ(3),
        LANGO(4),
        Unknown(-1);

        private final int mValue;

        CommandTypeValue(int aValue) {
            mValue = aValue;
        }

        public int getValue() {
            return mValue;
        }

        public static CommandTypeValue getEnum(int aNumber) {
            CommandTypeValue[] enumArray = CommandTypeValue.values();
            for (CommandTypeValue anEnumArray : enumArray) {
                if (aNumber == anEnumArray.getValue()) {
                    return anEnumArray;
                }
            }
            return IST;
        }

        public static int getIndexEnum(CommandTypeValue aType) {
            CommandTypeValue[] enumArray = CommandTypeValue.values();
            for (CommandTypeValue anEnumArray : enumArray) {
                if (CommandTypeValue.getEnum(anEnumArray.getValue()).equals(aType)) {
                    return anEnumArray.getValue();
                }
            }
            return 0;
        }

    }

    public static boolean isIsRecentTaskOn() {
        return isRecentTaskOn;
    }

    public static void setIsRecentTaskOn(boolean isRecentTaskOn) {
        CommandManager.isRecentTaskOn = isRecentTaskOn;
    }
}
