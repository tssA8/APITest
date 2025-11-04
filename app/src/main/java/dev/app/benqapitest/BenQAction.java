package dev.app.benqapitest;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Rect;
import android.util.Log;


import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BenQAction implements IsidebarAction {
    private String TAG = this.getClass().getSimpleName();
    public static final String ACTION_BENQ_SOURCE_CHANGE = "com.benq.source.change";
    public static final String ACTION_BENQ_STARTACTIVITY = "com.benq.performLaunchActivity_action";
    public static final String ACTION_SOURCE_PLUG_DET = "com.benq.broadcast.source.plugdet";
    public static final String ACTION_BENQ_EYECARE_CHANGE = "com.benq.eyecare.change";
    public static final String PERSIST_BENQ_KEY_SIDEBAR = "persist.benq.key.sidebar";
    public Context mContext;
    private Object mService;
    private Class mClazz;

    private Method method_getApiVersion;
    private Method method_getBacklight;
    private Method method_setBacklight;
    private Method method_isShowSidebar;
    private Method method_isAndroidWindow;
    private Method method_isEyecareON;
    private Method method_getSourceChannel;
    private Method method_getSourcePicList;
    private Method method_getInputSrcPlugStateMap;
    private Method method_getInputSrcMap;
    private Method method_WriteStrToTVOS;
    private Method method_changeToBootChannel;
    private Method method_setAmsAutoLogoutTimeout;
    private Method method_setSourceChange;
    private Method method_getRecentTaskInfo;
    private Method method_getRecentTasks;
    private Method method_removeTaskById;
    private Method method_setFreeze;
    private Method method_setAmsStatus;
    private Method method_getAmsStatus;
    private Method method_ReadCmdIntFromTVOS;
    private Method method_getTvoc;
    private Method method_getHumidity;
    private Method method_getTemperature;
    private Method method_getPMTwoPointFive;
    private Method method_getPM10;
    private Method method_getFreezeState;


    public BenQAction(Context context) {
        initMethod(context);
    }

    private Method getMethod(Class cls, String name, Class<?>... parameterTypes) {
        try {
            return cls.getMethod(name, parameterTypes);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void initMethod(Context ctx) {
        mContext = ctx.getApplicationContext();
        mService = ctx.getSystemService("BenQIFPSys");
        if (mService == null) {
            return;
        }
        Log.e("Jacky", "mService = " + mService);

        mClazz = mService.getClass();
        Log.e("Jacky", "mClazz = " + mClazz);

        method_getApiVersion = getMethod(mClazz, "getApiVersion");
        method_getBacklight = getMethod(mClazz, "getBacklight");
        method_setBacklight = getMethod(mClazz, "setBacklight", int.class);
        method_isShowSidebar = getMethod(mClazz, "isShowSidebar");
        method_isAndroidWindow = getMethod(mClazz, "isAndroidWindow");
        method_isEyecareON = getMethod(mClazz, "isEyecareON");
        method_getSourceChannel = getMethod(mClazz, "getSourceChannel");
        method_getSourcePicList = getMethod(mClazz, "getSourcePicList");
        method_getInputSrcPlugStateMap = getMethod(mClazz, "getInputSrcPlugStateMap");
        method_getInputSrcMap = getMethod(mClazz, "getInputSrcMap");
        method_WriteStrToTVOS = getMethod(mClazz, "WriteStrToTVOS", Rect.class);
        method_changeToBootChannel = getMethod(mClazz, "changeToBootChannel", Context.class);
        method_setSourceChange = getMethod(mClazz, "setSourceChange", Context.class, String.class);
        method_setFreeze = getMethod(mClazz, "setFreezeMode", boolean.class);
        method_setAmsAutoLogoutTimeout = getMethod(mClazz, "setAmsAutoLogoutTimeout", int.class);
        method_setAmsStatus = getMethod(mClazz, "setAmsStatus", int.class);
        method_getAmsStatus = getMethod(mClazz, "getAmsStatus");
        method_ReadCmdIntFromTVOS = getMethod(mClazz, "ReadCmdIntFromTVOS", String.class);
//        method_getFreezeState = getMethod(mClazz, "isFreezeOn");
        method_getTvoc = getMethod(mClazz, "getTvocSensorData");
        method_getHumidity = getMethod(mClazz, "getHumidity");
        method_getTemperature = getMethod(mClazz, "getTemperature");
        method_getPMTwoPointFive = getMethod(mClazz, "getPMTwoPointFive");
        method_getPM10 = getMethod(mClazz, "getPM10");
        method_getFreezeState = getMethod(mClazz, "isFreezeOn");
    }

    @Override
    public boolean isShowSidebar() {
        try {
            return (boolean) method_isShowSidebar.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    @Override
    public boolean isAndroidWindow() {
        try {
            return (boolean) method_isAndroidWindow.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    @Override
    public void removeTaskById(Context context, int appId) {
//        try {
//            RecentTaskApi.removeTask(context, appId);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    @Override
    public String getSourceChannel() {
        // return string {"ANDROID", "HDMI1", "HDMI2", "HDMI3", "VGA1", "DP", "OPS"}
        try {
            return (String) method_getSourceChannel.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return "ANDROID";
        }
    }

    @Override
    public List<String> getSourcePicList() {
        try {
            return (List<String>) method_getSourcePicList.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Map<String, String> getInputSrcPlugStateMap() {
        //key source {"ANDROID", "HDMI1", "HDMI2", "HDMI3", "VGA1", "DP", "OPS" };  value if exist data source return "IN" , else ""
        try {
            return (Map<String, String>) method_getInputSrcPlugStateMap.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Map<String, String> getInputSrcMap() {
        //key source {"ANDROID", "HDMI1", "HDMI2", "HDMI3", "VGA1", "DP", "OPS" };  value if exist data source return "IN" , else ""
        try {
            return (Map<String, String>) method_getInputSrcMap.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void WriteStrToTVOS(String cmd) {
        try {
            method_WriteStrToTVOS.invoke(mService, cmd);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void WriteStrToTVOS(int widgetId, int l, int t, int r, int b) {

    }

    @Override
    public void RemoveToTVOS(int WidgetId) {

    }

    @Override
    public void setSourceChange(Context mContext, String source) {
        try {
            method_setSourceChange.invoke(mService, mContext, source);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void openSplit(Context context, boolean isLeft, String pkgName) {

    }

    @Override
    public void openSplit(Context context, boolean isSource, boolean isLeft, String name) {

    }

    @Override
    public void openPIP(Context context, String sourceName, boolean isLeft) {

    }


//    @Override
//    public List<IstRecentBean> getRecentTaskInfo() {
//        try {
//            return (List<IstRecentBean>) method_getRecentTaskInfo.invoke(mService);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//    }

    @Override
    public void addActionSourcePlugDet(IntentFilter iFilter) {
        iFilter.addAction(ACTION_SOURCE_PLUG_DET);
    }

    @Override
    public void addActionStartActivity(IntentFilter iFilter) {
        iFilter.addAction(ACTION_BENQ_STARTACTIVITY);
    }

    @Override
    public void addActionSourceChange(IntentFilter iFilter) {
        iFilter.addAction(ACTION_BENQ_SOURCE_CHANGE);
    }

    @Override
    public void sendBroadcastSourceChange(Context c, String source) {
        Intent mIntent = new Intent(ACTION_BENQ_EYECARE_CHANGE);
        c.sendBroadcast(mIntent);
    }

    @Override
    public ArrayList<String> getSplitAppPkgNameList(Context context) {
        return null;
    }

    @Override
    public void changeToBootChannel() {

    }

    @Override
    public boolean isEyecareON() {
        return false;
    }

    @Override
    public void setAmsLogoutWithTimmer(int second) {
        try {
            method_setAmsAutoLogoutTimeout.invoke(mService, second);
        } catch (Exception e) {
            e.fillInStackTrace();
        }
    }

    @Override
    public Integer getAms() {
        Integer getAmsStatus = null;
        try {
            getAmsStatus = (Integer) method_getAmsStatus.invoke(mService);
        } catch (Exception e) {
            e.fillInStackTrace();
        }
        return getAmsStatus;
    }

    @Override
    public void setAmsLogOut() {
        try {
            method_setAmsStatus.invoke(mService, 0);
        } catch (Exception e) {
            e.fillInStackTrace();
        }
    }

    @Override
    public void setAmsLogin() {
        try {
            method_setAmsStatus.invoke(mService, 1);
        } catch (Exception e) {
            e.fillInStackTrace();
        }
    }

    @Override
    public void setBright(int bright) {
        try {
            method_setBacklight.invoke(mService, bright);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getBright() {
        int bright = 0;
        try {
            bright = (Integer) method_getBacklight.invoke(mService);
        } catch (Exception e) {
            e.fillInStackTrace();
        }
        return bright;
    }

    @Override
    public int getCo2() {
        int value = 0;
        try {
            value = (Integer) method_ReadCmdIntFromTVOS.invoke(mService, "CMD_BENQ_GET_NEW_CO2");
            Log.d(TAG, "ZZZ_getCo2 : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getCo2 : " + value + "error");
        }
        return value;
    }

    @Override
    public int getHumidity() {
        int value = 0;
        try {
            value = (Integer) method_getHumidity.invoke(mService);
            Log.d(TAG, "ZZZ_getHumidity : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getHumidity : " + value + "error");
        }
        return value;
    }

    @Override
    public int getPMTwoPointFive() {
        int value = 0;
        try {
            value = (Integer) method_getPMTwoPointFive.invoke(mService);
            Log.d(TAG, "ZZZ_getPMTwoPointFive : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getPMTwoPointFive : " + value + "error");
        }
        return value;
    }

    @Override
    public int getPM10() {
        int value = 0;
        try {
            value = (Integer) method_getPM10.invoke(mService);
            Log.d(TAG, "ZZZ_getPM10 : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getPM10 : " + value + "error");
        }
        return value;
    }

    @Override
    public Float getTvoc() {
        Float value = null;
        try {
            value = (Float) method_getTvoc.invoke(mService);
            Log.d(TAG, "ZZZ_getTvoc : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getTvoc : " + value + "error");
        }
        return value;
    }

    @Override
    public int getTemperature() {
        int value = -1;
        try {
            value = (Integer) method_getTemperature.invoke(mService);
            Log.d(TAG, "ZZZ_getTemperature : " + value);
        } catch (Exception e) {
            e.fillInStackTrace();
            Log.e(TAG, "ZZZ_getTemperature : " + value + "error");
        }
        return value;
    }

    @Override
    public boolean isFreezeOn() {
        try {
            return (boolean) method_getFreezeState.invoke(mService);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void setFreezeMode(boolean isOn) {
        try {
            method_setFreeze.invoke(mService, isOn);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
