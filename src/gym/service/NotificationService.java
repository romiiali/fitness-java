package gym.service;

import gym.model.Member;
import gym.model.Notification;

/** Sends in-app notifications to members. Owned by M (core); minimal version. */
public class NotificationService {
    public void send(Member member, String message) {
        member.addNotification(new Notification(message));
    }
}
