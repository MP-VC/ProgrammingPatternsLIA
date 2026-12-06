
package vanier.com.programmingpatternslia.Model;

public class Registration {
    private final int registrationId;
    private final int conferenceId;
    private final int userId;
    private final int waitingList;
    private final String status;
    private final int waitingListPosition;

    public Registration(int registrationId, int conferenceId, int userId, int waitingList, String status, int waitingListPosition) {
        this.registrationId = registrationId;
        this.conferenceId = conferenceId;
        this.userId = userId;
        this.waitingList = waitingList;
        this.status = status;
        this.waitingListPosition = waitingListPosition;
    }

    public int getRegistrationId() { return registrationId; }
    public int getConferenceId() { return conferenceId; }
    public int getUserId() { return userId; }
    public String getStatus() { return status; }
    public int getWaitingList() { return waitingList; }
    public int getWaitingListPosition() { return waitingListPosition; }
}
