package be.valuya.cestzam.core.auth.itsme;

import be.valuya.cestzam.core.auth.AuthSession;
import lombok.Getter;

import java.time.Instant;

public abstract sealed class ItsmeAuthSession implements AuthSession
        permits
        ItsmeAuthSession.New,
        ItsmeAuthSession.PokaYokaChallengeRequest,
        ItsmeAuthSession.Authenticated,
        ItsmeAuthSession.Expired,
        ItsmeAuthSession.Errored {

    public static final String ITSME = "ITSME";
    @Getter
    private final ItsmeAuthSessionStatus status;

    protected ItsmeAuthSession(ItsmeAuthSessionStatus status) {
        this.status = status;
    }

    @Override
    public String getMethod() {
        return ITSME;
    }

    public static final class New extends ItsmeAuthSession {

        @Getter
        private final String phoneNumber;

        public New(String phoneNumber) {
            super(ItsmeAuthSessionStatus.NEW_SESSSION);
            this.phoneNumber = phoneNumber;
        }
    }

    public static final class PokaYokaChallengeRequest extends ItsmeAuthSession {

        @Getter
        private final String pokaYokaImageUrl;
        @Getter
        private final Instant expireTime;

        public PokaYokaChallengeRequest(String pokaYokaImageUrl, Instant expireTime) {
            super(ItsmeAuthSessionStatus.POKA_YOKA_CHALLENGE_REQUEST);
            this.pokaYokaImageUrl = pokaYokaImageUrl;
            this.expireTime = expireTime;
        }
    }

    public static final class Authenticated extends ItsmeAuthSession {

        @Getter
        private final Instant expireTime;

        public Authenticated(String pokaYokaImageUrl, Instant expireTime) {
            super(ItsmeAuthSessionStatus.AUTHENTICATED);
            this.expireTime = expireTime;
        }
    }

    public static final class Expired extends ItsmeAuthSession {

        public Expired(String pokaYokaImageUrl) {
            super(ItsmeAuthSessionStatus.EXPIRED);
        }
    }

    public static final class Errored extends ItsmeAuthSession {

        @Getter
        private final String reason;

        public Errored(String reason) {
            super(ItsmeAuthSessionStatus.ERRORED);
            this.reason = reason;
        }
    }


}
