package vanier.com.programmingpatternslia.Model;

public class RegistrationView {
    private final int registrationId;
    private final String conferenceTitle;
    private final String startTime;
    private final String endTime;
    private final String status;

    public RegistrationView(int registrationId, String conferenceTitle, String startTime, String endTime, String status) {
        this.registrationId = registrationId;
        this.conferenceTitle = conferenceTitle;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public int getRegistrationId() { return registrationId; }
    public String getConferenceTitle() { return conferenceTitle; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getStatus() { return status; }
}
