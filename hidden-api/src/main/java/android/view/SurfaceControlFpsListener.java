package android.view;

/**
 * Stub of the hidden framework class (Android 12+). SurfaceFlinger reports the frame rate of
 * a task's layers to it; this is what Android's own game dashboard uses for its FPS counter.
 */
public abstract class SurfaceControlFpsListener {
    public SurfaceControlFpsListener() {
        throw new RuntimeException("Stub");
    }

    public abstract void onFpsReported(float fps);

    public void register(int taskId) {
        throw new RuntimeException("Stub");
    }

    public void unregister() {
        throw new RuntimeException("Stub");
    }
}
