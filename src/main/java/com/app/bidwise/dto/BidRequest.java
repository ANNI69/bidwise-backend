package com.app.bidwise.dto;

import lombok.Data;

@Data
public class BidRequest {
    private Long auctionId;
    private Double amount;
}
