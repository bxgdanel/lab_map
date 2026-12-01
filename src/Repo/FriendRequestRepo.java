package Repo;

import Domain.FriendshipRequest;

import java.util.List;

/**
 * Repository for friend requests, with queries specific to the request workflow.
 */
public interface FriendRequestRepo extends Repo<Long, FriendshipRequest> {

    /**
     * Finds the pending requests received by a user.
     * @param toId - id of the receiving user
     * @return pending requests addressed to the user, newest first
     */
    List<FriendshipRequest> findPendingFor(Long toId);

    /**
     * Checks whether a PENDING request exists between two users, in either direction.
     * @param a - first user id
     * @param b - second user id
     * @return true if such a request exists
     */
    boolean existsPendingBetween(Long a, Long b);
}