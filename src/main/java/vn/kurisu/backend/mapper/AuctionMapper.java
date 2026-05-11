package vn.kurisu.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.kurisu.backend.dto.AuctionRequest;
import vn.kurisu.backend.dto.AuctionResponse;
import vn.kurisu.backend.entity.Auction;
import vn.kurisu.backend.entity.Product;

@Mapper(componentModel = "spring")
public interface AuctionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "currentPrice", ignore = true)
    @Mapping(target = "product", source = "product")
    @Mapping(target = "startPrice", source = "request.startPrice")
    @Mapping(target = "stepPrice", source = "request.stepPrice")
    @Mapping(target = "startTime", source = "request.startTime")
    @Mapping(target = "endTime", source = "request.endTime")
    Auction toEntity(AuctionRequest request, Product product);

    @Mapping(target = "productId", source = "auction.product.id")
    @Mapping(target = "productName", source = "auction.product.name")
    @Mapping(target = "sellerId", source = "auction.product.seller.id")
    @Mapping(target = "sellerUsername", source = "auction.product.seller.username")
    @Mapping(target = "totalBids", source = "totalBids")
    AuctionResponse toResponse(Auction auction, long totalBids);
}
