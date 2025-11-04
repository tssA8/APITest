package dev.app.benqapitest;

import android.content.Context;
import android.content.IntentFilter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Created by Peter.K.Tseng on 2018/8/21.
 */

public interface IsidebarAction {

    boolean isShowSidebar(); //if show sidebar true ; else false

    boolean isAndroidWindow();//if ture Android , else TV .....

    void removeTaskById(Context context, int appId);

    String getSourceChannel();// return string {"ANDROID", "HDMI1", "HDMI2", "HDMI3", "VGA1", "DP", "OPS"}

    List<String> getSourcePicList();

    Map<String, String> getInputSrcPlugStateMap();//key source {"ANDROID", "HDMI1", "HDMI2", "HDMI3", "VGA1", "DP", "OPS" };  value if exist data source return "IN" , else ""

    Map<String, String> getInputSrcMap();

    void WriteStrToTVOS(String cmd);

    void WriteStrToTVOS(int widgetId, int l, int t, int r, int b);//Cvte

    void RemoveToTVOS(int WidgetId);

    void setSourceChange(Context mContext, String source);

    void openSplit(Context context, boolean isLeft, String pkgName);

    void openSplit(Context context, boolean isSource, boolean isLeft, String name);

    void openPIP(Context context, String sourceName, boolean isLeft);

    //recent task info
//    List<IstRecentBean> getRecentTaskInfo();

    //add action
    void addActionSourcePlugDet(IntentFilter iFilter);

    void addActionStartActivity(IntentFilter iFilter);

    void addActionSourceChange(IntentFilter iFilter);

    //send broadcast
    void sendBroadcastSourceChange(Context c, String source);

    ArrayList<String> getSplitAppPkgNameList(Context context);

    void changeToBootChannel();

    boolean isEyecareON();

    void setAmsLogoutWithTimmer(int second);

    Integer getAms();

    void setAmsLogOut();

    void setAmsLogin();

    void setBright(int bright);

    int getBright();

    int getCo2();

    int getHumidity();

    int getPMTwoPointFive();

    int getPM10();

    Float getTvoc();

    int getTemperature();

    boolean isFreezeOn();

    void setFreezeMode(boolean isOn);

}
