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

/**
 * Pure volume decision logic for Zircon.
 *
 * Zircon only ever changes the media and voice-call streams.
 */
final class VolumePolicy {

    private static final float QUIET_FRACTION = 0.06f;

    private VolumePolicy() {
    }

    static final class Decision {
        final int mediaTarget;
        final int callTarget;
        final boolean showCallBar;

        Decision(int mediaTarget, int callTarget, boolean showCallBar) {
            this.mediaTarget = mediaTarget;
            this.callTarget = callTarget;
            this.showCallBar = showCallBar;
        }
    }

    static Decision decide(
            boolean audioPlaying,
            boolean callContext,
            int mediaMax,
            int callMax,
            int currentCallVolume) {
        int mediaTarget = audioPlaying ? quietTarget(mediaMax) : 0;
        int callTarget;

        if (callContext) {
            boolean belowHalf = callMax > 0 && currentCallVolume * 2 < callMax;
            callTarget = belowHalf ? callMax : quietTarget(callMax);
        } else {
            callTarget = audioPlaying ? quietTarget(callMax) : 0;
        }

        return new Decision(mediaTarget, callTarget, callContext);
    }

    private static int quietTarget(int maxVolume) {
        if (maxVolume <= 0) {
            return 0;
        }
        // Keep the quiet level audible even on devices with few volume steps.
        return Math.max(1, Math.round(maxVolume * QUIET_FRACTION));
    }
}
