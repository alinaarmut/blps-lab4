package org.example.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.entity.enums_status.NotificationStatus;

import java.io.Serializable;

@Getter
@RequiredArgsConstructor
public class NotificationMessage implements Serializable {

    private Long bookingId;
    private Long hostId;
    private String title;
    private String description;
    private NotificationStatus status;

}