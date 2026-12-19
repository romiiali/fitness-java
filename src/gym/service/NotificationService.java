package gym.service;

import gym.model.Member;
import gym.model.Notification;

/** Sends in-app notifications to members. The caller saves the DataStore after sending. */
public class NotificationService {
    public void send(Member member, String message) {
        member.addNotification(new Notification(message));
    }
}
