package com.app.bidwise.controller;

import com.app.bidwise.dto.AuctionRequest;
import com.app.bidwise.dto.BidRequest;
import com.app.bidwise.model.Auction;
import com.app.bidwise.model.Bid;
import com.app.bidwise.service.AuctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    @PostMapping
    public ResponseEntity<Auction> createAuction(
            @RequestBody AuctionRequest request,
            Authentication auth) {
        return ResponseEntity.ok(auctionService.createAuction(request, auth.getName()));
    }

    @GetMapping
    public ResponseEntity<List<Auction>> getAllAuctions() {
        return ResponseEntity.ok(auctionService.getAllAuctions());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Auction>> getActiveAuctions() {
        return ResponseEntity.ok(auctionService.getActiveAuctions());
    }

    @PostMapping("/bid")
    public ResponseEntity<Bid> placeBid(
            @RequestBody BidRequest request,
            Authentication auth) {
        return ResponseEntity.ok(auctionService.placeBid(request, auth.getName()));
    }

    @GetMapping("/{id}/bids")
    public ResponseEntity<List<Bid>> getBidsByAuction(@PathVariable Long id) {
        return ResponseEntity.ok(auctionService.getBidsByAuction(id));
    }
}
