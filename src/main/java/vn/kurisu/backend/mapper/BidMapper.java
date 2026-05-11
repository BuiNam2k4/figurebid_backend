package vn.kurisu.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.kurisu.backend.dto.BidRequest;
import vn.kurisu.backend.dto.BidResponse;
import vn.kurisu.backend.entity.Auction;
import vn.kurisu.backend.entity.Bid;
import vn.kurisu.backend.entity.User;

@Mapper(componentModel = "spring")
public interface BidMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bidTime", ignore = true)
    @Mapping(target = "auction", source = "auction")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "bidAmount", source = "request.bidAmount")
    Bid toEntity(BidRequest request, Auction auction, User user);

    @Mapping(target = "auctionId", source = "auction.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    BidResponse toResponse(Bid bid);
}
