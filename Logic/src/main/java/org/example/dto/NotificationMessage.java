package org.example.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.entity.enums_status.NotificationStatus;

import java.io.Serializable;



@Getter
@RequiredArgsConstructor
public class NotificationMessage implements Serializable {
    private final Long bookingId;
    private final Long hostId;
    private final String title;
    private final String description;
    private final NotificationStatus status;
}