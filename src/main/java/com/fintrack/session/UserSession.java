
package com.fintrack.session;

import com.fintrack.repository.UserRepository.UserRecord;

public class UserSession {

    private long userId;
    private String fullName;
    private String email;

    private boolean loggedIn = false;

    public void startSession(UserRecord user) {

        this.userId = user.id();
        this.fullName = user.fullName();
        this.email = user.email();

        this.loggedIn = true;
    }

    public long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public void endSession() {

        userId = 0;
        fullName = null;
        email = null;

        loggedIn = false;
    }
}
