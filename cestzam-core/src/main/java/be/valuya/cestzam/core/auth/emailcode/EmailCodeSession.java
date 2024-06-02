package be.valuya.cestzam.core.auth.emailcode;

import be.valuya.cestzam.core.auth.AuthSession;
import lombok.Getter;

import java.time.Instant;

public abstract sealed class EmailCodeSession implements AuthSession
        permits
        EmailCodeSession.New,
        EmailCodeSession.CodeRequest,
        EmailCodeSession.CodeResponse,
        EmailCodeSession.Authenticated,
        EmailCodeSession.Expired,
        EmailCodeSession.Errored {

    public static final String EMAIL_CODE = "EMAIL_CODE";

    @Override
    public String getMethod() {
        return EMAIL_CODE;
    }

    public static final class New extends EmailCodeSession {

        @Getter
        private final String username;
        @Getter
        private final String password;
        @Getter
        private final String configuredRecipientEmail;

        public New(String username, String password, String configuredRecipientEmail) {
            this.username = username;
            this.password = password;
            this.configuredRecipientEmail = configuredRecipientEmail;
        }
    }

    public static final class CodeRequest extends EmailCodeSession {

        @Getter
        private final Instant expireTime;
        @Getter
        private final String email;

        public CodeRequest(Instant expireTime, String email) {
            this.expireTime = expireTime;
            this.email = email;
        }
    }

    public static final class CodeResponse extends EmailCodeSession {

        @Getter
        private final String code;

        public CodeResponse(String code) {
            this.code = code;
        }
    }

    public static final class Authenticated extends EmailCodeSession {

        @Getter
        private final Instant expireTime;

        public Authenticated(Instant expireTime) {
            this.expireTime = expireTime;
        }
    }

    public static final class Expired extends EmailCodeSession {

        public Expired() {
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
