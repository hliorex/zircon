/*
 * Copyright (C) 2026 EliteDarkRay and hliorex
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 */

package com.zircon.app;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Process;

/**
 * Zircon's trigger activity.
 *
 * Zircon has no dedicated interface. Triggering it applies the volume
 * decision, asks Android to show the relevant system volume bar, and
 * then removes its task and ends its own process.
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyVolumeDecision();
        freeze();
    }

    private void applyVolumeDecision() {
        AudioManager audioManager = (AudioManager)
                getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            return;
        }

        boolean liveCall = isLiveCall(audioManager);
        boolean callContext = liveCall
                || PhoneAppDetector.isPhoneAppForeground(this);
        boolean audioPlaying = audioManager.isMusicActive() || liveCall;

        int mediaMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int callMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL);
        int currentCallVolume =
                audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL);

        VolumePolicy.Decision decision = VolumePolicy.decide(
                audioPlaying,
                callContext,
                mediaMax,
                callMax,
                currentCallVolume);

        int panelStream = decision.showCallBar
                ? AudioManager.STREAM_VOICE_CALL
                : AudioManager.STREAM_MUSIC;
        int otherStream = decision.showCallBar
                ? AudioManager.STREAM_MUSIC
                : AudioManager.STREAM_VOICE_CALL;
        int panelTarget = decision.showCallBar
                ? decision.callTarget
                : decision.mediaTarget;
        int otherTarget = decision.showCallBar
                ? decision.mediaTarget
                : decision.callTarget;

        // Set the stream without a panel first. Then set the panel stream
        // with FLAG_SHOW_UI so Android displays its own volume bar at the
        // final level. ADJUST_SAME re-requests the panel without changing
        // the level again.
        setVolumeQuietly(audioManager, otherStream, otherTarget, 0);
        setVolumeQuietly(
                audioManager,
                panelStream,
                panelTarget,
                AudioManager.FLAG_SHOW_UI);
        try {
            audioManager.adjustStreamVolume(
                    panelStream,
                    AudioManager.ADJUST_SAME,
                    AudioManager.FLAG_SHOW_UI);
        } catch (Exception ignored) {
            // The volume has already been set; showing the panel is best effort.
        }
    }

    private void setVolumeQuietly(
            AudioManager audioManager,
            int stream,
            int target,
            int flags) {
        try {
            audioManager.setStreamVolume(stream, target, flags);
        } catch (Exception ignored) {
            // Some devices restrict a stream in particular audio modes.
            // Zircon should still finish and freeze itself.
        }
    }

    private boolean isLiveCall(AudioManager audioManager) {
        try {
            int mode = audioManager.getMode();
            return mode == AudioManager.MODE_IN_CALL
                    || mode == AudioManager.MODE_IN_COMMUNICATION;
        } catch (Exception ignored) {
            return false;
        }
    }

    private void freeze() {
        finishAndRemoveTask();
        Process.killProcess(Process.myPid());
    }
}
