package com.app.bidwise.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BidMessage {
    private Long auctionId;
    private Double amount;
    private String bidderUsername;
    private String message;
}
