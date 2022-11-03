package walterjr.robot;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.W32APIOptions;

import java.util.List;

public class Util {
    public static final List<String> LIST_COLS = List.of(
            "id",
            "trainingUnit",
            "trainingContent",
            "question",
            "type",
            "answer"
    );

    public interface W32ApiImpl extends W32APIOptions {
        W32ApiImpl instance = (W32ApiImpl) Native.loadLibrary("user32", W32ApiImpl.class, DEFAULT_OPTIONS);
        int SW_SHOW = 1;

        int SW_SHOWMAXIMIZED = 3;

        void ShowWindow(WinDef.HWND hWnd, int nCmdShow);

        void SetForegroundWindow(WinDef.HWND hWnd);

        WinDef.HWND FindWindow(String winClass, String title);
    }

    public static boolean showWindow(String windowName) {
        W32ApiImpl w32ApiImpl = W32ApiImpl.instance;
        WinDef.HWND hWnd = w32ApiImpl.FindWindow(null, windowName);

        if (hWnd != null) {
            w32ApiImpl.ShowWindow(hWnd, W32ApiImpl.SW_SHOWMAXIMIZED);
            w32ApiImpl.SetForegroundWindow(hWnd);
            return true;
        }
        return false;
    }
}
