package tr.canugur.phone.core.recorder;

import android.os.ParcelFileDescriptor;

interface IRecorderUserService {
    int startRecording(
        String outputPath,
        int audioSource,
        int sampleRateHz,
        int bitRateBps
    );
    void pauseRecording();
    void resumeRecording();
    boolean stopRecordingAndWait(long timeoutMs);
    boolean isRecording();
    ParcelFileDescriptor openFile(String outputPath);
    boolean deleteFile(String outputPath);
    void destroy() = 16777114;
}
