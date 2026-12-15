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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VolumePolicyTest {

    @Test
    public void silentOutsideCallContext_setsBothStreamsToZero() {
        VolumePolicy.Decision decision =
                VolumePolicy.decide(false, false, 25, 10, 5);

        assertEquals(0, decision.mediaTarget);
        assertEquals(0, decision.callTarget);
        assertFalse(decision.showCallBar);
    }

    @Test
    public void audioPlayingOutsideCallContext_setsBothStreamsToSixPercent() {
        VolumePolicy.Decision decision =
                VolumePolicy.decide(true, false, 25, 10, 5);

        assertEquals(2, decision.mediaTarget);
        assertEquals(1, decision.callTarget);
        assertFalse(decision.showCallBar);
    }

    @Test
    public void quietCallVolumeInCallContext_boostsToFull() {
        VolumePolicy.Decision decision =
                VolumePolicy.decide(true, true, 25, 10, 4);

        assertEquals(2, decision.mediaTarget);
        assertEquals(10, decision.callTarget);
        assertTrue(decision.showCallBar);
    }

    @Test
    public void loudCallVolumeInCallContext_dropsToSixPercent() {
        VolumePolicy.Decision decision =
                VolumePolicy.decide(true, true, 25, 10, 10);

        assertEquals(2, decision.mediaTarget);
        assertEquals(1, decision.callTarget);
        assertTrue(decision.showCallBar);
    }

    @Test
    public void halfCallVolumeInCallContext_dropsToSixPercent() {
        VolumePolicy.Decision decision =
                VolumePolicy.decide(false, true, 25, 10, 5);

        assertEquals(0, decision.mediaTarget);
        assertEquals(1, decision.callTarget);
        assertTrue(decision.showCallBar);
    }
}
