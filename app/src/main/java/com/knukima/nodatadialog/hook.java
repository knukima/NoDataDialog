package com.knukima.nodatadialog;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class hook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!lpparam.packageName.equals("com.android.systemui")) return;

        Class<?> cls = XposedHelpers.findClass(
                "com.android.systemui.qs.tiles.impl.cell.domain.interactor.MobileDataTileUserActionInteractor",
                lpparam.classLoader);

        int count = XposedBridge.hookAllMethods(cls, "handleSecondaryClick", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                Object repos = XposedHelpers.getObjectField(param.thisObject, "mobileConnectionsRepository");
                Object subId = XposedHelpers.callMethod(
                        XposedHelpers.callMethod(repos, "getDefaultDataSubId"), "getValue");
                if (subId == null) return;

                Object repo = XposedHelpers.callMethod(repos, "getRepoForSubId", subId);
                Object enabled = XposedHelpers.callMethod(
                        XposedHelpers.callMethod(repo, "getDataEnabled"), "getValue");

                if (Boolean.FALSE.equals(enabled)) {
                    XposedHelpers.callMethod(repo, "setDataEnabled", true);
                    param.setResult(null);
                }
            }
        }).size();

        XposedBridge.log("NoDataDialog: hooked " + count);
    }
}