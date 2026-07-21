package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notification_log")
public class NotificationLog {

    public enum Channel { EMAIL, SMS }
    public enum Status { SENT, SIMULATED, FAILED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "alert_id")
    private Alert alert;

    private String recipientName;
    private String recipientContact; // email ou téléphone

    @Enumerated(EnumType.STRING)
    private Channel channel;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(length = 1000)
    private String content;

    private Instant sentAt = Instant.now();

    public NotificationLog() {}

    public NotificationLog(Alert alert, String recipientName, String recipientContact, Channel channel, Status status, String content) {
        this.alert = alert; this.recipientName = recipientName; this.recipientContact = recipientContact;
        this.channel = channel; this.status = status; this.content = content;
    }

    public Long getId() { return id; }
    public Alert getAlert() { return alert; }
    public String getRecipientName() { return recipientName; }
    public String getRecipientContact() { return recipientContact; }
    public Channel getChannel() { return channel; }
    public Status getStatus() { return status; }
    public String getContent() { return content; }
    public Instant getSentAt() { return sentAt; }
}
