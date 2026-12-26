package io.github.zensu357.camswap;

import io.github.zensu357.camswap.utils.LogUtil;

/**
 * Reports the state of the native audio library from inside the hooked app's process.
 *
 * The module app cannot see the target process, so the target pushes what actually happened
 * to the module's own provider, which stores it for the settings screen.
 */
public final class AudioHookStatus {

    private static final String TAG = "【CS】[AudioStatus]";

    private static final java.util.concurrent.atomic.AtomicInteger reads =
            new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean loaded;
    private static volatile String detail = "";
    private static volatile String targetPackage = "";
    private static volatile long lastReportMs = 0L;

    private AudioHookStatus() {
    }

    /** Called once when the library load has been attempted. */
    public static void reportInit(boolean loadedOk, String detailText, String target) {
        loaded = loadedOk;
        detail = detailText == null ? "" : detailText;
        targetPackage = target == null ? "" : target;
        report(true);
    }

    /** Called for every recorder read that passes through the hook. */
    public static void onRecorderRead() {
        int n = reads.incrementAndGet();
        if (n == 1 || n % 25 == 0) {
            report(false);
        }
    }

    private static void report(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - lastReportMs < 3000L) {
            return;
        }
        lastReportMs = now;
        try {
            android.content.Context ctx = HookMain.toast_content;
            if (ctx == null) {
                return;
            }
            android.os.Bundle b = new android.os.Bundle();
            b.putBoolean(IpcContract.EXTRA_AUDIO_LOADED, loaded);
            b.putString(IpcContract.EXTRA_AUDIO_DETAIL, detail);
            b.putInt(IpcContract.EXTRA_AUDIO_READS, reads.get());
            b.putString(IpcContract.EXTRA_AUDIO_TARGET, targetPackage);
            b.putLong(IpcContract.EXTRA_AUDIO_TS, now);
            ctx.getContentResolver().call(IpcContract.CONTENT_URI, IpcContract.METHOD_AUDIO_STATUS, null, b);
        } catch (Throwable t) {
            LogUtil.log(TAG + " report failed: " + t);
        }
    }
}
