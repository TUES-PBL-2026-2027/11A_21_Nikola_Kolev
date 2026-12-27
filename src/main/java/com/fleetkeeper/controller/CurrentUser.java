package com.fleetkeeper.controller;

final class CurrentUser {

    // The MVP has no login, so each request says who is making it.
    static final String HEADER = "X-User-Id";

    private CurrentUser() {
    }
}
