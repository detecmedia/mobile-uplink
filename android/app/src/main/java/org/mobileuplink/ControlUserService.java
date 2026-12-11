package org.mobileuplink;

import android.content.Context;
import androidx.annotation.Keep;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ControlUserService extends IControlService.Stub {
    private final Context context;
    public ControlUserService() { context = null; }
    @Keep public ControlUserService(Context value) { context = value; }
    @Override public String startWifiTethering() { return tether(true); }
    @Override public String stopWifiTethering() { return tether(false); }

    private String tether(boolean start) {
        if (context == null) return "kein User-Service-Kontext";
        try {
            Object manager = context.getSystemService("tethering");
            Class<?> typeClass = Class.forName("android.net.TetheringManager");
            int wifiType = typeClass.getField("TETHERING_WIFI").getInt(null);
            if (!start) {
                typeClass.getMethod("stopTethering", int.class).invoke(manager, wifiType);
                return "Stop-Befehl übergeben";
            }
            Class<?> requestClass = Class.forName("android.net.TetheringManager$TetheringRequest");
            Class<?> builderClass = Class.forName("android.net.TetheringManager$TetheringRequest$Builder");
            Object builder = builderClass.getConstructor(int.class).newInstance(wifiType);
            Object request = builderClass.getMethod("build").invoke(builder);
            Class<?> callbackClass = Class.forName("android.net.TetheringManager$StartTetheringCallback");
            CountDownLatch done = new CountDownLatch(1);
            String[] result = {"kein Ergebnis"};
            Object callback = Proxy.newProxyInstance(callbackClass.getClassLoader(), new Class[]{callbackClass}, (proxy, method, args) -> {
                if (method.getName().contains("Started")) result[0] = "erfolgreich gestartet";
                if (method.getName().contains("Failed")) result[0] = "Android meldet Start fehlgeschlagen (" + (args != null && args.length > 0 ? args[0] : "ohne Fehlercode") + ")";
                done.countDown();
                return null;
            });
            java.util.concurrent.Executor executor = Runnable::run;
            typeClass.getMethod("startTethering", requestClass, java.util.concurrent.Executor.class, callbackClass).invoke(manager, request, executor, callback);
            done.await(8, TimeUnit.SECONDS);
            return result[0];
        } catch (Throwable error) {
            return error.getClass().getSimpleName() + ": " + error.getMessage();
        }
    }

    public void destroy() { System.exit(0); }
    public void exit() { destroy(); }
}
