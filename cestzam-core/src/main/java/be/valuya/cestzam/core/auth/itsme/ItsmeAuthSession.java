package be.valuya.cestzam.core.auth.itsme;

import be.valuya.cestzam.core.auth.AuthSession;
import lombok.Getter;

import java.time.Instant;

public abstract sealed class ItsmeAuthSession implements AuthSession
        permits
        ItsmeAuthSession.New,
        ItsmeAuthSession.PokaYokaChallengeRequest,
        ItsmeAuthSession.Errored {


    public static final class New extends ItsmeAuthSession {

        public final static String PARAM_PHONE_NUMBER = "phone-number";

        public New() {
        }
    }

    public static final class PokaYokaChallengeRequest extends ItsmeAuthSession {

        public static final String PARAM_WAIT_COMPLETION = "wait-completion";

        @Getter
        private final String pokaYokaImageUrl;
        @Getter
        private final Instant expireTime;

        public PokaYokaChallengeRequest(String pokaYokaImageUrl, Instant expireTime) {
            this.pokaYokaImageUrl = pokaYokaImageUrl;
            this.expireTime = expireTime;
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
