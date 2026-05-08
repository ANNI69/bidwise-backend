package com.app.bidwise.service;

import com.app.bidwise.dto.AuctionRequest;
import com.app.bidwise.dto.BidMessage;
import com.app.bidwise.dto.BidRequest;
import com.app.bidwise.model.Auction;
import com.app.bidwise.model.Bid;
import com.app.bidwise.model.User;
import com.app.bidwise.repository.AuctionRepository;
import com.app.bidwise.repository.BidRepository;
import com.app.bidwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Auction createAuction(AuctionRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Auction auction = new Auction();
        auction.setTitle(request.getTitle());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setCurrentPrice(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setStatus(Auction.AuctionStatus.ACTIVE);
        auction.setCreatedBy(user);

        return auctionRepository.save(auction);
    }

    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    public List<Auction> getActiveAuctions() {
        return auctionRepository.findByStatus(Auction.AuctionStatus.ACTIVE);
    }

    public Bid placeBid(BidRequest request, String email) {
        User bidder = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Auction auction = auctionRepository.findById(request.getAuctionId())
                .orElseThrow(() -> new RuntimeException("Auction not found"));

        if (auction.getStatus() != Auction.AuctionStatus.ACTIVE) {
            throw new RuntimeException("Auction is not active");
        }

        if (request.getAmount() <= auction.getCurrentPrice()) {
            throw new RuntimeException("Bid must be higher than current price: " + auction.getCurrentPrice());
        }

        // Save bid
        Bid bid = new Bid();
        bid.setAmount(request.getAmount());
        bid.setBidTime(LocalDateTime.now());
        bid.setAuction(auction);
        bid.setBidder(bidder);
        bidRepository.save(bid);

        // Update auction current price
        auction.setCurrentPrice(request.getAmount());
        auctionRepository.save(auction);

        // Broadcast via WebSocket
        BidMessage message = new BidMessage(
                auction.getId(),
                request.getAmount(),
                bidder.getUsername(),
                bidder.getUsername() + " placed a bid of ₹" + request.getAmount()
        );
        messagingTemplate.convertAndSend("/topic/auction/" + auction.getId(), message);

        return bid;
    }

    public List<Bid> getBidsByAuction(Long auctionId) {
        return bidRepository.findByAuctionIdOrderByAmountDesc(auctionId);
    }
}
