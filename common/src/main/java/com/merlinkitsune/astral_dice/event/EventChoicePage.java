package com.merlinkitsune.astral_dice.event;

/** The server sends this page with each pair. A reply must match both the session and page. */
public enum EventChoicePage {
    STANDARD,
    REFRESHABLE,
    REFRESHED;

    /** Non-selection action on the existing event choice channel. */
    public static final int REQUEST_REFRESH = -1;
}
