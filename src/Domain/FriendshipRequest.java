package Domain;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * Friendship request
 */
public class FriendshipRequest extends Entity<Long> {
    private final Long from,to;
    private RequestState state;
    private final LocalDateTime date;

    public FriendshipRequest(Long from, Long to, RequestState state, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.state = state;
        this.date = date;
    }

    public RequestState getState() {
        return state;
    }

    public void setState(RequestState state) {
        this.state = state;
    }

    public Long getFrom() {
        return from;
    }

    public Long getTo() {
        return to;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
