package com.app.bidwise.repository;

import com.app.bidwise.model.Bid;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    List<Bid> findByAuctionIdOrderByAmountDesc(Long auctionId);
    List<Bid> findByBidderIdOrderByBidTimeDesc(Long bidderId);
}
