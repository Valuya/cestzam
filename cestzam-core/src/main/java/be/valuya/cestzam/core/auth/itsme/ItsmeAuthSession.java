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


    @Override
    public String getMethod() {
        return ITSME;
    }

    public static final class New extends ItsmeAuthSession {

        @Getter
        private final String phoneNumber;

        public New(String phoneNumber) {
            this.phoneNumber = phoneNumber;
        }
    }

    public static final class PokaYokaChallengeRequest extends ItsmeAuthSession {

        @Getter
        private final String pokaYokaImageUrl;
        @Getter
        private final Instant expireTime;

        public PokaYokaChallengeRequest(String pokaYokaImageUrl, Instant expireTime) {
            this.pokaYokaImageUrl = pokaYokaImageUrl;
            this.expireTime = expireTime;
        }
    }

    public static final class Authenticated extends ItsmeAuthSession {

        @Getter
        private final Instant expireTime;

        public Authenticated(Instant expireTime) {
            this.expireTime = expireTime;
        }
    }

    public static final class Expired extends ItsmeAuthSession {

        public Expired() {
        }
    }

    public static final class Errored extends ItsmeAuthSession {

        @Getter
        private final String reason;

        public Errored(String reason) {
            this.reason = reason;
        }
    }


}
