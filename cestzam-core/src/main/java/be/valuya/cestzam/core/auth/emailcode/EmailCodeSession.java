package be.valuya.cestzam.core.auth.emailcode;

import be.valuya.cestzam.core.auth.AuthSession;
import lombok.Getter;

import java.time.Instant;

public abstract sealed class EmailCodeSession implements AuthSession
        permits
        EmailCodeSession.New,
        EmailCodeSession.CodeRequest,
        EmailCodeSession.Errored {

    public static final class New extends EmailCodeSession {

        public static final String PARAM_USERNAME = "username";
        public static final String PARAM_PASSWORD = "password";

        @Getter
        private final String configuredRecipientEmail;

        public New(String configuredRecipientEmail) {
            this.configuredRecipientEmail = configuredRecipientEmail;
        }
    }

    public static final class CodeRequest extends EmailCodeSession {

        public static final String PARAM_WAIT_COMPLETION = "wait-completion";
        public static final String PARAM_CODE = "otp-code";

        @Getter
        private final Instant expireTime;
        @Getter
        private final String email;

        public CodeRequest(Instant expireTime, String email) {
            this.expireTime = expireTime;
            this.email = email;
        }
    }

    public static final class Errored extends EmailCodeSession {

        @Getter
        private final String reason;

        public Errored(String reason) {
            this.reason = reason;
        }
    }


}
