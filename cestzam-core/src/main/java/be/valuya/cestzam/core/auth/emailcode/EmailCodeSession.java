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
    @Getter
    private final EmailCodeSessionStatus status;

    protected EmailCodeSession(EmailCodeSessionStatus status) {
        this.status = status;
    }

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
            super(EmailCodeSessionStatus.NEW_SESSSION);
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
            super(EmailCodeSessionStatus.CODE_REQUEST);
            this.expireTime = expireTime;
            this.email = email;
        }
    }

    public static final class CodeResponse extends EmailCodeSession {

        @Getter
        private final String code;

        public CodeResponse(String code) {
            super(EmailCodeSessionStatus.CODE_RESPONSE);
            this.code = code;
        }
    }

    public static final class Authenticated extends EmailCodeSession {

        @Getter
        private final Instant expireTime;

        public Authenticated(String pokaYokaImageUrl, Instant expireTime) {
            super(EmailCodeSessionStatus.AUTHENTICATED);
            this.expireTime = expireTime;
        }
    }

    public static final class Expired extends EmailCodeSession {

        public Expired(String pokaYokaImageUrl) {
            super(EmailCodeSessionStatus.EXPIRED);
        }
    }

    public static final class Errored extends EmailCodeSession {

        @Getter
        private final String reason;

        public Errored(String reason) {
            super(EmailCodeSessionStatus.ERRORED);
            this.reason = reason;
        }
    }


}
